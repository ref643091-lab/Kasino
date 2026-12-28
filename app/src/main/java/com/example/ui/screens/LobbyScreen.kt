package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.Water
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppUiState
import com.example.data.GameCatalog
import com.example.data.GameCategory
import com.example.data.GameItem
import com.example.data.formatCoins
import com.example.ui.components.GameCardArtwork
import com.example.ui.components.HotRibbonBadge
import com.example.ui.components.VirtualCoinIcon
import com.example.ui.theme.AzureBright
import com.example.ui.theme.AzurePrimary
import com.example.ui.theme.BarlowCondensedFamily
import com.example.ui.theme.FredokaFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyCardElevated
import com.example.ui.theme.NavyStroke
import com.example.ui.theme.NavyVault
import com.example.ui.theme.RubyHot
import com.example.ui.theme.TextDarkOnGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LobbyScreen(
    state: AppUiState,
    onOpenWallet: () -> Unit,
    onOpenDeposit: () -> Unit,
    onOpenInbox: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenPromo: () -> Unit,
    onSelectCategory: (GameCategory) -> Unit,
    onSearchChange: (String) -> Unit,
    onGameClick: (GameItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val filteredGames = remember(state.selectedCategory, state.searchQuery) {
        GameCatalog.games.filter { game ->
            val matchCat = state.selectedCategory == GameCategory.ALL || game.category == state.selectedCategory
            val matchQuery = state.searchQuery.isBlank() ||
                game.title.contains(state.searchQuery, ignoreCase = true) ||
                game.subtitle.contains(state.searchQuery, ignoreCase = true)
            matchCat && matchQuery
        }
    }

    val gameRows = remember(filteredGames) { filteredGames.chunked(3) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A1D44), Color(0xFF08142C), NavyAbyss)
                )
            ),
    ) {
        // Top Bar
        LobbyTopBar(
            vipLevel = state.vipLevel,
            balance = state.cashBalance,
            unreadCount = state.unreadInboxCount,
            onAvatarClick = onOpenWallet,
            onAddCoinsClick = onOpenDeposit,
            onWalletClick = onOpenWallet,
            onInboxClick = onOpenInbox,
            onSupportClick = onOpenSupport,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Subtle Simulation Pill
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0x26FFC928))
                        .border(1.dp, Color(0x44FFC928), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    VirtualCoinIcon(size = 14.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Prototipe Simulasi Koin Virtual Lokal • Bukan Uang Asli",
                        color = GoldBright,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            // Hero Promo Banner
            item {
                HeroPromoBanner(
                    onClick = onOpenPromo,
                )
            }

            // Category Icon Tabs
            item {
                CategoryTabRow(
                    selectedCategory = state.selectedCategory,
                    onSelectCategory = onSelectCategory,
                )
            }

            // Real-time Search Bar
            item {
                LobbySearchBar(
                    query = state.searchQuery,
                    onQueryChange = onSearchChange,
                )
            }

            // 3-Column Live Virtual Jackpot Ticker
            item {
                JackpotTickerBar(
                    grand = state.jackpotGrand,
                    major = state.jackpotMajor,
                    minor = state.jackpotMinor,
                )
            }

            // 3-Column Game Grid
            if (gameRows.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(NavyCard)
                            .border(1.dp, NavyStroke, RoundedCornerShape(16.dp))
                            .padding(vertical = 32.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = GoldPrimary,
                            modifier = Modifier.size(38.dp),
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.empty_search_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.empty_search_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else {
                items(gameRows.size) { rowIndex ->
                    val rowGames = gameRows[rowIndex]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowGames.forEach { game ->
                            GameGridCard(
                                game = game,
                                onClick = { onGameClick(game) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(3 - rowGames.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun LobbyTopBar(
    vipLevel: Int,
    balance: Long,
    unreadCount: Int,
    onAvatarClick: () -> Unit,
    onAddCoinsClick: () -> Unit,
    onWalletClick: () -> Unit,
    onInboxClick: () -> Unit,
    onSupportClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(NavyVault)
            .border(width = 0.5.dp, color = Color(0x33284D94))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Avatar + VIP 7 badge + red dot
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable(onClick = onAvatarClick)
                .testTag("lobby_avatar_button"),
            contentAlignment = Alignment.Center,
        ) {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_player_avatar_1798463204058)
            } else null

            AsyncImage(
                model = R.drawable.img_player_avatar_1798463204058,
                contentDescription = stringResource(R.string.cd_avatar),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .border(2.dp, GoldPrimary, CircleShape),
            )
            // VIP pill overlapping bottom
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Brush.horizontalGradient(listOf(GoldDeep, GoldBright)))
                    .border(1.dp, Color(0xFFFFF7CC), RoundedCornerShape(8.dp))
                    .padding(horizontal = 5.dp, vertical = 1.dp),
            ) {
                Text(
                    text = "VIP $vipLevel",
                    color = TextDarkOnGold,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 9.sp,
                )
            }
            // Red notification dot
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-1).dp, y = 1.dp)
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(RubyHot)
                    .border(1.dp, NavyVault, CircleShape),
            )
        }

        Spacer(Modifier.width(6.dp))

        // Balance capsule + gold "+" button
        Row(
            modifier = Modifier
                .weight(1f)
                .height(38.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF061229))
                .border(1.dp, Color(0xFF2D56A3), RoundedCornerShape(20.dp))
                .clickable(onClick = onAddCoinsClick)
                .padding(start = 6.dp, end = 4.dp)
                .testTag("lobby_balance_pill"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            VirtualCoinIcon(size = 22.dp)
            Spacer(Modifier.width(6.dp))
            Text(
                text = formatCoins(balance),
                color = GoldBright,
                fontFamily = BarlowCondensedFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(GoldBright, GoldDeep)))
                    .border(1.dp, Color(0xFFFFF5BF), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.cd_add_coins),
                    tint = TextDarkOnGold,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        // Wallet icon
        IconButton(
            onClick = onWalletClick,
            modifier = Modifier.testTag("lobby_wallet_button"),
        ) {
            Icon(
                imageVector = Icons.Default.AccountBalanceWallet,
                contentDescription = stringResource(R.string.cd_wallet),
                tint = AzureBright,
                modifier = Modifier.size(24.dp),
            )
        }

        // Inbox icon with badge
        Box(contentAlignment = Alignment.Center) {
            IconButton(
                onClick = onInboxClick,
                modifier = Modifier.testTag("lobby_inbox_button"),
            ) {
                Icon(
                    imageVector = Icons.Default.Mail,
                    contentDescription = stringResource(R.string.cd_inbox),
                    tint = GoldBright,
                    modifier = Modifier.size(24.dp),
                )
            }
            if (unreadCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-6).dp, y = 6.dp)
                        .clip(CircleShape)
                        .background(RubyHot)
                        .border(1.dp, NavyVault, CircleShape)
                        .padding(horizontal = 4.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (unreadCount > 99) "99+" else unreadCount.toString(),
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 9.sp,
                    )
                }
            }
        }

        // Live Chat / CS icon
        IconButton(
            onClick = onSupportClick,
            modifier = Modifier.testTag("lobby_support_button"),
        ) {
            Icon(
                imageVector = Icons.Default.SupportAgent,
                contentDescription = stringResource(R.string.cd_live_chat),
                tint = Color(0xFF33E289),
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun HeroPromoBanner(
    onClick: () -> Unit,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_promo_banner_1798463184389)
    } else null

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 7.2f)
            .clip(RoundedCornerShape(18.dp))
            .border(1.5.dp, GoldPrimary, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("lobby_promo_banner"),
    ) {
        AsyncImage(
            model = R.drawable.img_promo_banner_1798463184389,
            contentDescription = stringResource(R.string.promo_banner_title),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        // Left gradient scrim so Bahasa Indonesia copy is crystal clear
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to Color(0xE605163B),
                        0.55f to Color(0xCC0A255E),
                        1.0f to Color(0x11000000),
                    )
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Brush.horizontalGradient(listOf(GoldDeep, GoldBright)))
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text(
                    text = "PROMO REFERRAL",
                    color = TextDarkOnGold,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            Spacer(Modifier.height(5.dp))
            Text(
                text = stringResource(R.string.promo_banner_title),
                style = TextStyle(
                    fontFamily = FredokaFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    color = GoldBright,
                    shadow = Shadow(Color(0xAA000000), Offset(0f, 3f), 6f),
                ),
                modifier = Modifier.fillMaxWidth(0.68f),
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.promo_banner_desc),
                color = Color(0xFFE6EEFF),
                fontSize = 10.5.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(0.64f),
            )
        }
    }
}

@Composable
private fun CategoryTabRow(
    selectedCategory: GameCategory,
    onSelectCategory: (GameCategory) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        GameCategory.entries.forEach { category ->
            val isSelected = category == selectedCategory
            val icon = categoryIcon(category)
            Box {
                Column(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isSelected) {
                                Brush.verticalGradient(listOf(AzureBright, AzurePrimary))
                            } else {
                                Brush.verticalGradient(listOf(NavyCardElevated, NavyCard))
                            }
                        )
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) GoldBright else NavyStroke,
                            shape = RoundedCornerShape(14.dp),
                        )
                        .clickable { onSelectCategory(category) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("category_tab_${category.name.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = category.label,
                        tint = if (isSelected) Color.White else GoldBright,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = category.label,
                        color = if (isSelected) Color.White else TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                }
                if (category.isHot) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 2.dp, y = (-4).dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(RubyHot)
                            .padding(horizontal = 4.dp, vertical = 1.dp),
                    ) {
                        Text(
                            text = "Hot",
                            color = Color.White,
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 9.sp,
                        )
                    }
                }
            }
        }
    }
}

private fun categoryIcon(category: GameCategory): ImageVector = when (category) {
    GameCategory.ALL -> Icons.Default.GridView
    GameCategory.ARCADE -> Icons.Default.Casino
    GameCategory.ACTION -> Icons.Default.Water
    GameCategory.CRASH -> Icons.Default.RocketLaunch
    GameCategory.SPIN -> Icons.Default.TrackChanges
    GameCategory.CARD -> Icons.Default.Style
}

@Composable
private fun LobbySearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF06132E))
            .border(1.dp, NavyStroke, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text(
                    text = stringResource(R.string.search_placeholder),
                    color = TextSecondary.copy(alpha = 0.7f),
                    fontSize = 13.sp,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium),
                cursorBrush = SolidColor(GoldPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lobby_search_input"),
            )
        }
        if (query.isNotEmpty()) {
            IconButton(onClick = { onQueryChange("") }) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.cd_close),
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun JackpotTickerBar(
    grand: Long,
    major: Long,
    minor: Long,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        JackpotCounterCell("GRAND", grand, Color(0xFFFFD447), Color(0xFF541C00), Modifier.weight(1f))
        JackpotCounterCell("MAJOR", major, Color(0xFF47B5FF), Color(0xFF0A2A66), Modifier.weight(1f))
        JackpotCounterCell("MINOR", minor, Color(0xFF33E289), Color(0xFF083D24), Modifier.weight(1f))
    }
}

@Composable
private fun JackpotCounterCell(
    label: String,
    value: Long,
    accent: Color,
    bgBottom: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF0A1B3D), bgBottom)))
            .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
            .padding(vertical = 5.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            color = accent,
            fontSize = 8.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.8.sp,
        )
        Text(
            text = formatCoins(value),
            color = Color.White,
            fontFamily = BarlowCondensedFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            maxLines = 1,
        )
    }
}

@Composable
private fun GameGridCard(
    game: GameItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .aspectRatio(0.78f)
            .clip(RoundedCornerShape(14.dp))
            .background(NavyCard)
            .border(1.2.dp, GoldPrimary.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("game_card_${game.id}"),
    ) {
        GameCardArtwork(
            artStyle = game.artStyle,
            contentDescription = game.title,
            modifier = Modifier.fillMaxSize(),
        )
        // Bottom scrim for bold gold game title
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0xCC061024), Color(0xF5040A18))
                    )
                ),
        )
        if (game.isHot) {
            HotRibbonBadge(
                text = stringResource(R.string.badge_hot),
                modifier = Modifier.align(Alignment.TopStart),
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 5.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = game.title,
                style = TextStyle(
                    fontFamily = BarlowCondensedFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = GoldBright,
                    shadow = Shadow(Color.Black, Offset(0f, 2f), 4f),
                    textAlign = TextAlign.Center,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = game.subtitle,
                color = Color(0xFFD2E2FF),
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
            )
        }
    }
}
