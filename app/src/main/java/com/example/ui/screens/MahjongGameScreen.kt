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
import androidx.compose.material.icons.filled.Menu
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppUiState
import com.example.data.MahjongCell
import com.example.data.TileSymbol
import com.example.data.formatCoins
import com.example.ui.components.VirtualCoinIcon
import com.example.ui.theme.BarlowCondensedFamily
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FredokaFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryTileBottom
import com.example.ui.theme.IvoryTileEdge
import com.example.ui.theme.IvoryTileTop
import com.example.ui.theme.JadeBoardDark
import com.example.ui.theme.JadeBoardMid
import com.example.ui.theme.JadeFrameGold
import com.example.ui.theme.RubyDeep
import com.example.ui.theme.RubyHot
import com.example.ui.theme.TextDarkOnGold
import com.example.ui.theme.TileBlueSuit
import com.example.ui.theme.TileGreenSuit
import com.example.ui.theme.TileRedSuit

@Composable
fun MahjongGameScreen(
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

    var showRulesDialog by remember { mutableStateOf(false) }
    var showAutoMenu by remember { mutableStateOf(false) }
    var showBuyConfirm by remember { mutableStateOf(false) }
    val freeGameCost = state.currentBet * 50L
    val multipliers = listOf(1, 2, 3, 5)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A2920), Color(0xFF061B16), Color(0xFF04110E))
                )
            )
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        // Header Bar: Menu | Multiplier Bar | Mini Win Widget | Close X
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = { showRulesDialog = true },
                modifier = Modifier.testTag("game_menu_button"),
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = stringResource(R.string.cd_menu),
                    tint = GoldBright,
                )
            }

            // Game Title + Win Multiplier Pill
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = state.activeGame?.title ?: "MAHJONG EMAS",
                    style = TextStyle(
                        fontFamily = BarlowCondensedFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = GoldBright,
                        shadow = Shadow(Color.Black, Offset(0f, 2f), 4f),
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Simulasi Koin Virtual • 5x5 Cascade",
                    color = EmeraldBright.copy(alpha = 0.85f),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            // Mini Profile / Win 108X Widget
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
                modifier = Modifier.testTag("game_close_button"),
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.cd_close),
                    tint = Color.White,
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        // Multiplier Bar: x1 x2 x3 x5
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF051812))
                .border(1.2.dp, JadeFrameGold.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            multipliers.forEachIndexed { idx, mult ->
                val active = state.multiplierIndex == idx && (state.isSpinning || state.totalRoundWin > 0L)
                val bgColor by animateColorAsState(
                    targetValue = if (active) GoldPrimary else Color(0xFF103329),
                    label = "multBg",
                )
                val scale by animateFloatAsState(
                    targetValue = if (active) 1.14f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "multScale",
                )
                Box(
                    modifier = Modifier
                        .scale(scale)
                        .clip(RoundedCornerShape(10.dp))
                        .background(bgColor)
                        .border(
                            width = if (active) 1.5.dp else 1.dp,
                            color = if (active) Color(0xFFFFF8D6) else Color(0xFF285F4D),
                            shape = RoundedCornerShape(10.dp),
                        )
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "x$mult",
                        color = if (active) TextDarkOnGold else Color(0xFFA7D7C5),
                        fontFamily = FredokaFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Free Spin Indicator / Status Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(
                    if (state.freeSpinsRemaining > 0) {
                        Brush.horizontalGradient(listOf(RubyDeep, Color(0xFFD97706)))
                    } else {
                        Brush.horizontalGradient(listOf(JadeBoardDark, JadeBoardMid))
                    }
                )
                .border(1.dp, GoldPrimary.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            val bannerText = when {
                state.freeSpinsRemaining > 0 ->
                    "PUTARAN GRATIS: ${state.freeSpinsRemaining}x  •  ${state.statusBanner ?: ""}"
                else -> state.statusBanner ?: "Tekan Spin untuk mulai bermain!"
            }
            Text(
                text = bannerText,
                color = if (state.freeSpinsRemaining > 0) Color.White else GoldBright,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(Modifier.height(8.dp))

        // 5x5 Mahjong Tile Board
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0E4736), JadeBoardDark, Color(0xFF07221B))
                    )
                )
                .border(2.5.dp, JadeFrameGold, RoundedCornerShape(20.dp))
                .padding(8.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                state.board.forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        row.forEach { cell ->
                            MahjongTileView(
                                cell = cell,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize(),
                            )
                        }
                    }
                }
            }

            // Floating "BUY FREE GAME" button at bottom-right of board
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFFFFE066), Color(0xFFD97706))))
                    .border(2.dp, Color(0xFFFFF8D6), RoundedCornerShape(14.dp))
                    .clickable(enabled = !state.isSpinning) { showBuyConfirm = true }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("buy_free_game_button"),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.buy_free_game),
                        color = TextDarkOnGold,
                        fontFamily = BarlowCondensedFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        lineHeight = 13.sp,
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

        // Metrics Strip: Saldo | Taruhan | WIN
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF051812))
                .border(1.dp, JadeFrameGold.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            GameStatBox(
                label = stringResource(R.string.label_balance),
                value = formatCoins(state.cashBalance),
                valueColor = GoldBright,
                modifier = Modifier.weight(1.2f),
            )
            GameStatBox(
                label = stringResource(R.string.label_bet),
                value = formatCoins(state.currentBet),
                valueColor = Color.White,
                modifier = Modifier.weight(0.9f),
            )
            GameStatBox(
                label = stringResource(R.string.label_win),
                value = formatCoins(state.totalRoundWin),
                valueColor = EmeraldBright,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(10.dp))

        // 5 Main Bottom Controls: Turbo | - | BIG SPIN | + | Auto-Spin
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Turbo (Bolt)
            RoundControlBtn(
                icon = Icons.Default.Bolt,
                label = stringResource(R.string.label_turbo),
                active = state.isTurbo,
                onClick = onToggleTurbo,
                tag = "game_turbo_button",
            )

            // Decrease Bet (-)
            RoundControlBtn(
                icon = Icons.Default.Remove,
                label = "Bet -",
                active = false,
                onClick = onDecreaseBet,
                enabled = !state.isSpinning,
                tag = "game_bet_minus_button",
            )

            // Big Emerald-Gold Spin Button
            val spinScale by animateFloatAsState(
                targetValue = if (state.isSpinning) 0.92f else 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "spinScale",
            )
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .scale(spinScale)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(EmeraldBright, EmeraldPrimary, EmeraldDeep)
                        )
                    )
                    .border(3.5.dp, GoldBright, CircleShape)
                    .clickable(enabled = !state.isSpinning, onClick = onSpin)
                    .testTag("game_spin_button"),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Putar Papan",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp),
                    )
                    Text(
                        text = if (state.freeSpinsRemaining > 0) "FREE" else "SPIN",
                        color = GoldBright,
                        fontFamily = FredokaFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                    )
                }
            }

            // Increase Bet (+)
            RoundControlBtn(
                icon = Icons.Default.Add,
                label = "Bet +",
                active = false,
                onClick = onIncreaseBet,
                enabled = !state.isSpinning,
                tag = "game_bet_plus_button",
            )

            // Auto-Spin (10 / 25 / 50x)
            Box {
                RoundControlBtn(
                    icon = Icons.Default.Autorenew,
                    label = if (state.autoSpinsRemaining > 0) "${state.autoSpinsRemaining}x" else stringResource(R.string.label_auto_spin),
                    active = state.autoSpinsRemaining > 0,
                    onClick = {
                        if (state.autoSpinsRemaining > 0) {
                            onStartAutoSpin(0)
                        } else {
                            showAutoMenu = true
                        }
                    },
                    tag = "game_auto_button",
                )
                DropdownMenu(
                    expanded = showAutoMenu,
                    onDismissRequest = { showAutoMenu = false },
                ) {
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

    if (showBuyConfirm) {
        AlertDialog(
            onDismissRequest = { showBuyConfirm = false },
            title = { Text("Aktifkan Putaran Gratis?", fontFamily = FredokaFamily) },
            text = {
                Text(
                    "Beli 10x Free Game menggunakan ${formatCoins(freeGameCost)} koin virtual lokal (bukan uang asli)."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showBuyConfirm = false
                        onBuyFreeGame()
                    },
                ) {
                    Text("Aktifkan", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBuyConfirm = false }) {
                    Text("Batal")
                }
            },
        )
    }

    if (showRulesDialog) {
        AlertDialog(
            onDismissRequest = { showRulesDialog = false },
            title = { Text("Panduan Mahjong Cascade", fontFamily = FredokaFamily) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("• Cocokkan 3+ ubin identik secara mendatar atau vertikal.")
                    Text("• Mangkuk Emas WILD menggantikan semua simbol biasa.")
                    Text("• 3+ simbol SCATTER memicu 10x Putaran Gratis.")
                    Text("• Kemenangan beruntun menaikkan multiplier: x1 → x2 → x3 → x5.")
                    Text("• 100% simulasi koin virtual lokal tanpa uang asli.")
                }
            },
            confirmButton = {
                TextButton(onClick = { showRulesDialog = false }) {
                    Text("Mengerti", color = GoldPrimary, fontWeight = FontWeight.Bold)
                }
            },
        )
    }
}

@Composable
private fun MahjongTileView(
    cell: MahjongCell,
    modifier: Modifier = Modifier,
) {
    val scale by animateFloatAsState(
        targetValue = if (cell.isMatched) 1.09f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "tileScale",
    )

    val bgBrush = when {
        cell.isMatched -> Brush.verticalGradient(listOf(Color(0xFFFFF59D), GoldPrimary))
        cell.symbol == TileSymbol.WILD -> Brush.verticalGradient(listOf(Color(0xFFFFF3B0), Color(0xFFF59E0B)))
        cell.symbol == TileSymbol.SCATTER -> Brush.verticalGradient(listOf(Color(0xFFFF6B81), Color(0xFFB3122A)))
        else -> Brush.verticalGradient(listOf(IvoryTileTop, IvoryTileBottom))
    }

    val borderCol = when {
        cell.isMatched -> Color.White
        cell.symbol == TileSymbol.WILD -> Color(0xFFFFF9C4)
        cell.symbol == TileSymbol.SCATTER -> GoldBright
        else -> IvoryTileEdge
    }

    Box(
        modifier = modifier
            .scale(scale)
            .aspectRatio(0.84f, matchHeightConstraintsFirst = false)
            .clip(RoundedCornerShape(10.dp))
            .background(bgBrush)
            .border(if (cell.isMatched) 2.5.dp else 1.8.dp, borderCol, RoundedCornerShape(10.dp))
            .padding(3.dp),
        contentAlignment = Alignment.Center,
    ) {
        when (cell.symbol) {
            TileSymbol.WILD -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "WILD",
                        tint = Color(0xFF7A2800),
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "WILD",
                        color = Color(0xFF5C1D00),
                        fontFamily = BarlowCondensedFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                    )
                }
            }

            TileSymbol.SCATTER -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    VirtualCoinIcon(size = 20.dp)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "SCATTER",
                        color = GoldBright,
                        fontFamily = BarlowCondensedFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 9.5.sp,
                    )
                }
            }

            else -> {
                val glyphColor = when (cell.symbol) {
                    TileSymbol.WAN_ONE, TileSymbol.DRAGON_RED -> TileRedSuit
                    TileSymbol.BAMBOO, TileSymbol.DRAGON_GREEN -> TileGreenSuit
                    else -> TileBlueSuit
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = cell.symbol.displayLabel,
                        color = glyphColor,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        lineHeight = 22.sp,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = cell.symbol.code,
                        color = glyphColor.copy(alpha = 0.72f),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun GameStatBox(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            color = Color(0xFF9EC7B8),
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = value,
            color = valueColor,
            fontFamily = BarlowCondensedFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 17.sp,
            maxLines = 1,
        )
    }
}

@Composable
private fun RoundControlBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true,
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
                    if (active) {
                        Brush.verticalGradient(listOf(GoldBright, GoldDeep))
                    } else {
                        Brush.verticalGradient(listOf(Color(0xFF174A3B), Color(0xFF0B2A21)))
                    }
                )
                .border(1.5.dp, if (active) Color.White else JadeFrameGold.copy(alpha = 0.7f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) TextDarkOnGold else Color.White,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            color = if (active) GoldBright else Color(0xFFA7D7C5),
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}
