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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.graphics.Shadow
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
import com.example.audio.SoundSynthesizer
import com.example.data.AppUiState
import com.example.data.CardArtStyle
import com.example.data.formatCoins
import com.example.ui.theme.BarlowCondensedFamily
import com.example.ui.theme.EmeraldBright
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

private val drumSymbols = listOf("7", "💎", "👑", "BAR", "🍒", "⭐")

@Composable
fun Slot777Screen(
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

    val reels = remember { mutableStateListOf("7", "7", "7") }
    val locked = remember { mutableStateListOf(true, true, true) }
    var spinning by remember { mutableStateOf(false) }
    var lastWin by remember { mutableLongStateOf(0L) }
    var statusText by remember { mutableStateOf("Tarik Tuas / Spin untuk Jackpot 7-7-7 (50x)!") }

    val bgDrawable = if (state.activeGame?.artStyle == CardArtStyle.IMAGE_NEKO) {
        R.drawable.img_slot_neko_1798464260706
    } else {
        R.drawable.img_slot_royal777_1798464238020
    }

    fun spinDrums() {
        if (spinning) return
        val bet = state.currentBet
        if (!onTryDeductBet(bet)) return
        spinning = true
        lastWin = 0L
        locked[0] = false; locked[1] = false; locked[2] = false
        statusText = "Mesin drum berputar..."

        val target = if (Random.nextInt(100) < 44) {
            val pick = if (Random.nextInt(100) < 18) "7" else drumSymbols[Random.nextInt(drumSymbols.size)]
            if (Random.nextInt(100) < 42) listOf(pick, pick, pick)
            else listOf(pick, pick, drumSymbols[Random.nextInt(drumSymbols.size)])
        } else {
            List(3) { drumSymbols[Random.nextInt(drumSymbols.size)] }
        }

        scope.launch {
            // Staggered physical reel stop: reel 1 -> reel 2 -> reel 3!
            for (tick in 0..16) {
                for (r in 0..2) {
                    if (!locked[r]) reels[r] = drumSymbols[Random.nextInt(drumSymbols.size)]
                }
                if (tick == 6) {
                    locked[0] = true
                    reels[0] = target[0]
                    SoundSynthesizer.playClick()
                }
                if (tick == 11) {
                    locked[1] = true
                    reels[1] = target[1]
                    SoundSynthesizer.playClick()
                }
                if (tick == 16) {
                    locked[2] = true
                    reels[2] = target[2]
                    SoundSynthesizer.playClick()
                }
                delay(75L)
            }

            val mult = when {
                target.all { it == "7" } -> 50L
                target.all { it == "💎" } -> 25L
                target.all { it == "👑" } -> 15L
                target.all { it == "BAR" } -> 10L
                target.distinct().size == 1 -> 8L
                target.distinct().size == 2 -> 2L
                else -> 0L
            }
            val win = bet * mult
            lastWin = win
            if (win > 0L) {
                onAwardWin(state.activeGame?.title ?: "KASINO 777", bet, win, target.joinToString(" - "))
                statusText = "JACKPOT ${mult}x! +${formatCoins(win)} KOIN"
            } else {
                statusText = "Belum cocok, putar lagi!"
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
                .background(Brush.verticalGradient(listOf(Color(0xCC120624), Color(0xAA21093D), Color(0xEE090314)))),
        )

        Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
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
                    Text("Mesin Drum 3-Reel Klasik • Simulasi Lokal", color = Color(0xFFE9D5FF), fontSize = 10.sp)
                }
                IconButton(onClick = onClose, modifier = Modifier.testTag("slot777_close_btn")) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close), tint = Color.White)
                }
            }

            Spacer(Modifier.weight(1f))

            // 3-Reel Vegas Drum Cabinet with Neon Payline
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF581C87), Color(0xFF2E1065))))
                    .border(3.5.dp, Brush.verticalGradient(listOf(GoldBright, Color(0xFFEC4899), GoldBright)), RoundedCornerShape(26.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("★ JACKPOT 7-7-7 = 50X ★", color = GoldBright, fontFamily = BarlowCondensedFamily, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                Spacer(Modifier.height(14.dp))

                Box(contentAlignment = Alignment.Center) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF0A0217))
                            .border(2.5.dp, GoldPrimary, RoundedCornerShape(16.dp))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        reels.forEachIndexed { idx, sym ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(0.75f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.verticalGradient(listOf(Color(0xFFCBD5E1), Color.White, Color(0xFFCBD5E1))))
                                    .border(2.dp, if (locked[idx]) GoldPrimary else Color(0xFFEC4899), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = sym,
                                    color = if (sym == "7") RubyHot else Color(0xFF1E1B4B),
                                    fontFamily = BarlowCondensedFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = if (sym == "BAR") 30.sp else 48.sp,
                                )
                            }
                        }
                    }
                    // Glowing horizontal payline laser
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(Color(0x99FF3B54)),
                    )
                }

                Spacer(Modifier.height(14.dp))
                Text(statusText, color = GoldBright, fontFamily = FredokaFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp))
                Text("7=50x • 💎=25x • 👑=15x • BAR=10x • 2 sama=2x", color = Color(0xFFE9D5FF), fontSize = 10.sp)
            }

            Spacer(Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xDD130628))
                    .border(1.dp, GoldPrimary.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Saldo", color = Color(0xFFD8B4FE), fontSize = 10.sp)
                    Text(formatCoins(state.cashBalance), color = GoldBright, fontFamily = BarlowCondensedFamily, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Taruhan", color = Color(0xFFD8B4FE), fontSize = 10.sp)
                    Text(formatCoins(state.currentBet), color = Color.White, fontFamily = BarlowCondensedFamily, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("WIN", color = Color(0xFFD8B4FE), fontSize = 10.sp)
                    Text(formatCoins(lastWin), color = EmeraldBright, fontFamily = BarlowCondensedFamily, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onDecreaseBet,
                    enabled = !spinning,
                    modifier = Modifier.size(52.dp).clip(CircleShape).background(Color(0xFF3B126E)).border(1.5.dp, GoldPrimary, CircleShape),
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Bet -", tint = Color.White)
                }

                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(Color(0xFFFF6B81), RubyHot, RubyDeep)))
                        .border(3.5.dp, GoldBright, CircleShape)
                        .clickable(enabled = !spinning) { spinDrums() }
                        .testTag("slot777_spin_btn"),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Refresh, contentDescription = "Putar Drum", tint = Color.White, modifier = Modifier.size(30.dp))
                        Text("SPIN", color = GoldBright, fontFamily = FredokaFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }

                IconButton(
                    onClick = onIncreaseBet,
                    enabled = !spinning,
                    modifier = Modifier.size(52.dp).clip(CircleShape).background(Color(0xFF3B126E)).border(1.5.dp, GoldPrimary, CircleShape),
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Bet +", tint = Color.White)
                }
            }
        }
    }
}
