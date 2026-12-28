package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CardArtStyle
import com.example.ui.theme.BarlowCondensedFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.TextDarkOnGold

@Composable
fun VirtualCoinIcon(
    size: Dp = 20.dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(GoldBright, GoldPrimary, GoldDeep)
                )
            )
            .border(1.5.dp, Color(0xFFFFF5BF), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "K",
            color = TextDarkOnGold,
            fontSize = (size.value * 0.56f).sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = BarlowCondensedFamily,
            lineHeight = (size.value * 0.6f).sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun GameCardArtwork(
    artStyle: CardArtStyle,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val drawableRes = when (artStyle) {
        CardArtStyle.IMAGE_MAHJONG -> R.drawable.img_game_mahjong_1798463185955
        CardArtStyle.IMAGE_THUNDER -> R.drawable.img_game_thunder_1798463186695
        CardArtStyle.IMAGE_BOUNTY -> R.drawable.img_slot_bounty_1798464235888
        CardArtStyle.IMAGE_AZTEC -> R.drawable.img_slot_aztec_1798464236732
        CardArtStyle.IMAGE_ROYAL777 -> R.drawable.img_slot_royal777_1798464238020
        CardArtStyle.IMAGE_DRAGON -> R.drawable.img_slot_dragon_1798464239083
        CardArtStyle.IMAGE_MONKEY -> R.drawable.img_slot_monkey_1798464259461
        CardArtStyle.IMAGE_ROCKET -> R.drawable.img_slot_rocket_1798464257724
        CardArtStyle.IMAGE_OCEAN -> R.drawable.img_slot_ocean_1798464259831
        CardArtStyle.IMAGE_CARDS -> R.drawable.img_slot_cards_1798464257724
        CardArtStyle.IMAGE_GEMS -> R.drawable.img_slot_gems_1798464261420
        CardArtStyle.IMAGE_NEKO -> R.drawable.img_slot_neko_1798464260706
    }

    val previewPainter = if (LocalInspectionMode.current) painterResource(drawableRes) else null
    AsyncImage(
        model = drawableRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = modifier.fillMaxSize(),
    )
}

@Composable
fun HotRibbonBadge(
    text: String = "Hot",
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(topStart = 0.dp, bottomEnd = 10.dp, topEnd = 0.dp, bottomStart = 0.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFFFF2442), Color(0xFFFF6B35))
                )
            )
            .padding(horizontal = 7.dp, vertical = 2.dp),
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}
