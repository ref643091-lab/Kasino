package com.example.data

import java.util.concurrent.atomic.AtomicLong
import kotlin.random.Random

/**
 * Complete 5-column x 4-row cascading Mahjong tile engine.
 * - Detects 3+ consecutive horizontal or vertical matches (WILD substitutes for regular tiles).
 * - Counts Scatter symbols (3+ anywhere awards 10x Free Games).
 * - Drops new tiles from the top after clearing matched cells.
 */
object MahjongEngine {
    const val COLS = 5
    const val ROWS = 5

    private val idGenerator = AtomicLong(1L)

    private val regularPool = listOf(
        TileSymbol.WAN_ONE, TileSymbol.WAN_ONE, TileSymbol.WAN_ONE,
        TileSymbol.WAN_FIVE, TileSymbol.WAN_FIVE, TileSymbol.WAN_FIVE,
        TileSymbol.BAMBOO, TileSymbol.BAMBOO, TileSymbol.BAMBOO,
        TileSymbol.CIRCLE, TileSymbol.CIRCLE, TileSymbol.CIRCLE,
        TileSymbol.DRAGON_GREEN, TileSymbol.DRAGON_GREEN,
        TileSymbol.DRAGON_RED, TileSymbol.DRAGON_RED,
    )

    fun nextId(): Long = idGenerator.getAndIncrement()

    fun randomSymbol(isFreeGame: Boolean = false): TileSymbol {
        val roll = Random.nextInt(100)
        return when {
            roll < (if (isFreeGame) 12 else 7) -> TileSymbol.WILD
            roll < (if (isFreeGame) 17 else 11) -> TileSymbol.SCATTER
            else -> regularPool[Random.nextInt(regularPool.size)]
        }
    }

    fun createInitialBoard(): List<List<MahjongCell>> =
        List(ROWS) {
            List(COLS) {
                MahjongCell(id = nextId(), symbol = randomSymbol(false))
            }
        }

    fun spinBoard(isFreeGame: Boolean = false): List<List<MahjongCell>> {
        // Give occasional juicy clusters so gameplay feels lively and rewarding
        val board = MutableList(ROWS) {
            MutableList(COLS) {
                MahjongCell(id = nextId(), symbol = randomSymbol(isFreeGame), isNew = true)
            }
        }
        if (Random.nextInt(100) < (if (isFreeGame) 55 else 38)) {
            val row = Random.nextInt(ROWS)
            val startCol = Random.nextInt(COLS - 2)
            val seedSymbol = regularPool[Random.nextInt(regularPool.size)]
            board[row][startCol] = MahjongCell(nextId(), seedSymbol, isNew = true)
            board[row][startCol + 1] = MahjongCell(nextId(), if (Random.nextInt(5) == 0) TileSymbol.WILD else seedSymbol, isNew = true)
            board[row][startCol + 2] = MahjongCell(nextId(), seedSymbol, isNew = true)
        }
        return board
    }

    data class MatchEvaluation(
        val matchedCoords: Set<Pair<Int, Int>>,
        val baseWin: Long,
        val scatterCount: Int,
        val triggeredFreeGame: Boolean,
    )

    fun evaluate(board: List<List<MahjongCell>>, bet: Long): MatchEvaluation {
        val matched = mutableSetOf<Pair<Int, Int>>()
        var baseWin = 0L
        var scatterCount = 0

        for (r in 0 until ROWS) {
            for (c in 0 until COLS) {
                if (board[r][c].symbol == TileSymbol.SCATTER) scatterCount++
            }
        }

        // Check horizontal runs of 3+ matching symbols (WILD acts as joker)
        for (r in 0 until ROWS) {
            for (target in regularPool.toSet()) {
                var start = 0
                while (start < COLS) {
                    if (matchesTarget(board[r][start].symbol, target)) {
                        var end = start
                        while (end + 1 < COLS && matchesTarget(board[r][end + 1].symbol, target)) {
                            end++
                        }
                        val len = end - start + 1
                        if (len >= 3) {
                            for (c in start..end) matched.add(r to c)
                            val scale = when (len) {
                                3 -> 0.6
                                4 -> 1.4
                                else -> 3.0
                            }
                            baseWin += (bet * target.payoutBase * scale / 10.0).toLong().coerceAtLeast(bet / 2)
                        }
                        start = end + 1
                    } else {
                        start++
                    }
                }
            }
        }

        // Check vertical runs of 3+ matching symbols
        for (c in 0 until COLS) {
            for (target in regularPool.toSet()) {
                var start = 0
                while (start < ROWS) {
                    if (matchesTarget(board[start][c].symbol, target)) {
                        var end = start
                        while (end + 1 < ROWS && matchesTarget(board[end + 1][c].symbol, target)) {
                            end++
                        }
                        val len = end - start + 1
                        if (len >= 3) {
                            for (r in start..end) matched.add(r to c)
                            val scale = if (len == 3) 0.7 else 1.8
                            baseWin += (bet * target.payoutBase * scale / 10.0).toLong().coerceAtLeast(bet / 2)
                        }
                        start = end + 1
                    } else {
                        start++
                    }
                }
            }
        }

        val triggeredFreeGame = scatterCount >= 3
        if (triggeredFreeGame) {
            for (r in 0 until ROWS) {
                for (c in 0 until COLS) {
                    if (board[r][c].symbol == TileSymbol.SCATTER) matched.add(r to c)
                }
            }
            baseWin += bet * 3
        }

        return MatchEvaluation(
            matchedCoords = matched,
            baseWin = baseWin,
            scatterCount = scatterCount,
            triggeredFreeGame = triggeredFreeGame,
        )
    }

    private fun matchesTarget(actual: TileSymbol, target: TileSymbol): Boolean {
        if (actual == TileSymbol.SCATTER) return false
        return actual == target || actual == TileSymbol.WILD
    }

    fun markMatched(
        board: List<List<MahjongCell>>,
        coords: Set<Pair<Int, Int>>,
    ): List<List<MahjongCell>> =
        board.mapIndexed { r, row ->
            row.mapIndexed { c, cell ->
                cell.copy(isMatched = (r to c) in coords, isNew = false)
            }
        }

    fun tumble(
        board: List<List<MahjongCell>>,
        isFreeGame: Boolean,
    ): List<List<MahjongCell>> {
        val result = MutableList(ROWS) { MutableList(COLS) { MahjongCell(0L, TileSymbol.WAN_ONE) } }
        for (c in 0 until COLS) {
            val survivors = mutableListOf<MahjongCell>()
            for (r in ROWS - 1 downTo 0) {
                val cell = board[r][c]
                if (!cell.isMatched) {
                    survivors.add(cell.copy(isMatched = false, isNew = false))
                }
            }
            var writeRow = ROWS - 1
            for (s in survivors) {
                result[writeRow][c] = s
                writeRow--
            }
            while (writeRow >= 0) {
                result[writeRow][c] = MahjongCell(
                    id = nextId(),
                    symbol = randomSymbol(isFreeGame),
                    isMatched = false,
                    isNew = true,
                )
                writeRow--
            }
        }
        return result
    }
}
