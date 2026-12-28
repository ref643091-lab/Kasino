package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.SoundSynthesizer
import com.example.data.AppUiState
import com.example.data.formatCoins
import com.example.ui.theme.BarlowCondensedFamily
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FredokaFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.RubyDeep
import com.example.ui.theme.RubyHot
import com.example.ui.theme.TextDarkOnGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

private val redNumbers = setOf(1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36)
private val wheelOrder = listOf(0, 32, 15, 19, 4, 21, 2, 25, 17, 34, 6, 27, 13, 36, 11, 30, 8, 23, 10, 5, 24, 16, 33, 1, 20, 14, 31, 9, 22, 18, 29, 7, 28, 12, 35, 3, 26)

private enum class RouletteBet(val label: String, val payout: Int) {
    RED("MERAH 2x", 2),
    BLACK("HITAM 2x", 2),
    EVEN("GENAP 2x", 2),
    ODD("GANJIL 2x", 2),
    LOW("1–18 (2x)", 2),
    HIGH("19–36 (2x)", 2),
    ZERO("HIJAU 0 (36x)", 36),
}

@Composable
fun RouletteScreen(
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

    var selectedBet by remember { mutableStateOf(RouletteBet.RED) }
    var spinning by remember { mutableStateOf(false) }
    var wheelAngle by remember { mutableFloatStateOf(0f) }
    var lastNumber by remember { mutableIntStateOf(7) }
    var statusText by remember { mutableStateOf("Pilih taruhan di bawah lalu putar roda!") }
    val history = remember { mutableStateListOf(7, 18, 0, 26, 11, 32) }

    val animatedAngle by animateFloatAsState(
        targetValue = wheelAngle,
        animationSpec = tween(durationMillis = 2500, easing = FastOutSlowInEasing),
        label = "rouletteRot",
    )

    fun spinWheel() {
        if (spinning) return
        val bet = state.currentBet
        if (!onTryDeductBet(bet)) return
        spinning = true
        val landedIdx = Random.nextInt(wheelOrder.size)
        val landedNumber = wheelOrder[landedIdx]
        val segDeg = 360f / wheelOrder.size
        wheelAngle += 1440f + (landedIdx * segDeg)
        statusText = "Bola berputar..."

        scope.launch {
            delay(2550L)
            lastNumber = landedNumber
            history.add(0, landedNumber)
            if (history.size > 10) history.removeAt(history.lastIndex)

            val isRed = landedNumber in redNumbers
            val won = when (selectedBet) {
                RouletteBet.RED -> isRed
                RouletteBet.BLACK -> landedNumber != 0 && !isRed
                RouletteBet.EVEN -> landedNumber != 0 && landedNumber % 2 == 0
                RouletteBet.ODD -> landedNumber % 2 == 1
                RouletteBet.LOW -> landedNumber in 1..18
                RouletteBet.HIGH -> landedNumber in 19..36
                RouletteBet.ZERO -> landedNumber == 0
            }
            val colorName = when {
                landedNumber == 0 -> "HIJAU"
                isRed -> "MERAH"
                else -> "HITAM"
            }
            if (won) {
                val winAmount = bet * selectedBet.payout
                SoundSynthesizer.playMatch(3)
                onAwardWin("ROULETTE", bet, winAmount, "$landedNumber $colorName (${selectedBet.label})")
                statusText = "KELUAR $landedNumber $colorName! MENANG +${formatCoins(winAmount)}"
            } else {
                statusText = "Keluar $landedNumber $colorName. Coba lagi!"
            }
            spinning = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF062C1E), Color(0xFF0B422E), Color(0xFF041710))))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Header
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("ROULETTE EROPA", color = GoldBright, fontFamily = BarlowCondensedFamily, fontWeight = FontWeight.ExtraBold, fontSize = 23.sp)
                Text("Roda 0–36 • Meja Hijau Kasino Virtual", color = Color(0xFFA7F3D0), fontSize = 10.sp)
            }
            IconButton(onClick = onClose, modifier = Modifier.testTag("roulette_close_btn")) {
                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close), tint = Color.White)
            }
        }

        // Last number history strip
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            history.forEach { num ->
                val bg = when {
                    num == 0 -> Color(0xFF15803D)
                    num in redNumbers -> Color(0xFFDC2626)
                    else -> Color(0xFF18181B)
                }
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(bg)
                        .border(1.dp, GoldBright.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("$num", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }

        // Wheel Canvas
        Box(
            modifier = Modifier.size(220.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                val r = size.minDimension / 2f
                val cx = size.width / 2f
                val cy = size.height / 2f
                val sweep = 360f / wheelOrder.size
                rotate(degrees = animatedAngle, pivot = Offset(cx, cy)) {
                    wheelOrder.forEachIndexed { idx, num ->
                        val col = when {
                            num == 0 -> Color(0xFF16A34A)
                            num in redNumbers -> Color(0xFFB91C1C)
                            else -> Color(0xFF111827)
                        }
                        drawArc(col, idx * sweep, sweep, true, Offset(cx - r, cy - r), Size(r * 2, r * 2))
                    }
                    drawCircle(GoldPrimary, r, Offset(cx, cy), style = Stroke(width = 16f))
                    drawCircle(Color(0xFF78350F), r * 0.72f, Offset(cx, cy), style = Stroke(width = 10f))
                    // Golden ball resting near inner rim
                    drawCircle(Color.White, radius = 9f, center = Offset(cx, cy - r * 0.80f))
                }
                // Pointer
                val ptr = Path().apply {
                    moveTo(cx - 14f, 0f)
                    lineTo(cx + 14f, 0f)
                    lineTo(cx, 26f)
                    close()
                }
                drawPath(ptr, GoldBright)
            }
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            lastNumber == 0 -> Color(0xFF15803D)
                            lastNumber in redNumbers -> RubyDeep
                            else -> Color(0xFF0F172A)
                        }
                    )
                    .border(3.dp, GoldBright, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text("$lastNumber", color = GoldBright, fontFamily = BarlowCondensedFamily, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp)
            }
        }

        Spacer(Modifier.height(6.dp))
        Text(statusText, color = GoldBright, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(10.dp))

        // Betting Table Grid
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                RouletteBetButton(RouletteBet.RED, selectedBet == RouletteBet.RED, Color(0xFFDC2626), Modifier.weight(1f)) { selectedBet = RouletteBet.RED }
                RouletteBetButton(RouletteBet.BLACK, selectedBet == RouletteBet.BLACK, Color(0xFF1F2937), Modifier.weight(1f)) { selectedBet = RouletteBet.BLACK }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                RouletteBetButton(RouletteBet.EVEN, selectedBet == RouletteBet.EVEN, Color(0xFF0F766E), Modifier.weight(1f)) { selectedBet = RouletteBet.EVEN }
                RouletteBetButton(RouletteBet.ODD, selectedBet == RouletteBet.ODD, Color(0xFF0F766E), Modifier.weight(1f)) { selectedBet = RouletteBet.ODD }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                RouletteBetButton(RouletteBet.LOW, selectedBet == RouletteBet.LOW, Color(0xFF1E3A8A), Modifier.weight(1f)) { selectedBet = RouletteBet.LOW }
                RouletteBetButton(RouletteBet.HIGH, selectedBet == RouletteBet.HIGH, Color(0xFF1E3A8A), Modifier.weight(1f)) { selectedBet = RouletteBet.HIGH }
            }
            RouletteBetButton(RouletteBet.ZERO, selectedBet == RouletteBet.ZERO, Color(0xFF16A34A), Modifier.fillMaxWidth()) { selectedBet = RouletteBet.ZERO }
        }

        Spacer(Modifier.weight(1f))

        // Bet & Spin Bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("Saldo", color = Color(0xFFA7F3D0), fontSize = 10.sp)
                Text(formatCoins(state.cashBalance), color = GoldBright, fontFamily = BarlowCondensedFamily, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onDecreaseBet, enabled = !spinning, modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF0D5C40))) {
                    Icon(Icons.Default.Remove, contentDescription = "Bet -", tint = Color.White)
                }
                Text(formatCoins(state.currentBet), color = Color.White, fontFamily = BarlowCondensedFamily, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                IconButton(onClick = onIncreaseBet, enabled = !spinning, modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF0D5C40))) {
                    Icon(Icons.Default.Add, contentDescription = "Bet +", tint = Color.White)
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.horizontalGradient(listOf(GoldDeep, GoldPrimary, GoldBright)))
                .clickable(enabled = !spinning) { spinWheel() }
                .testTag("roulette_spin_btn"),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = if (spinning) "MEMUTAR RODA..." else "PUTAR ROULETTE (${selectedBet.label})",
                color = TextDarkOnGold,
                fontFamily = FredokaFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
            )
        }
    }
}

@Composable
private fun RouletteBetButton(
    bet: RouletteBet,
    selected: Boolean,
    bgColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(if (selected) 2.5.dp else 1.dp, if (selected) GoldBright else Color(0x55FFFFFF), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(bet.label, color = if (selected) GoldBright else Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
    }
}
