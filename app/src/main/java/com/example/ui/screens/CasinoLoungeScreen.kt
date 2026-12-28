package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppUiState
import com.example.data.CardArtStyle
import com.example.data.formatCoins
import com.example.ui.theme.BarlowCondensedFamily
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FredokaFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.RubyHot
import com.example.ui.theme.TextDarkOnGold

@Composable
fun CasinoLoungeScreen(
    state: AppUiState,
    onClose: () -> Unit,
    onSpinClassic777: () -> Unit,
    onSpinWheel: () -> Unit,
    onIncreaseBet: () -> Unit,
    onDecreaseBet: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onClose)
    var modeTab by remember { mutableIntStateOf(0) } // 0 = Slot 777, 1 = Roda Kasino

    val bgDrawable = when (state.activeGame?.artStyle) {
        CardArtStyle.IMAGE_ROCKET -> R.drawable.img_slot_rocket_1798464257724
        CardArtStyle.IMAGE_CARDS -> R.drawable.img_slot_cards_1798464257724
        CardArtStyle.IMAGE_GEMS -> R.drawable.img_slot_gems_1798464261420
        else -> R.drawable.img_slot_royal777_1798464238020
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
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xCC120624), Color(0xB8180833), Color(0xEE090314))
                    )
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.activeGame?.title ?: "KASINO 777",
                        style = TextStyle(
                            fontFamily = BarlowCondensedFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp,
                            color = GoldBright,
                            shadow = Shadow(Color.Black, Offset(0f, 3f), 6f),
                        ),
                    )
                    Text(
                        text = "Simulasi Kasino Lokal • Bukan Uang Asli",
                        color = Color(0xFFE9D5FF),
                        fontSize = 10.sp,
                    )
                }
                IconButton(onClick = onClose, modifier = Modifier.testTag("casino_close_button")) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close), tint = Color.White)
                }
            }

            Spacer(Modifier.height(8.dp))

            // Mode Switch Tabs: Slot 777 | Roda Kasino
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xAA0C041A))
                    .border(1.2.dp, GoldPrimary.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                    .padding(4.dp),
            ) {
                listOf("🎰 Slot 777", "🎡 Roda Kasino").forEachIndexed { idx, title ->
                    val selected = modeTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (selected) Brush.horizontalGradient(listOf(GoldDeep, GoldBright))
                                else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                            )
                            .clickable { modeTab = idx }
                            .padding(vertical = 10.dp)
                            .testTag("casino_tab_$idx"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = title,
                            color = if (selected) TextDarkOnGold else Color(0xFFE9D5FF),
                            fontFamily = FredokaFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Active Mini-Game Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                if (modeTab == 0) {
                    Classic777Cabinet(
                        reels = state.classicReels,
                        statusBanner = state.statusBanner ?: "Cocokkan 3 simbol untuk Jackpot 777!",
                    )
                } else {
                    FortuneWheelSection(
                        targetRotationDeg = state.wheelRotationDeg,
                        prizeLabel = state.wheelLastPrizeLabel,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Balance / Bet / Win strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xDD130628))
                    .border(1.dp, GoldPrimary.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                CasinoStat("Saldo", formatCoins(state.cashBalance), GoldBright, Modifier.weight(1.2f))
                CasinoStat("Taruhan", formatCoins(state.currentBet), Color.White, Modifier.weight(0.9f))
                CasinoStat("WIN", formatCoins(state.totalRoundWin), EmeraldBright, Modifier.weight(1f))
            }

            Spacer(Modifier.height(12.dp))

            // Controls Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onDecreaseBet,
                    enabled = !state.isSpinning && !state.isWheelSpinning,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF3B126E))
                        .border(1.5.dp, GoldPrimary, CircleShape),
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Kurangi taruhan", tint = Color.White)
                }

                Box(
                    modifier = Modifier
                        .size(82.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                if (modeTab == 0) listOf(Color(0xFFFF6B81), RubyHot, Color(0xFF7F1D1D))
                                else listOf(EmeraldBright, EmeraldPrimary, EmeraldDeep)
                            )
                        )
                        .border(3.5.dp, GoldBright, CircleShape)
                        .clickable(enabled = !state.isSpinning && !state.isWheelSpinning) {
                            if (modeTab == 0) onSpinClassic777() else onSpinWheel()
                        }
                        .testTag("casino_spin_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Refresh, contentDescription = "Putar", tint = Color.White, modifier = Modifier.size(30.dp))
                        Text(
                            text = if (modeTab == 0) "SPIN" else "PUTAR",
                            color = GoldBright,
                            fontFamily = FredokaFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                        )
                    }
                }

                IconButton(
                    onClick = onIncreaseBet,
                    enabled = !state.isSpinning && !state.isWheelSpinning,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF3B126E))
                        .border(1.5.dp, GoldPrimary, CircleShape),
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah taruhan", tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun Classic777Cabinet(
    reels: List<String>,
    statusBanner: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF4C1D95), Color(0xFF1E0B3B))))
            .border(3.dp, Brush.verticalGradient(listOf(GoldBright, Color(0xFFEC4899), GoldBright)), RoundedCornerShape(24.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "★ ROYAL 777 JACKPOT ★",
            color = GoldBright,
            fontFamily = BarlowCondensedFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 20.sp,
            letterSpacing = 1.sp,
        )
        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF0A0217))
                .border(2.dp, GoldPrimary, RoundedCornerShape(16.dp))
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            reels.forEach { sym ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(0.85f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFFE5E7EB), Color.White, Color(0xFFD1D5DB))
                            )
                        )
                        .border(2.dp, GoldDeep, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = sym,
                        style = TextStyle(
                            fontFamily = BarlowCondensedFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (sym == "BAR") 32.sp else 48.sp,
                            color = if (sym == "7") RubyHot else Color(0xFF1E1B4B),
                            shadow = Shadow(Color(0x44000000), Offset(0f, 3f), 4f),
                        ),
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0x66000000))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = statusBanner,
                color = GoldBright,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "7-7-7 = 50x  •  💎-💎-💎 = 25x  •  3 Kembar = 10x  •  2 Kembar = 2x",
            color = Color(0xFFD8B4FE),
            fontSize = 10.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun FortuneWheelSection(
    targetRotationDeg: Float,
    prizeLabel: String,
) {
    val animatedRot by animateFloatAsState(
        targetValue = targetRotationDeg,
        animationSpec = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
        label = "wheelSpin",
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(260.dp),
            contentAlignment = Alignment.Center,
        ) {
            val segColors = listOf(
                Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFF10B981),
                Color(0xFF3B82F6), Color(0xFF8B5CF6), Color(0xFFEC4899),
                Color(0xFF06B6D4), Color(0xFFD97706),
            )
            Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                val r = size.minDimension / 2f
                val cx = size.width / 2f
                val cy = size.height / 2f
                rotate(degrees = animatedRot, pivot = Offset(cx, cy)) {
                    val sweep = 360f / segColors.size
                    segColors.forEachIndexed { idx, col ->
                        drawArc(
                            color = col,
                            startAngle = idx * sweep,
                            sweepAngle = sweep,
                            useCenter = true,
                            topLeft = Offset(cx - r, cy - r),
                            size = Size(r * 2, r * 2),
                        )
                    }
                    drawCircle(GoldBright, r, Offset(cx, cy), style = Stroke(width = 14f))
                    drawCircle(Color.White, r * 0.9f, Offset(cx, cy), style = Stroke(width = 3f))
                }
                // Pointer triangle at top
                val pointer = Path().apply {
                    moveTo(cx - 18f, 4f)
                    lineTo(cx + 18f, 4f)
                    lineTo(cx, 38f)
                    close()
                }
                drawPath(pointer, GoldBright)
                drawPath(pointer, Color(0xFF7A2800), style = Stroke(width = 3f))
            }

            // Center Hub
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(Color.White, GoldBright, GoldDeep)))
                    .border(3.dp, Color(0xFF5C1D00), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text("SPIN", color = TextDarkOnGold, fontFamily = FredokaFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        Spacer(Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xCC2E1065))
                .border(1.5.dp, GoldPrimary, RoundedCornerShape(14.dp))
                .padding(horizontal = 20.dp, vertical = 10.dp),
        ) {
            Text(
                text = prizeLabel,
                color = GoldBright,
                fontFamily = FredokaFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
            )
        }
    }
}

@Composable
private fun CasinoStat(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Color(0xFFD8B4FE), fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
        Text(value, color = color, fontFamily = BarlowCondensedFamily, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, maxLines = 1)
    }
}
