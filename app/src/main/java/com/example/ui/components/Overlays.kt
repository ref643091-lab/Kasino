package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.ChatBubble
import com.example.data.InboxMessage
import com.example.data.TransactionRecord
import com.example.data.formatCoins
import com.example.ui.theme.AzureBright
import com.example.ui.theme.AzurePrimary
import com.example.ui.theme.BarlowCondensedFamily
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FredokaFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyStroke
import com.example.ui.theme.NavyVault
import com.example.ui.theme.RubyHot
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun TransactionHistoryDialog(
    transactions: List<TransactionRecord>,
    onDismiss: () -> Unit,
) {
    val filters = listOf("SEMUA" to "Semua", "DEPOSIT" to "Deposit", "WITHDRAW" to "Penarikan", "GAME" to "Menang Game", "BONUS" to "Bonus")
    var selectedFilter by remember { mutableStateOf("SEMUA") }

    val filtered = remember(transactions, selectedFilter) {
        if (selectedFilter == "SEMUA") transactions
        else transactions.filter { it.type == selectedFilter }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(NavyAbyss)
                .border(1.5.dp, GoldPrimary.copy(alpha = 0.7f), RoundedCornerShape(22.dp)),
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(NavyVault, Color(0xFF153B7A))))
                    .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.History, contentDescription = null, tint = GoldBright, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Riwayat Transaksi", color = Color.White, fontFamily = FredokaFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("${transactions.size} catatan tersimpan lokal", color = TextSecondary, fontSize = 10.sp)
                }
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("history_close_button")) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close), tint = Color.White)
                }
            }

            // Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                filters.forEach { (key, label) ->
                    val active = selectedFilter == key
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (active) GoldPrimary else NavyCard)
                            .border(1.dp, if (active) GoldBright else NavyStroke, RoundedCornerShape(20.dp))
                            .clickable { selectedFilter = key }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                            .testTag("history_filter_${key.lowercase()}"),
                    ) {
                        Text(
                            text = label,
                            color = if (active) Color(0xFF331B00) else TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            // List
            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Belum ada transaksi pada kategori ini.", color = TextSecondary, fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp)
                        .padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(filtered.size) { idx ->
                        val tx = filtered[idx]
                        val (icon, tint, sign) = when (tx.type) {
                            "DEPOSIT" -> Triple(Icons.Default.AccountBalanceWallet, AzureBright, "+")
                            "WITHDRAW" -> Triple(Icons.Default.Payments, RubyHot, "-")
                            "GAME" -> Triple(Icons.Default.Casino, GoldBright, "+")
                            "VAULT" -> Triple(Icons.Default.Lock, Color(0xFF2DD4BF), "")
                            else -> Triple(Icons.Default.CardGiftcard, EmeraldBright, "+")
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(NavyCard)
                                .border(1.dp, NavyStroke, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(tint.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tx.title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                Text("${tx.method} • ${tx.timestamp}", color = TextSecondary, fontSize = 10.sp)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "$sign${formatCoins(tx.amount)}",
                                    color = if (tx.type == "WITHDRAW") RubyHot else EmeraldBright,
                                    fontFamily = BarlowCondensedFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 17.sp,
                                )
                                if (tx.bonus > 0L) {
                                    Text("+${formatCoins(tx.bonus)} bonus", color = GoldBright, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
fun InboxModal(
    messages: List<InboxMessage>,
    onMarkAllRead: () -> Unit,
    onReadMessage: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(NavyAbyss)
                .border(1.5.dp, AzureBright.copy(alpha = 0.7f), RoundedCornerShape(22.dp)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyVault)
                    .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.Mail, contentDescription = null, tint = GoldBright)
                Spacer(Modifier.width(8.dp))
                Text("Kotak Masuk", color = Color.White, fontFamily = FredokaFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = onMarkAllRead) {
                    Icon(Icons.Default.DoneAll, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Baca semua", color = EmeraldBright, fontSize = 11.sp)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close), tint = Color.White)
                }
            }
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(messages.size) { idx ->
                    val msg = messages[idx]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (msg.isRead) NavyCard else Color(0xFF173A7A))
                            .border(1.dp, if (msg.isRead) NavyStroke else GoldPrimary.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                            .clickable { onReadMessage(msg.id) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        if (!msg.isRead) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 4.dp, end = 8.dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(RubyHot),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(msg.title, color = if (msg.isRead) TextPrimary else GoldBright, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                Text(msg.time, color = TextSecondary, fontSize = 9.5.sp)
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(msg.body, color = TextSecondary, fontSize = 11.5.sp, lineHeight = 15.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SupportChatDialog(
    messages: List<ChatBubble>,
    onSend: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var draft by remember { mutableStateOf("") }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(NavyAbyss)
                .border(1.5.dp, EmeraldPrimary, RoundedCornerShape(22.dp)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyVault)
                    .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.SupportAgent, contentDescription = null, tint = EmeraldBright)
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Live Chat / CS Simulasi", color = Color.White, fontFamily = FredokaFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Asisten otomatis lokal • 100% simulasi", color = EmeraldBright, fontSize = 10.sp)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close), tint = Color.White)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(messages.size) { idx ->
                    val b = messages[idx]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (b.fromUser) Arrangement.End else Arrangement.Start,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth(0.82f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (b.fromUser) AzurePrimary else NavyCard)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Text(b.text, color = Color.White, fontSize = 12.5.sp, lineHeight = 16.sp)
                            Text(b.time, color = Color(0xCCFFFFFF), fontSize = 9.sp, modifier = Modifier.align(Alignment.End))
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Tulis pertanyaan...", fontSize = 12.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = NavyStroke,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                    ),
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onSend(draft)
                            draft = ""
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(EmeraldPrimary),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Kirim", tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun WinCelebrationOverlay(
    tier: String,
    amount: Long,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF78350F), Color(0xFF451A03), Color(0xFF1E0A04))
                    )
                )
                .border(3.dp, GoldBright, RoundedCornerShape(26.dp))
                .clickable(onClick = onDismiss)
                .padding(vertical = 28.dp, horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            VirtualCoinIcon(size = 54.dp)
            Spacer(Modifier.height(10.dp))
            Text(
                text = tier,
                color = GoldBright,
                fontFamily = BarlowCondensedFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 36.sp,
                letterSpacing = 1.5.sp,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "+${formatCoins(amount)}",
                color = EmeraldBright,
                fontFamily = BarlowCondensedFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 32.sp,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Koin Virtual Simulasi",
                color = Color(0xFFFDE68A),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.horizontalGradient(listOf(GoldPrimary, Color(0xFFD97706))))
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = 28.dp, vertical = 10.dp),
            ) {
                Text("Lanjut Main!", color = Color(0xFF331B00), fontFamily = FredokaFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

