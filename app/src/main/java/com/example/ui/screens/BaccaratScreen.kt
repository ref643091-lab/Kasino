package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.ui.theme.AzurePrimary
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

private data class PlayingCard(val rank: String, val suit: String, val value: Int, val isRed: Boolean)

private enum class BaccaratSide(val label: String, val multiplierText: String) {
    PLAYER("PLAYER", "2x"),
    TIE("SERI (TIE)", "9x"),
    BANKER("BANKER", "1.95x"),
}

private fun drawCard(): PlayingCard {
    val ranks = listOf("A" to 1, "2" to 2, "3" to 3, "4" to 4, "5" to 5, "6" to 6, "7" to 7, "8" to 8, "9" to 9, "10" to 0, "J" to 0, "Q" to 0, "K" to 0)
    val suits = listOf("♠" to false, "♥" to true, "♦" to true, "♣" to false)
    val r = ranks[Random.nextInt(ranks.size)]
    val s = suits[Random.nextInt(suits.size)]
    return PlayingCard(r.first, s.first, r.second, s.second)
}

private fun handPoints(cards: List<PlayingCard>): Int = cards.sumOf { it.value } % 10

@Composable
fun BaccaratScreen(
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

    var selectedSide by remember { mutableStateOf(BaccaratSide.PLAYER) }
    var dealing by remember { mutableStateOf(false) }
    var playerCards by remember { mutableStateOf(listOf(PlayingCard("A", "♠", 1, false), PlayingCard("8", "♥", 8, true))) }
    var bankerCards by remember { mutableStateOf(listOf(PlayingCard("K", "♦", 0, true), PlayingCard("7", "♣", 7, false))) }
    var statusText by remember { mutableStateOf("Pilih PLAYER, BANKER, atau SERI lalu bagikan kartu!") }
    val beadRoad = remember { mutableStateListOf("P", "B", "B", "P", "T", "P", "B") }

    fun dealRound() {
        if (dealing) return
        val bet = state.currentBet
        if (!onTryDeductBet(bet)) return
        dealing = true
        statusText = "Membagikan kartu..."

        scope.launch {
            val p1 = drawCard(); val b1 = drawCard()
            playerCards = listOf(p1)
            bankerCards = listOf(b1)
            SoundSynthesizer.playClick()
            delay(320L)

            val p2 = drawCard(); val b2 = drawCard()
            playerCards = listOf(p1, p2)
            bankerCards = listOf(b1, b2)
            SoundSynthesizer.playClick()
            delay(420L)

            var pHand = mutableListOf(p1, p2)
            var bHand = mutableListOf(b1, b2)

            if (handPoints(pHand) < 8 && handPoints(bHand) < 8) {
                if (handPoints(pHand) <= 5) {
                    pHand.add(drawCard())
                    playerCards = pHand.toList()
                    SoundSynthesizer.playClick()
                    delay(360L)
                }
                if (handPoints(bHand) <= 5) {
                    bHand.add(drawCard())
                    bankerCards = bHand.toList()
                    SoundSynthesizer.playClick()
                    delay(360L)
                }
            }

            val pPts = handPoints(pHand)
            val bPts = handPoints(bHand)
            val winner = when {
                pPts > bPts -> BaccaratSide.PLAYER
                bPts > pPts -> BaccaratSide.BANKER
                else -> BaccaratSide.TIE
            }
            val marker = when (winner) {
                BaccaratSide.PLAYER -> "P"
                BaccaratSide.BANKER -> "B"
                BaccaratSide.TIE -> "T"
            }
            beadRoad.add(0, marker)
            if (beadRoad.size > 12) beadRoad.removeAt(beadRoad.lastIndex)

            if (selectedSide == winner) {
                val win = when (winner) {
                    BaccaratSide.PLAYER -> bet * 2L
                    BaccaratSide.BANKER -> (bet * 195L) / 100L
                    BaccaratSide.TIE -> bet * 9L
                }
                onAwardWin("BACCARAT", bet, win, "${winner.label} ($pPts vs $bPts)")
                statusText = "${winner.label} MENANG ($pPts vs $bPts)! +${formatCoins(win)}"
            } else {
                statusText = "${winner.label} menang ($pPts vs $bPts). Coba ronde berikutnya!"
            }
            dealing = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF063826), Color(0xFF095239), Color(0xFF031F15))))
            .padding(12.dp),
    ) {
        // Header
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("MEJA BACCARAT", color = GoldBright, fontFamily = BarlowCondensedFamily, fontWeight = FontWeight.ExtraBold, fontSize = 23.sp)
                Text("Player vs Banker • Simulasi Kasino Lokal", color = Color(0xFFA7F3D0), fontSize = 10.sp)
            }
            IconButton(onClick = onClose, modifier = Modifier.testTag("baccarat_close_btn")) {
                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close), tint = Color.White)
            }
        }

        // Bead Road History
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            beadRoad.forEach { m ->
                val bg = when (m) {
                    "P" -> AzurePrimary
                    "B" -> RubyHot
                    else -> Color(0xFF16A34A)
                }
                Box(
                    modifier = Modifier.size(28.dp).clip(CircleShape).background(bg).border(1.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(m, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                }
            }
        }

        // Table Cards Area
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF0B5E41), Color(0xFF06422C))))
                .border(3.dp, GoldPrimary, RoundedCornerShape(24.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // BANKER
            CardHandRow(title = "BANKER", points = handPoints(bankerCards), cards = bankerCards, badgeColor = RubyHot)
            Text(statusText, color = GoldBright, fontFamily = FredokaFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.Center)
            // PLAYER
            CardHandRow(title = "PLAYER", points = handPoints(playerCards), cards = playerCards, badgeColor = AzurePrimary)
        }

        Spacer(Modifier.height(12.dp))

        // Side Selection Buttons
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            listOf(
                Triple(BaccaratSide.PLAYER, AzurePrimary, Modifier.weight(1f)),
                Triple(BaccaratSide.TIE, Color(0xFF16A34A), Modifier.weight(1f)),
                Triple(BaccaratSide.BANKER, RubyDeep, Modifier.weight(1f)),
            ).forEach { (side, col, mod) ->
                val selected = selectedSide == side
                Column(
                    modifier = mod
                        .clip(RoundedCornerShape(12.dp))
                        .background(col)
                        .border(if (selected) 2.5.dp else 1.dp, if (selected) GoldBright else Color(0x55FFFFFF), RoundedCornerShape(12.dp))
                        .clickable { selectedSide = side }
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(side.label, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    Text(side.multiplierText, color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Bet & Deal Bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("Saldo", color = Color(0xFFA7F3D0), fontSize = 10.sp)
                Text(formatCoins(state.cashBalance), color = GoldBright, fontFamily = BarlowCondensedFamily, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onDecreaseBet, enabled = !dealing, modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF0B5E41))) {
                    Icon(Icons.Default.Remove, contentDescription = "Bet -", tint = Color.White)
                }
                Text(formatCoins(state.currentBet), color = Color.White, fontFamily = BarlowCondensedFamily, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                IconButton(onClick = onIncreaseBet, enabled = !dealing, modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF0B5E41))) {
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
                .clickable(enabled = !dealing) { dealRound() }
                .testTag("baccarat_deal_btn"),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = if (dealing) "MEMBAGIKAN KARTU..." else "BAGIKAN KARTU (${selectedSide.label})",
                color = TextDarkOnGold,
                fontFamily = FredokaFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
            )
        }
    }
}

@Composable
private fun CardHandRow(title: String, points: Int, cards: List<PlayingCard>, badgeColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(badgeColor).padding(horizontal = 10.dp, vertical = 3.dp),
            ) {
                Text(title, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
            }
            Text("$points POIN", color = GoldBright, fontFamily = BarlowCondensedFamily, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            cards.forEach { card ->
                Column(
                    modifier = Modifier
                        .size(width = 62.dp, height = 88.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFFFFDF7))
                        .border(2.dp, GoldPrimary, RoundedCornerShape(10.dp))
                        .padding(6.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(card.rank, color = if (card.isRed) RubyHot else Color(0xFF0F172A), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    Text(card.suit, color = if (card.isRed) RubyHot else Color(0xFF0F172A), fontSize = 24.sp)
                }
            }
        }
    }
}
