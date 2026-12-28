package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.SoundSynthesizer
import com.example.data.AppUiState
import com.example.data.formatCoins
import com.example.ui.theme.AzureBright
import com.example.ui.theme.BarlowCondensedFamily
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FredokaFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.RubyHot
import com.example.ui.theme.TextSecondary
import java.util.Locale

@Composable
fun MinesScreen(
    state: AppUiState,
    onClose: () -> Unit,
    onTryDeductBet: (Long) -> Boolean,
    onAwardWin: (String, Long, Long, String) -> Unit,
    onIncreaseBet: () -> Unit,
    onDecreaseBet: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onClose)

    var bombCount by remember { mutableIntStateOf(5) }
    var playing by remember { mutableStateOf(false) }
    var activeBet by remember { mutableStateOf(0L) }
    var bombs by remember { mutableStateOf(emptySet<Int>()) }
    var revealed by remember { mutableStateOf(emptySet<Int>()) }
    var hitBomb by remember { mutableStateOf(false) }
    var currentMult by remember { mutableDoubleStateOf(1.0) }
    var statusText by remember { mutableStateOf("Pilih jumlah bom lalu tekan MULAI!") }

    fun startRound() {
        val bet = state.currentBet
        if (!onTryDeductBet(bet)) return
        activeBet = bet
        bombs = (0 until 25).shuffled().take(bombCount).toSet()
        revealed = emptySet()
        hitBomb = false
        currentMult = 1.0
        playing = true
        statusText = "Buka ubin untuk menemukan Permata 💎!"
    }

    fun pickTile(idx: Int) {
        if (!playing || idx in revealed) return
        revealed = revealed + idx
        if (idx in bombs) {
            playing = false
            hitBomb = true
            revealed = revealed + bombs
            statusText = "BOOM! Terkena bom. Mulai ronde baru!"
        } else {
            val safeFound = revealed.size
            val riskFactor = 1.0 + (bombCount.toDouble() / 16.0)
            currentMult = (1.0 + safeFound * 0.22 * riskFactor)
            SoundSynthesizer.playMatch(safeFound.coerceAtMost(5))
            statusText = "Aman! Multiplier ${String.format(Locale.US, "%.2fx", currentMult)} • Ambil koin kapan saja"
        }
    }

    fun cashOut() {
        if (!playing || revealed.isEmpty()) return
        playing = false
        val win = (activeBet * currentMult).toLong()
        revealed = revealed + bombs
        onAwardWin("MINES GEM", activeBet, win, "Mines ${String.format(Locale.US, "%.2fx", currentMult)}")
        statusText = "BERHASIL AMBIL +${formatCoins(win)} KOIN!"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0A142C), Color(0xFF13224A), Color(0xFF060C1A))))
            .padding(12.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Diamond, contentDescription = null, tint = AzureBright, modifier = Modifier.size(26.dp))
            Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                Text("MINES GEM 5×5", color = GoldBright, fontFamily = BarlowCondensedFamily, fontWeight = FontWeight.ExtraBold, fontSize = 23.sp)
                Text("Hindari Bom • Kumpulkan Permata", color = Color(0xFFBAE6FD), fontSize = 10.sp)
            }
            IconButton(onClick = onClose, modifier = Modifier.testTag("mines_close_btn")) {
                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close), tint = Color.White)
            }
        }

        // Bomb count selector
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(3, 5, 10).forEach { count ->
                val sel = bombCount == count
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (sel) RubyHot else Color(0xFF1A2B56))
                        .border(1.dp, if (sel) GoldBright else Color(0xFF334E8C), RoundedCornerShape(10.dp))
                        .clickable(enabled = !playing) { bombCount = count }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("$count BOM 💣", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        Text(statusText, color = if (hitBomb) RubyHot else GoldBright, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 6.dp))

        // 5x5 Mines Grid
        Box(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF081124))
                    .border(2.dp, AzureBright.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                for (r in 0 until 5) {
                    Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (c in 0 until 5) {
                            val idx = r * 5 + c
                            val isRev = idx in revealed
                            val isBomb = idx in bombs
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        when {
                                            isRev && isBomb -> Color(0xFF7F1D1D)
                                            isRev -> Color(0xFF065F46)
                                            else -> Color(0xFF1E356B)
                                        }
                                    )
                                    .border(
                                        1.5.dp,
                                        when {
                                            isRev && isBomb -> RubyHot
                                            isRev -> EmeraldBright
                                            else -> Color(0xFF3B63B8)
                                        },
                                        RoundedCornerShape(10.dp),
                                    )
                                    .clickable(enabled = playing && !isRev) { pickTile(idx) },
                                contentAlignment = Alignment.Center,
                            ) {
                                when {
                                    isRev && isBomb -> Text("💣", fontSize = 24.sp)
                                    isRev -> Text("💎", fontSize = 24.sp)
                                    else -> Text("?", color = Color(0x66FFFFFF), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Balance / Bet
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("Saldo Virtual", color = TextSecondary, fontSize = 10.sp)
                Text(formatCoins(state.cashBalance), color = GoldBright, fontFamily = BarlowCondensedFamily, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onDecreaseBet, enabled = !playing, modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF1E356B))) {
                    Icon(Icons.Default.Remove, contentDescription = "Bet -", tint = Color.White)
                }
                Text(formatCoins(state.currentBet), color = Color.White, fontFamily = BarlowCondensedFamily, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                IconButton(onClick = onIncreaseBet, enabled = !playing, modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF1E356B))) {
                    Icon(Icons.Default.Add, contentDescription = "Bet +", tint = Color.White)
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    if (playing) Brush.horizontalGradient(listOf(Color(0xFFF59E0B), GoldBright))
                    else Brush.horizontalGradient(listOf(EmeraldDeep, EmeraldPrimary, EmeraldBright))
                )
                .clickable(enabled = !playing || revealed.isNotEmpty()) {
                    if (playing) cashOut() else startRound()
                }
                .testTag("mines_action_btn"),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = if (playing) {
                    "AMBIL ${formatCoins((activeBet * currentMult).toLong())} KOIN (${String.format(Locale.US, "%.2fx", currentMult)})"
                } else {
                    "MULAI TAMBANG (${formatCoins(state.currentBet)})"
                },
                color = if (playing) Color(0xFF331B00) else Color(0xFF032112),
                fontFamily = FredokaFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
            )
        }
    }
}
