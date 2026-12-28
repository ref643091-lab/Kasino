package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppUiState
import com.example.data.formatCoins
import com.example.ui.components.TransactionHistoryDialog
import com.example.ui.theme.AzureBright
import com.example.ui.theme.AzurePrimary
import com.example.ui.theme.BarlowCondensedFamily
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FredokaFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyCardElevated
import com.example.ui.theme.NavyStroke
import com.example.ui.theme.NavyVault
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private data class WithdrawChannel(
    val id: String,
    val name: String,
    val icon: ImageVector,
)

private val genericChannels = listOf(
    WithdrawChannel("ewallet_a", "Dompet A", Icons.Default.AccountBalanceWallet),
    WithdrawChannel("ewallet_b", "Dompet B", Icons.Default.Wallet),
    WithdrawChannel("bank_lokal", "Bank Lokal", Icons.Default.AccountBalance),
    WithdrawChannel("va_sim", "Akun VA", Icons.Default.CreditCard),
    WithdrawChannel("instan_sim", "Transfer", Icons.Default.SwapHoriz),
)

private val quickWithdrawAmounts = listOf(
    50_000L to "50,000",
    100_000L to "100,000",
    200_000L to "200,000",
    500_000L to "500,000",
    1_000_000L to "1,000,000",
    -1L to "SEMUA",
)

@Composable
fun WithdrawScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onSwitchToDeposit: () -> Unit,
    onConfirmWithdraw: (Long, String) -> Boolean,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    var selectedChannelId by remember { mutableStateOf(genericChannels.first().id) }
    var amountInput by remember { mutableStateOf("") }
    var showHistory by remember { mutableStateOf(false) }
    var showInfo by remember { mutableStateOf(false) }
    var successAmount by remember { mutableStateOf<Long?>(null) }

    val selectedChannel = remember(selectedChannelId) {
        genericChannels.firstOrNull { it.id == selectedChannelId } ?: genericChannels.first()
    }
    val parsedAmount = amountInput.filter { it.isDigit() }.toLongOrNull() ?: 0L
    val activeAccount = state.linkedAccounts.firstOrNull()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0A1D44), NavyAbyss))),
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyVault)
                .border(0.5.dp, Color(0x33284D94))
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("withdraw_back_btn")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("PENARIKAN", color = GoldBright, fontFamily = BarlowCondensedFamily, fontWeight = FontWeight.ExtraBold, fontSize = 23.sp)
                Text("Simulasi Penarikan Koin Lokal • Biaya 0", color = TextSecondary, fontSize = 10.sp)
            }
            IconButton(onClick = { showHistory = true }, modifier = Modifier.testTag("withdraw_history_btn")) {
                Icon(Icons.Default.History, contentDescription = stringResource(R.string.cd_history), tint = AzureBright)
            }
            IconButton(onClick = { showInfo = true }) {
                Icon(Icons.Default.Info, contentDescription = stringResource(R.string.cd_info), tint = GoldBright)
            }
        }

        // Sub-nav switcher: Deposit | Penarikan
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF07142E))
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(NavyCard)
                    .clickable(onClick = onSwitchToDeposit)
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text("Deposit", color = TextSecondary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.horizontalGradient(listOf(AzurePrimary, AzureBright)))
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text("Penarikan", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 3 Balance Summary Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MiniBalanceCard("Tunai Virtual", state.cashBalance, GoldBright, Modifier.weight(1f))
                    MiniBalanceCard("Bisa Ditarik", state.withdrawableBalance, EmeraldBright, Modifier.weight(1f))
                    MiniBalanceCard("Bonus", state.bonusBalance, AzureBright, Modifier.weight(1f))
                }
            }

            // 5 Generic Channel Icons with active checkmark
            item {
                Text("Pilih Kanal Penarikan (Simulasi)", color = TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    genericChannels.forEach { channel ->
                        val active = channel.id == selectedChannelId
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) Color(0xFF1A3A78) else NavyCard)
                                .border(
                                    if (active) 2.dp else 1.dp,
                                    if (active) GoldBright else NavyStroke,
                                    RoundedCornerShape(12.dp),
                                )
                                .clickable { selectedChannelId = channel.id }
                                .padding(vertical = 10.dp, horizontal = 2.dp)
                                .testTag("withdraw_channel_${channel.id}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box {
                                    Icon(
                                        imageVector = channel.icon,
                                        contentDescription = channel.name,
                                        tint = if (active) GoldBright else AzureBright,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = channel.name,
                                    color = if (active) Color.White else TextSecondary,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (active) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Aktif",
                                    tint = EmeraldBright,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(2.dp)
                                        .size(14.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Amount Input
            item {
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it.filter { c -> c.isDigit() }.take(10) },
                    label = { Text("Masukkan nominal penarikan simulasi", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Default.Payments, contentDescription = null, tint = GoldPrimary) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = NavyStroke,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = Color(0xFF06132E),
                        unfocusedContainerColor = Color(0xFF06132E),
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("withdraw_amount_input"),
                )
            }

            // 6 Quick Amount Buttons
            item {
                val rows = quickWithdrawAmounts.chunked(3)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { rowItems ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowItems.forEach { (value, label) ->
                                val targetVal = if (value == -1L) state.withdrawableBalance else value
                                val isSel = parsedAmount == targetVal && targetVal > 0L
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSel) AzurePrimary else NavyCardElevated)
                                        .border(1.dp, if (isSel) GoldBright else NavyStroke, RoundedCornerShape(10.dp))
                                        .clickable {
                                            amountInput = targetVal.toString()
                                        }
                                        .testTag("withdraw_quick_${label.lowercase()}"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = label,
                                        color = if (isSel) Color.White else GoldBright,
                                        fontFamily = BarlowCondensedFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Active Account Card + Fee 0 Summary
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(NavyCard)
                        .border(1.2.dp, GoldPrimary.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0x2833E289)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(selectedChannel.icon, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Akun Aktif (${selectedChannel.name})",
                                color = TextSecondary,
                                fontSize = 10.5.sp,
                            )
                            Text(
                                text = activeAccount?.let { "${it.bankName} • ${it.accountNumber}" } ?: "Akun Simulasi Lokal",
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                            )
                        }
                    }
                    HorizontalDivider(color = NavyStroke)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Nominal Penarikan", color = TextSecondary, fontSize = 12.sp)
                        Text(formatCoins(parsedAmount), color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Biaya Admin", color = TextSecondary, fontSize = 12.sp)
                        Text("0", color = EmeraldBright, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Estimasi Diterima (Virtual)", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(
                            text = "${formatCoins(parsedAmount)} Koin",
                            color = GoldBright,
                            fontFamily = BarlowCondensedFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                        )
                    }
                }
            }

            // "Lanjutkan" CTA Button
            item {
                Button(
                    onClick = {
                        if (onConfirmWithdraw(parsedAmount, selectedChannel.name)) {
                            successAmount = parsedAmount
                            amountInput = ""
                        }
                    },
                    enabled = parsedAmount > 0L,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, disabledContainerColor = Color(0xFF1E293B)),
                    contentPadding = PaddingValues(0.dp),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("withdraw_continue_btn"),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                if (parsedAmount > 0L) Brush.horizontalGradient(listOf(EmeraldDeep, EmeraldPrimary, EmeraldBright))
                                else Brush.horizontalGradient(listOf(Color(0xFF334155), Color(0xFF475569)))
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Lanjutkan",
                            color = if (parsedAmount > 0L) Color(0xFF042213) else Color(0xFF94A3B8),
                            fontFamily = FredokaFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                        )
                    }
                }
            }
        }
    }

    if (showHistory) {
        TransactionHistoryDialog(
            transactions = state.transactions,
            onDismiss = { showHistory = false },
        )
    }

    if (showInfo) {
        AlertDialog(
            onDismissRequest = { showInfo = false },
            title = { Text("Info Penarikan Simulasi", fontFamily = FredokaFamily) },
            text = { Text("Seluruh proses penarikan memotong saldo koin virtual lokal di perangkat Anda dan dicatat ke Riwayat Transaksi. Tidak melibatkan uang asli atau bank nyata.") },
            confirmButton = {
                TextButton(onClick = { showInfo = false }) { Text("Mengerti") }
            },
        )
    }

    successAmount?.let { amt ->
        AlertDialog(
            onDismissRequest = { successAmount = null },
            title = { Text("Penarikan Simulasi Tercatat!", fontFamily = FredokaFamily, color = EmeraldBright) },
            text = {
                Text("Nominal ${formatCoins(amt)} koin virtual telah dipotong dari saldo lokal melalui kanal ${selectedChannel.name} (Biaya: 0).")
            },
            confirmButton = {
                TextButton(onClick = { successAmount = null }) {
                    Text("Selesai", color = EmeraldBright, fontWeight = FontWeight.Bold)
                }
            },
        )
    }
}

@Composable
private fun MiniBalanceCard(label: String, amount: Long, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(NavyCard)
            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label, color = TextSecondary, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        Spacer(Modifier.height(3.dp))
        Text(
            text = formatCoins(amount),
            color = accent,
            fontFamily = BarlowCondensedFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp,
            maxLines = 1,
        )
    }
}
