package com.example.data

import java.util.concurrent.atomic.AtomicLong
import kotlin.random.Random

/**
 * Wild Bounty Showdown style 5-column x 3-row cascading slot engine.
 * Features:
 * - Gold-framed symbols on middle columns that transform into WILD when matched.
 * - Doubling progressive multiplier bar: x1 -> x2 -> x4 -> x8 -> x16 -> x32.
 * - During Free Game, multiplier starts at x8 for thrilling cascades!
 */
object WildBountyEngine {
    const val COLS = 5
    const val ROWS = 3

    private val idGen = AtomicLong(10_000L)

    private val regularPool = listOf(
        BountySymbol.JACK, BountySymbol.JACK, BountySymbol.JACK,
        BountySymbol.QUEEN, BountySymbol.QUEEN, BountySymbol.QUEEN,
        BountySymbol.KING, BountySymbol.KING, BountySymbol.KING,
        BountySymbol.ACE, BountySymbol.ACE, BountySymbol.ACE,
        BountySymbol.COMPASS, BountySymbol.COMPASS,
        BountySymbol.COIN_BAG, BountySymbol.COIN_BAG,
        BountySymbol.HAT,
        BountySymbol.BADGE,
    )

    fun randomSymbol(isFreeGame: Boolean): BountySymbol {
        val roll = Random.nextInt(100)
        return when {
            roll < (if (isFreeGame) 12 else 7) -> BountySymbol.WILD
            roll < (if (isFreeGame) 17 else 11) -> BountySymbol.SCATTER
            else -> regularPool[Random.nextInt(regularPool.size)]
        }
    }

    fun createInitialBoard(): List<List<BountyCell>> =
        List(ROWS) { r ->
            List(COLS) { c ->
                val sym = randomSymbol(false)
                val gold = c in 1..3 && sym != BountySymbol.WILD && sym != BountySymbol.SCATTER && Random.nextInt(100) < 28
                BountyCell(id = idGen.getAndIncrement(), symbol = sym, isGoldFramed = gold)
            }
        }

    fun spinBoard(isFreeGame: Boolean): List<List<BountyCell>> {
        val board = MutableList(ROWS) { r ->
            MutableList(COLS) { c ->
                val sym = randomSymbol(isFreeGame)
                val gold = c in 1..3 && sym != BountySymbol.WILD && sym != BountySymbol.SCATTER && Random.nextInt(100) < 35
                BountyCell(id = idGen.getAndIncrement(), symbol = sym, isGoldFramed = gold, isNew = true)
            }
        }
        if (Random.nextInt(100) < (if (isFreeGame) 62 else 45)) {
            val seed = regularPool[Random.nextInt(regularPool.size)]
            val row = Random.nextInt(ROWS)
            val startCol = Random.nextInt(COLS - 2)
            for (c in startCol..(startCol + 2)) {
                val useWild = c == startCol + 1 && Random.nextInt(4) == 0
                board[row][c] = BountyCell(
                    id = idGen.getAndIncrement(),
                    symbol = if (useWild) BountySymbol.WILD else seed,
                    isGoldFramed = !useWild && c in 1..3,
                    isNew = true,
                )
            }
        }
        return board
    }

    data class BountyEval(
        val matchedCoords: Set<Pair<Int, Int>>,
        val baseWin: Long,
        val scatterCount: Int,
        val triggeredFreeGame: Boolean,
    )

    fun evaluate(board: List<List<BountyCell>>, bet: Long): BountyEval {
        val matched = mutableSetOf<Pair<Int, Int>>()
        var baseWin = 0L
        var scatterCount = 0

        for (r in 0 until ROWS) {
            for (c in 0 until COLS) {
                if (board[r][c].symbol == BountySymbol.SCATTER) scatterCount++
            }
        }

        // Ways-style left-to-right matches (3+ consecutive columns)
        val distinctRegular = regularPool.toSet()
        for (target in distinctRegular) {
            val colsWithMatch = mutableListOf<List<Int>>()
            for (c in 0 until COLS) {
                val rowsHere = (0 until ROWS).filter { r ->
                    val sym = board[r][c].symbol
                    sym == target || sym == BountySymbol.WILD
                }
                if (rowsHere.isNotEmpty()) colsWithMatch.add(rowsHere)
                else break
            }
            if (colsWithMatch.size >= 3) {
                var ways = 1
                colsWithMatch.forEachIndexed { c, rows ->
                    ways *= rows.size
                    rows.forEach { r -> matched.add(r to c) }
                }
                val colBonus = when (colsWithMatch.size) {
                    3 -> 0.55
                    4 -> 1.35
                    else -> 2.8
                }
                baseWin += (bet * target.payoutBase * colBonus * ways.coerceAtMost(6) / 14.0)
                    .toLong()
                    .coerceAtLeast(bet / 2)
            }
        }

        val triggeredFree = scatterCount >= 3
        if (triggeredFree) {
            for (r in 0 until ROWS) {
                for (c in 0 until COLS) {
                    if (board[r][c].symbol == BountySymbol.SCATTER) matched.add(r to c)
                }
            }
            baseWin += bet * 4
        }

        return BountyEval(matched, baseWin, scatterCount, triggeredFree)
    }

    fun markMatched(board: List<List<BountyCell>>, coords: Set<Pair<Int, Int>>): List<List<BountyCell>> =
        board.mapIndexed { r, row ->
            row.mapIndexed { c, cell ->
                cell.copy(isMatched = (r to c) in coords, isNew = false)
            }
        }

    /**
     * Gold-framed matched cells transform into WILD badges instead of disappearing!
     * All other matched cells vanish and new symbols tumble down from above.
     */
    fun tumbleWithGoldTransform(board: List<List<BountyCell>>, isFreeGame: Boolean): List<List<BountyCell>> {
        val result = MutableList(ROWS) { MutableList(COLS) { BountyCell(0L, BountySymbol.JACK) } }
        for (c in 0 until COLS) {
            val survivors = mutableListOf<BountyCell>()
            for (r in ROWS - 1 downTo 0) {
                val cell = board[r][c]
                when {
                    cell.isMatched && cell.isGoldFramed -> {
                        // Transform gold-framed symbol into a shiny WILD!
                        survivors.add(
                            BountyCell(
                                id = idGen.getAndIncrement(),
                                symbol = BountySymbol.WILD,
                                isGoldFramed = false,
                                isMatched = false,
                                isNew = true,
                            )
                        )
                    }
                    !cell.isMatched -> survivors.add(cell.copy(isMatched = false, isNew = false))
                }
            }
            var writeRow = ROWS - 1
            for (s in survivors) {
                result[writeRow][c] = s
                writeRow--
            }
            while (writeRow >= 0) {
                val sym = randomSymbol(isFreeGame)
                val gold = c in 1..3 && sym != BountySymbol.WILD && sym != BountySymbol.SCATTER && Random.nextInt(100) < 30
                result[writeRow][c] = BountyCell(
                    id = idGen.getAndIncrement(),
                    symbol = sym,
                    isGoldFramed = gold,
                    isMatched = false,
                    isNew = true,
                )
                writeRow--
            }
        }
        return result
    }
}
