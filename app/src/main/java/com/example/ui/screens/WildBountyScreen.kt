package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.data.AppUiState
import com.example.data.BountyCell
import com.example.data.BountySymbol
import com.example.data.CardArtStyle
import com.example.data.formatCoins
import com.example.ui.components.VirtualCoinIcon
import com.example.ui.theme.BarlowCondensedFamily
import com.example.ui.theme.FredokaFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.RubyDeep
import com.example.ui.theme.RubyHot
import com.example.ui.theme.TextDarkOnGold

@Composable
fun WildBountyScreen(
    state: AppUiState,
    onClose: () -> Unit,
    onSpin: () -> Unit,
    onIncreaseBet: () -> Unit,
    onDecreaseBet: () -> Unit,
    onToggleTurbo: () -> Unit,
    onBuyFreeGame: () -> Unit,
    onStartAutoSpin: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onClose)

    var showRules by remember { mutableStateOf(false) }
    var showAutoMenu by remember { mutableStateOf(false) }
    var showBuyConfirm by remember { mutableStateOf(false) }
    val freeGameCost = state.currentBet * 50L
    val multipliers = listOf(1, 2, 4, 8, 16, 32)

    val bgDrawable = when (state.activeGame?.artStyle) {
        CardArtStyle.IMAGE_AZTEC -> R.drawable.img_slot_aztec_1798464236732
        CardArtStyle.IMAGE_MONKEY -> R.drawable.img_slot_monkey_1798464259461
        CardArtStyle.IMAGE_OCEAN -> R.drawable.img_slot_ocean_1798464259831
        else -> R.drawable.img_slot_bounty_1798464235888
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Lush full-bleed themed slot backdrop with dark vignette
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
                        listOf(Color(0xBB1E0A04), Color(0x99240D05), Color(0xEE0F0502))
                    )
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { showRules = true }) {
                    Icon(Icons.Default.Info, contentDescription = "Info", tint = GoldBright)
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = state.activeGame?.title ?: "WILD BOUNTY",
                        style = TextStyle(
                            fontFamily = BarlowCondensedFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 23.sp,
                            color = GoldBright,
                            shadow = Shadow(Color.Black, Offset(0f, 3f), 6f),
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Gold Frame -> WILD • Simulasi Koin Virtual",
                        color = Color(0xFFFFE4B5),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.horizontalGradient(listOf(RubyDeep, RubyHot)))
                        .border(1.dp, GoldBright, RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = state.lastWinMultiplierText,
                        color = Color.White,
                        fontFamily = BarlowCondensedFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("bounty_close_button"),
                ) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close), tint = Color.White)
                }
            }

            Spacer(Modifier.height(6.dp))

            // Doubling Multiplier Bar: x1 x2 x4 x8 x16 x32
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xDD2A1105))
                    .border(2.dp, GoldPrimary, RoundedCornerShape(14.dp))
                    .padding(horizontal = 6.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                multipliers.forEachIndexed { idx, mult ->
                    val active = state.bountyMultiplierIndex == idx
                    val bg by animateColorAsState(
                        if (active) Color(0xFFFFC107) else Color(0xFF4A200B),
                        label = "bountyMultBg",
                    )
                    val sc by animateFloatAsState(
                        if (active) 1.15f else 1f,
                        spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "bountyMultScale",
                    )
                    Box(
                        modifier = Modifier
                            .scale(sc)
                            .clip(RoundedCornerShape(8.dp))
                            .background(bg)
                            .border(
                                if (active) 1.5.dp else 1.dp,
                                if (active) Color.White else Color(0xFF92400E),
                                RoundedCornerShape(8.dp),
                            )
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = "x$mult",
                            color = if (active) TextDarkOnGold else Color(0xFFFDE68A),
                            fontFamily = FredokaFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Status / Free Game Ribbon
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (state.freeSpinsRemaining > 0) {
                            Brush.horizontalGradient(listOf(RubyDeep, Color(0xFFD97706)))
                        } else {
                            Brush.horizontalGradient(listOf(Color(0xCC3B1606), Color(0xCC78350F)))
                        }
                    )
                    .border(1.dp, GoldBright.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (state.freeSpinsRemaining > 0) {
                        "FREE GAME: ${state.freeSpinsRemaining}x (Mulai x8!) • ${state.statusBanner ?: ""}"
                    } else {
                        state.statusBanner ?: "Putar Wild Bounty untuk memicu Golden Frame WILD!"
                    },
                    color = GoldBright,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.height(12.dp))

            // Ornate Gold 5x3 Wild Bounty Reel Cabinet
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.12f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xEE2B1206), Color(0xEE180903), Color(0xEE2B1206))
                            )
                        )
                        .border(3.5.dp, Brush.verticalGradient(listOf(GoldBright, GoldDeep, GoldBright)), RoundedCornerShape(22.dp))
                        .padding(9.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        state.bountyBoard.forEach { row ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                row.forEach { cell ->
                                    BountyTileView(
                                        cell = cell,
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize(),
                                    )
                                }
                            }
                        }
                    }
                }

                // Floating BUY FREE GAME button
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 2.dp, end = 2.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFFFFE066), Color(0xFFE65100))))
                        .border(2.dp, Color(0xFFFFF8D6), RoundedCornerShape(14.dp))
                        .clickable(enabled = !state.isSpinning) { showBuyConfirm = true }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("bounty_buy_free_button"),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "BUY FREE x8",
                            color = TextDarkOnGold,
                            fontFamily = BarlowCondensedFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                        )
                        Text(
                            text = "${formatCoins(freeGameCost)} koin",
                            color = Color(0xFF451A03),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Metrics Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xE0230D04))
                    .border(1.2.dp, GoldPrimary.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                BountyStat("Saldo", formatCoins(state.cashBalance), GoldBright, Modifier.weight(1.2f))
                BountyStat("Taruhan", formatCoins(state.currentBet), Color.White, Modifier.weight(0.9f))
                BountyStat("WIN", formatCoins(state.totalRoundWin), Color(0xFF4ADE80), Modifier.weight(1f))
            }

            Spacer(Modifier.height(10.dp))

            // 5 Controls Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BountyRoundBtn(Icons.Default.Bolt, "Turbo", state.isTurbo, onToggleTurbo, true, "bounty_turbo_btn")
                BountyRoundBtn(Icons.Default.Remove, "Bet -", false, onDecreaseBet, !state.isSpinning, "bounty_bet_minus_btn")

                // Big Revolver-Gold Spin Button
                val spinScale by animateFloatAsState(
                    if (state.isSpinning) 0.91f else 1f,
                    spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "bountySpinScale",
                )
                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .scale(spinScale)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0xFFFFE066), Color(0xFFF59E0B), Color(0xFF9A3412))
                            )
                        )
                        .border(3.5.dp, Color(0xFFFFF8D6), CircleShape)
                        .clickable(enabled = !state.isSpinning, onClick = onSpin)
                        .testTag("bounty_spin_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Refresh, contentDescription = "Putar Slot", tint = TextDarkOnGold, modifier = Modifier.size(32.dp))
                        Text(
                            text = if (state.freeSpinsRemaining > 0) "FREE" else "SPIN",
                            color = TextDarkOnGold,
                            fontFamily = FredokaFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                        )
                    }
                }

                BountyRoundBtn(Icons.Default.Add, "Bet +", false, onIncreaseBet, !state.isSpinning, "bounty_bet_plus_btn")

                Box {
                    BountyRoundBtn(
                        Icons.Default.Autorenew,
                        if (state.autoSpinsRemaining > 0) "${state.autoSpinsRemaining}x" else "Auto",
                        state.autoSpinsRemaining > 0,
                        { if (state.autoSpinsRemaining > 0) onStartAutoSpin(0) else showAutoMenu = true },
                        true,
                        "bounty_auto_btn",
                    )
                    DropdownMenu(expanded = showAutoMenu, onDismissRequest = { showAutoMenu = false }) {
                        listOf(10, 25, 50).forEach { count ->
                            DropdownMenuItem(
                                text = { Text("Auto-Spin ${count}x") },
                                onClick = {
                                    showAutoMenu = false
                                    onStartAutoSpin(count)
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showBuyConfirm) {
        AlertDialog(
            onDismissRequest = { showBuyConfirm = false },
            title = { Text("Beli Free Game (Mulai x8)?", fontFamily = FredokaFamily) },
            text = { Text("Aktifkan 10x Free Game Wild Bounty dengan multiplier awal x8 menggunakan ${formatCoins(freeGameCost)} koin virtual lokal.") },
            confirmButton = {
                TextButton(onClick = { showBuyConfirm = false; onBuyFreeGame() }) {
                    Text("Aktifkan", color = GoldPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBuyConfirm = false }) { Text("Batal") }
            },
        )
    }

    if (showRules) {
        AlertDialog(
            onDismissRequest = { showRules = false },
            title = { Text("Panduan Wild Bounty", fontFamily = FredokaFamily) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("• Simbol cocok berurutan dari kiri ke kanan (3+ kolom).")
                    Text("• Ubin berbingkai EMAS berubah menjadi WILD saat pecah!")
                    Text("• Multiplier berlipat ganda tiap cascade: x1 → x2 → x4 → x8 → x16 → x32.")
                    Text("• Saat Free Game, multiplier selalu dimulai dari x8.")
                    Text("• 100% simulasi koin virtual lokal.")
                }
            },
            confirmButton = {
                TextButton(onClick = { showRules = false }) { Text("Mengerti") }
            },
        )
    }
}

@Composable
private fun BountyTileView(
    cell: BountyCell,
    modifier: Modifier = Modifier,
) {
    val scale by animateFloatAsState(
        targetValue = if (cell.isMatched) 1.09f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "bountyTileScale",
    )

    val bg = when {
        cell.isMatched -> Brush.verticalGradient(listOf(Color(0xFFFFF59D), Color(0xFFF59E0B)))
        cell.symbol == BountySymbol.WILD -> Brush.verticalGradient(listOf(Color(0xFFFFE066), Color(0xFFD97706)))
        cell.symbol == BountySymbol.SCATTER -> Brush.verticalGradient(listOf(Color(0xFFEF4444), Color(0xFF7F1D1D)))
        cell.isGoldFramed -> Brush.verticalGradient(listOf(Color(0xFF6B3410), Color(0xFF3E1906)))
        else -> Brush.verticalGradient(listOf(Color(0xFF3D2216), Color(0xFF23110A)))
    }

    val borderBrush = when {
        cell.isMatched -> Brush.verticalGradient(listOf(Color.White, GoldBright))
        cell.isGoldFramed -> Brush.verticalGradient(listOf(Color(0xFFFFF59D), GoldPrimary, GoldDeep))
        cell.symbol == BountySymbol.WILD -> Brush.verticalGradient(listOf(Color.White, GoldBright))
        cell.symbol == BountySymbol.SCATTER -> Brush.verticalGradient(listOf(GoldBright, Color(0xFFFF6B81)))
        else -> Brush.verticalGradient(listOf(Color(0xFF78350F), Color(0xFF451A03)))
    }

    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(if (cell.isGoldFramed || cell.isMatched) 2.5.dp else 1.5.dp, borderBrush, RoundedCornerShape(10.dp))
            .padding(2.dp),
        contentAlignment = Alignment.Center,
    ) {
        when (cell.symbol) {
            BountySymbol.WILD -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Star, contentDescription = "WILD", tint = Color(0xFF5C1D00), modifier = Modifier.size(22.dp))
                Text("WILD", color = Color(0xFF451A03), fontFamily = BarlowCondensedFamily, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            }
            BountySymbol.SCATTER -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                VirtualCoinIcon(size = 20.dp)
                Text("SCATTER", color = GoldBright, fontFamily = BarlowCondensedFamily, fontWeight = FontWeight.ExtraBold, fontSize = 9.5.sp)
            }
            BountySymbol.BADGE -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.LocalPolice, contentDescription = "Sheriff", tint = GoldBright, modifier = Modifier.size(24.dp))
                Text("SHERIFF", color = GoldBright, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
            }
            BountySymbol.COIN_BAG -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.MonetizationOn, contentDescription = "Karung Koin", tint = Color(0xFFFDE047), modifier = Modifier.size(24.dp))
                Text("BOUNTY", color = Color(0xFFFEF08A), fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
            }
            BountySymbol.COMPASS -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Explore, contentDescription = "Kompas", tint = Color(0xFF38BDF8), modifier = Modifier.size(24.dp))
                Text("KOMPAS", color = Color(0xFFBAE6FD), fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
            }
            BountySymbol.HAT -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🤠", fontSize = 21.sp)
                Text("TOPI", color = Color(0xFFFED7AA), fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
            }
            else -> {
                val color = when (cell.symbol) {
                    BountySymbol.ACE -> Color(0xFFFF6B81)
                    BountySymbol.KING -> GoldBright
                    BountySymbol.QUEEN -> Color(0xFF60A5FA)
                    else -> Color(0xFF34D399)
                }
                Text(
                    text = cell.symbol.code,
                    style = TextStyle(
                        fontFamily = FredokaFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        color = color,
                        shadow = Shadow(Color.Black, Offset(0f, 2f), 4f),
                    ),
                )
            }
        }
    }
}

@Composable
private fun BountyStat(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Color(0xFFFED7AA), fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
        Text(value, color = color, fontFamily = BarlowCondensedFamily, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, maxLines = 1)
    }
}

@Composable
private fun BountyRoundBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    enabled: Boolean,
    tag: String,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .testTag(tag),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(
                    if (active) Brush.verticalGradient(listOf(GoldBright, GoldDeep))
                    else Brush.verticalGradient(listOf(Color(0xFF5C260E), Color(0xFF2B1004)))
                )
                .border(1.5.dp, if (active) Color.White else GoldPrimary.copy(alpha = 0.7f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = label, tint = if (active) TextDarkOnGold else Color.White, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(2.dp))
        Text(label, color = if (active) GoldBright else Color(0xFFFED7AA), fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
    }
}
