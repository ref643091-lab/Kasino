package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.RubyDeep
import com.example.ui.theme.RubyHot
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.random.Random

@Composable
fun CrashRocketScreen(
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

    var flying by remember { mutableStateOf(false) }
    var crashed by remember { mutableStateOf(false) }
    var cashedOut by remember { mutableStateOf(false) }
    var multiplier by remember { mutableDoubleStateOf(1.00) }
    var activeBet by remember { mutableStateOf(0L) }
    var crashPoint by remember { mutableDoubleStateOf(2.50) }
    val history = remember { mutableStateListOf(1.82, 4.15, 1.24, 9.60, 2.38, 1.11) }

    fun startFlight() {
        if (flying) return
        val bet = state.currentBet
        if (!onTryDeductBet(bet)) return
        activeBet = bet
        crashed = false
        cashedOut = false
        multiplier = 1.00
        // Weighted realistic crash curve
        val r = Random.nextDouble()
        crashPoint = when {
            r < 0.22 -> 1.08 + Random.nextDouble() * 0.45
            r < 0.65 -> 1.55 + Random.nextDouble() * 2.20
            r < 0.90 -> 3.75 + Random.nextDouble() * 6.50
            else -> 10.2 + Random.nextDouble() * 18.0
        }
        flying = true

        scope.launch {
            while (flying && multiplier < crashPoint) {
                delay(65L)
                multiplier += 0.02 + (multiplier * 0.025)
                if (multiplier >= crashPoint) {
                    multiplier = crashPoint
                    flying = false
                    crashed = true
                    history.add(0, multiplier)
                    if (history.size > 10) history.removeAt(history.lastIndex)
                }
            }
        }
    }

    fun cashOut() {
        if (!flying || cashedOut) return
        cashedOut = true
        flying = false
        val win = (activeBet * multiplier).toLong()
        SoundSynthesizer.playMatch(3)
        history.add(0, multiplier)
        if (history.size > 10) history.removeAt(history.lastIndex)
        onAwardWin("ROKET KILAT", activeBet, win, "Crash ${String.format(Locale.US, "%.2fx", multiplier)}")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0B0A29), Color(0xFF1A1042), Color(0xFF07051A))))
            .padding(12.dp),
    ) {
        // Header
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.RocketLaunch, contentDescription = null, tint = GoldBright, modifier = Modifier.size(26.dp))
            Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                Text("ROKET KILAT", color = GoldBright, fontFamily = BarlowCondensedFamily, fontWeight = FontWeight.ExtraBold, fontSize = 23.sp)
                Text("Crash Multiplier • Tarik Sebelum Meledak!", color = Color(0xFFC4B5FD), fontSize = 10.sp)
            }
            IconButton(onClick = onClose, modifier = Modifier.testTag("crash_close_btn")) {
                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close), tint = Color.White)
            }
        }

        Spacer(Modifier.height(8.dp))

        // History chips
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            history.forEach { h ->
                val col = when {
                    h >= 5.0 -> GoldBright
                    h >= 2.0 -> EmeraldBright
                    else -> Color(0xFFFF6B81)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(col.copy(alpha = 0.16f))
                        .border(1.dp, col.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                ) {
                    Text(String.format(Locale.US, "%.2fx", h), color = col, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Live Trajectory Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF0A0624), Color(0xFF1F124D))))
                .border(2.dp, if (crashed) RubyHot else if (cashedOut) EmeraldBright else GoldPrimary.copy(alpha = 0.7f), RoundedCornerShape(22.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                val w = size.width
                val h = size.height
                // Subtle grid
                for (i in 1..4) {
                    val y = h * (i / 5f)
                    drawLine(Color(0x22FFFFFF), Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                }
                val progress = ((multiplier - 1.0) / 8.0).coerceIn(0.05, 1.0).toFloat()
                val endX = w * progress
                val endY = h - (h * progress * 0.85f)
                val curve = Path().apply {
                    moveTo(0f, h)
                    quadraticTo(endX * 0.45f, h * 0.96f, endX, endY)
                }
                val fillPath = Path().apply {
                    addPath(curve)
                    lineTo(endX, h)
                    lineTo(0f, h)
                    close()
                }
                val lineColor = if (crashed) RubyHot else EmeraldBright
                drawPath(fillPath, Brush.verticalGradient(listOf(lineColor.copy(alpha = 0.35f), Color.Transparent)))
                drawPath(curve, lineColor, style = Stroke(width = 8f, cap = StrokeCap.Round))
                drawCircle(if (crashed) RubyHot else GoldBright, radius = 14f, center = Offset(endX, endY))
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = String.format(Locale.US, "%.2fx", multiplier),
                    color = when {
                        crashed -> RubyHot
                        cashedOut -> EmeraldBright
                        else -> GoldBright
                    },
                    fontFamily = BarlowCondensedFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 64.sp,
                )
                Text(
                    text = when {
                        crashed -> "BOOM! ROKET MELEDAK"
                        cashedOut -> "BERHASIL TARIK +${formatCoins((activeBet * multiplier).toLong())}!"
                        flying -> "TERBANG! TEKAN TARIK SEKARANG"
                        else -> "Siap Meluncur • Pasang Taruhan"
                    },
                    color = if (crashed) Color(0xFFFF8A80) else Color.White,
                    fontFamily = FredokaFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Balance / Bet
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF140B33))
                .border(1.dp, Color(0xFF4C1D95), RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("Saldo Virtual", color = TextSecondary, fontSize = 10.sp)
                Text(formatCoins(state.cashBalance), color = GoldBright, fontFamily = BarlowCondensedFamily, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                IconButton(
                    onClick = onDecreaseBet,
                    enabled = !flying,
                    modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF2E1065)),
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Bet -", tint = Color.White)
                }
                Text(formatCoins(state.currentBet), color = Color.White, fontFamily = BarlowCondensedFamily, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                IconButton(
                    onClick = onIncreaseBet,
                    enabled = !flying,
                    modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF2E1065)),
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Bet +", tint = Color.White)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Big Action Button: PASANG vs TARIK
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    if (flying) Brush.horizontalGradient(listOf(Color(0xFFF59E0B), GoldBright))
                    else Brush.horizontalGradient(listOf(EmeraldDeep, EmeraldPrimary, EmeraldBright))
                )
                .border(2.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                .clickable { if (flying) cashOut() else startFlight() }
                .testTag("crash_action_btn"),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = if (flying) {
                    "TARIK ${formatCoins((activeBet * multiplier).toLong())} KOIN"
                } else {
                    "PASANG & LUNCURKAN (${formatCoins(state.currentBet)})"
                },
                color = if (flying) Color(0xFF331B00) else Color(0xFF032112),
                fontFamily = FredokaFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
            )
        }
    }
}
