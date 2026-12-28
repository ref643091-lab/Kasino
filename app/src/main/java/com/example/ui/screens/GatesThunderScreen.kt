package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.audio.SoundSynthesizer
import com.example.data.AppUiState
import com.example.data.CardArtStyle
import com.example.data.formatCoins
import com.example.ui.theme.AzureBright
import com.example.ui.theme.BarlowCondensedFamily
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.FredokaFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.TextDarkOnGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

private data class ZeusCell(
    val id: Long,
    val glyph: String,
    val isOrb: Boolean = false,
    val orbMult: Int = 0,
    val matched: Boolean = false,
)

private val zeusSymbols = listOf("👑", "⌛", "💍", "🏆", "💎", "🔷", "💚", "❤️", "💛")
private val orbMultipliers = listOf(2, 3, 5, 10, 25, 50, 100)

private fun randomZeusCell(id: Long): ZeusCell {
    val roll = Random.nextInt(100)
    return if (roll < 7) {
        val mult = orbMultipliers[Random.nextInt(if (roll < 1) orbMultipliers.size else 4)]
        ZeusCell(id, "⚡${mult}x", isOrb = true, orbMult = mult)
    } else {
        ZeusCell(id, zeusSymbols[Random.nextInt(zeusSymbols.size)])
    }
}

private fun makeZeusGrid(): List<List<ZeusCell>> {
    var id = System.nanoTime()
    val grid = MutableList(5) { MutableList(6) { randomZeusCell(id++) } }
    // Seed occasional 8+ cluster for thrilling pay-anywhere action
    if (Random.nextInt(100) < 48) {
        val seed = zeusSymbols[Random.nextInt(zeusSymbols.size)]
        val coords = (0 until 30).shuffled().take(8 + Random.nextInt(3))
        coords.forEach { idx ->
            grid[idx / 6][idx % 6] = ZeusCell(id++, seed)
        }
        if (Random.nextInt(100) < 55) {
            val r = Random.nextInt(5)
            val c = Random.nextInt(6)
            val mult = orbMultipliers[Random.nextInt(5)]
            grid[r][c] = ZeusCell(id++, "⚡${mult}x", isOrb = true, orbMult = mult)
        }
    }
    return grid
}

@Composable
fun GatesThunderScreen(
    state: AppUiState,
    onClose: () -> Unit,
    onTryDeductBet: (Long) -> Boolean,
    onAwardWin: (String, Long, Long, String) -> Unit,
    onIncreaseBet: () -> Unit,
    onDecreaseBet: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onClose)
    val scope = rememberCoroutineScope()

    var grid by remember { mutableStateOf(makeZeusGrid()) }
    var spinning by remember { mutableStateOf(false) }
    var roundWin by remember { mutableLongStateOf(0L) }
    var totalOrbMult by remember { mutableIntStateOf(0) }
    var statusText by remember { mutableStateOf("Cocokkan 8+ simbol di mana saja! + Petir x100") }

    val bgDrawable = if (state.activeGame?.artStyle == CardArtStyle.IMAGE_AZTEC) {
        R.drawable.img_slot_aztec_1798464236732
    } else {
        R.drawable.img_game_thunder_1798463186695
    }

    fun playRound() {
        if (spinning) return
        val bet = state.currentBet
        if (!onTryDeductBet(bet)) return
        scope.launch {
            spinning = true
            roundWin = 0L
            totalOrbMult = 0
            statusText = "Petir menyambar papan 6×5..."
            var cur = makeZeusGrid()
            grid = cur
            delay(280L)

            var totalBase = 0L
            var collectedOrb = 0
            var step = 0

            while (step < 4) {
                val counts = mutableMapOf<String, MutableList<Pair<Int, Int>>>()
                for (r in 0 until 5) {
                    for (c in 0 until 6) {
                        val cell = cur[r][c]
                        if (!cell.isOrb) {
                            counts.getOrPut(cell.glyph) { mutableListOf() }.add(r to c)
                        }
                    }
                }
                val winningGroups = counts.filterValues { it.size >= 8 }
                if (winningGroups.isEmpty()) break

                val matchedCoords = winningGroups.values.flatten().toSet()
                val stepWin = winningGroups.values.sumOf { (bet * it.size * 0.14).toLong().coerceAtLeast(bet / 3) }
                totalBase += stepWin

                // Collect lightning orbs on screen
                for (r in 0 until 5) {
                    for (c in 0 until 6) {
                        val cell = cur[r][c]
                        if (cell.isOrb) collectedOrb += cell.orbMult
                    }
                }
                totalOrbMult = collectedOrb
                SoundSynthesizer.playMatch(step + 2)

                cur = cur.mapIndexed { r, row ->
                    row.mapIndexed { c, cell ->
                        cell.copy(matched = (r to c) in matchedCoords)
                    }
                }
                grid = cur
                statusText = "Tumble ${step + 1}: +${formatCoins(stepWin)} ${if (collectedOrb > 0) "⚡x$collectedOrb" else ""}"
                delay(480L)

                var nextId = System.nanoTime()
                cur = MutableList(5) { MutableList(6) { randomZeusCell(nextId++) } }
                grid = cur
                delay(280L)
                step++
            }

            val finalWin = if (totalOrbMult > 0) totalBase * totalOrbMult.coerceAtMost(25) else totalBase
            roundWin = finalWin
            if (finalWin > 0L) {
                onAwardWin(
                    state.activeGame?.title ?: "PETIR LANGIT",
                    bet,
                    finalWin,
                    if (totalOrbMult > 0) "Pay-Anywhere ⚡x$totalOrbMult" else "Pay-Anywhere 6×5",
                )
                statusText = if (totalOrbMult > 0) "PETIR x$totalOrbMult! Menang +${formatCoins(finalWin)}!" else "Total Menang: +${formatCoins(finalWin)}!"
            } else {
                statusText = "Belum mencapai 8 simbol sama. Putar lagi!"
            }
            spinning = false
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        val previewPainter = if (LocalInspectionMode.current) painterResource(bgDrawable) else null
        AsyncImage(
            model = bgDrawable,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xCC061333), Color(0xAA081A45), Color(0xEE040B21)))),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Header
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xAA0D2E6B))
                        .border(1.dp, AzureBright, RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = if (totalOrbMult > 0) "⚡ x$totalOrbMult" else "MAX x100",
                        color = GoldBright,
                        fontFamily = FredokaFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                    )
                }
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = state.activeGame?.title ?: "PETIR LANGIT",
                        style = TextStyle(
                            fontFamily = BarlowCondensedFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp,
                            color = GoldBright,
                            shadow = Shadow(Color.Black, Offset(0f, 3f), 6f),
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text("Pay-Anywhere 6×5 • 8+ Simbol Pecah", color = Color(0xFFBAE6FD), fontSize = 9.5.sp)
                }
                IconButton(onClick = onClose, modifier = Modifier.testTag("thunder_close_btn")) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close), tint = Color.White)
                }
            }

            Spacer(Modifier.height(6.dp))

            // Status bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xCC0A2254))
                    .border(1.dp, GoldPrimary.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(statusText, color = GoldBright, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }

            Spacer(Modifier.height(10.dp))

            // 6x5 Grid
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.06f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xE608142E))
                        .border(3.dp, Brush.verticalGradient(listOf(AzureBright, GoldBright, AzureBright)), RoundedCornerShape(18.dp))
                        .padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    grid.forEach { row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            row.forEach { cell ->
                                val sc by animateFloatAsState(
                                    if (cell.matched) 1.12f else 1f,
                                    spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                    label = "zeusScale",
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .scale(sc)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            when {
                                                cell.matched -> Brush.verticalGradient(listOf(GoldBright, GoldDeep))
                                                cell.isOrb -> Brush.radialGradient(listOf(Color(0xFF38BDF8), Color(0xFF1D4ED8)))
                                                else -> Brush.verticalGradient(listOf(Color(0xFF142D5C), Color(0xFF0A1B3B)))
                                            }
                                        )
                                        .border(
                                            if (cell.isOrb || cell.matched) 1.8.dp else 0.8.dp,
                                            if (cell.isOrb) GoldBright else if (cell.matched) Color.White else Color(0xFF284D94),
                                            RoundedCornerShape(8.dp),
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (cell.isOrb) {
                                        Text(
                                            text = cell.glyph,
                                            color = GoldBright,
                                            fontFamily = BarlowCondensedFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp,
                                        )
                                    } else {
                                        Text(cell.glyph, fontSize = 22.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Metrics Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xE007142E))
                    .border(1.dp, AzureBright.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                ThunderStat("Saldo", formatCoins(state.cashBalance), GoldBright, Modifier.weight(1.2f))
                ThunderStat("Taruhan", formatCoins(state.currentBet), Color.White, Modifier.weight(0.9f))
                ThunderStat("WIN", formatCoins(roundWin), EmeraldBright, Modifier.weight(1f))
            }

            Spacer(Modifier.height(10.dp))

            // Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onDecreaseBet,
                    enabled = !spinning,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF15367A))
                        .border(1.5.dp, AzureBright, CircleShape),
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Bet -", tint = Color.White)
                }

                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(Color(0xFF7DD3FC), Color(0xFF0284C7), Color(0xFF0C4A6E))))
                        .border(3.5.dp, GoldBright, CircleShape)
                        .clickable(enabled = !spinning, onClick = { playRound() })
                        .testTag("thunder_spin_btn"),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(if (spinning) Icons.Default.Bolt else Icons.Default.Refresh, contentDescription = "Spin", tint = GoldBright, modifier = Modifier.size(30.dp))
                        Text("SPIN", color = Color.White, fontFamily = FredokaFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }

                IconButton(
                    onClick = onIncreaseBet,
                    enabled = !spinning,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF15367A))
                        .border(1.5.dp, AzureBright, CircleShape),
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Bet +", tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun ThunderStat(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Color(0xFFBAE6FD), fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
        Text(value, color = color, fontFamily = BarlowCondensedFamily, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, maxLines = 1)
    }
}
