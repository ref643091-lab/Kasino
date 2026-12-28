package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.AppUiState
import com.example.data.LinkedAccount
import com.example.data.formatCoins
import com.example.ui.components.TransactionHistoryDialog
import com.example.ui.theme.AzurePrimary
import com.example.ui.theme.BarlowCondensedFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FredokaFamily
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.RubyHot
import com.example.ui.theme.TextDarkOnGold
import com.example.ui.theme.WalletCardWhite
import com.example.ui.theme.WalletHeaderBlue
import com.example.ui.theme.WalletSurfaceLight
import com.example.ui.theme.WalletTipText
import com.example.ui.theme.WalletTipYellow

private enum class WalletSubDialog {
    NONE, PHONE, WITHDRAW, BONUS_DETAIL, VAULT, POT_DETAIL, MANAGE_ACCOUNTS, HISTORY
}

@Composable
fun WalletModal(
    state: AppUiState,
    onDismiss: () -> Unit,
    onNavigateToDeposit: () -> Unit,
    onNavigateToWithdraw: () -> Unit,
    onBindPhone: (String) -> Unit,
    onVaultDeposit: (Long) -> Unit,
    onVaultWithdraw: (Long) -> Unit,
    onSimulateWithdraw: (Long) -> Unit,
    onClaimBonus: () -> Unit,
    onClaimPot: () -> Unit,
    onSaveAccount: (LinkedAccount) -> Unit,
    onDeleteAccount: (String) -> Unit,
) {
    var subDialog by remember { mutableStateOf(WalletSubDialog.NONE) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(WalletSurfaceLight)
                .border(2.dp, Color(0xFF93C5FD), RoundedCornerShape(22.dp)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
                // Blue Header "Dompet" + Close X
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF0D47A1), WalletHeaderBlue, Color(0xFF1E88E5))
                            )
                        )
                        .padding(start = 18.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountBalanceWallet,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.wallet_title),
                            color = Color.White,
                            fontFamily = FredokaFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                        )
                        Text(
                            text = "Simulasi Dompet Virtual Lokal",
                            color = Color(0xFFDCEBFF),
                            fontSize = 10.sp,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("wallet_close_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = Color.White,
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Phone Tips Banner (Clickable)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (state.boundPhone.isEmpty()) WalletTipYellow else Color(0xFFDCFCE7))
                            .border(
                                1.dp,
                                if (state.boundPhone.isEmpty()) Color(0xFFF59E0B) else Color(0xFF22C55E),
                                RoundedCornerShape(12.dp),
                            )
                            .clickable { subDialog = WalletSubDialog.PHONE }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("wallet_phone_tip_banner"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (state.boundPhone.isEmpty()) Icons.Default.TipsAndUpdates else Icons.Default.PhoneAndroid,
                            contentDescription = null,
                            tint = if (state.boundPhone.isEmpty()) WalletTipText else Color(0xFF15803D),
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (state.boundPhone.isEmpty()) {
                                stringResource(R.string.wallet_phone_tip)
                            } else {
                                "Nomor ponsel simulasi terikat: ${state.boundPhone}"
                            },
                            color = if (state.boundPhone.isEmpty()) WalletTipText else Color(0xFF14532D),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 15.sp,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = if (state.boundPhone.isEmpty()) WalletTipText else Color(0xFF15803D),
                            modifier = Modifier.size(18.dp),
                        )
                    }

                    // 5 Balance Rows
                    WalletBalanceRow(
                        icon = Icons.Default.AccountBalanceWallet,
                        iconTint = Color(0xFFD97706),
                        title = stringResource(R.string.wallet_cash),
                        amount = state.cashBalance,
                        actionLabel = stringResource(R.string.wallet_btn_deposit),
                        actionColors = listOf(Color(0xFFFFD54F), GoldDeep),
                        actionTextColor = TextDarkOnGold,
                        onAction = {
                            onDismiss()
                            onNavigateToDeposit()
                        },
                        tag = "wallet_row_deposit_btn",
                    )

                    WalletBalanceRow(
                        icon = Icons.Default.AccountBalance,
                        iconTint = AzurePrimary,
                        title = stringResource(R.string.wallet_withdrawable),
                        amount = state.withdrawableBalance,
                        actionLabel = stringResource(R.string.wallet_btn_withdraw),
                        actionColors = listOf(Color(0xFF42A5F5), AzurePrimary),
                        actionTextColor = Color.White,
                        onAction = {
                            onDismiss()
                            onNavigateToWithdraw()
                        },
                        tag = "wallet_row_withdraw_btn",
                    )

                    WalletBalanceRow(
                        icon = Icons.Default.CardGiftcard,
                        iconTint = Color(0xFFE11D48),
                        title = stringResource(R.string.wallet_bonus),
                        amount = state.bonusBalance,
                        actionLabel = stringResource(R.string.wallet_btn_detail),
                        actionColors = listOf(Color(0xFFE2E8F0), Color(0xFFCBD5E1)),
                        actionTextColor = Color(0xFF1E293B),
                        onAction = { subDialog = WalletSubDialog.BONUS_DETAIL },
                        tag = "wallet_row_bonus_btn",
                    )

                    WalletBalanceRow(
                        icon = Icons.Default.Lock,
                        iconTint = Color(0xFF0F766E),
                        title = stringResource(R.string.wallet_vault),
                        amount = state.vaultBalance,
                        actionLabel = stringResource(R.string.wallet_btn_detail),
                        actionColors = listOf(Color(0xFFE2E8F0), Color(0xFFCBD5E1)),
                        actionTextColor = Color(0xFF1E293B),
                        onAction = { subDialog = WalletSubDialog.VAULT },
                        tag = "wallet_row_vault_btn",
                    )

                    WalletBalanceRow(
                        icon = Icons.Default.Savings,
                        iconTint = Color(0xFF7C3AED),
                        title = stringResource(R.string.wallet_pot),
                        amount = state.potBalance,
                        actionLabel = stringResource(R.string.wallet_btn_detail),
                        actionColors = listOf(Color(0xFFE2E8F0), Color(0xFFCBD5E1)),
                        actionTextColor = Color(0xFF1E293B),
                        onAction = { subDialog = WalletSubDialog.POT_DETAIL },
                        tag = "wallet_row_pot_btn",
                    )

                    Spacer(Modifier.height(2.dp))

                    // Payment Section Header
                    Text(
                        text = "Pembayaran",
                        color = Color(0xFF334155),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )

                    // Green Card "KELOLA PEMBAYARAN"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.horizontalGradient(listOf(EmeraldDeep, EmeraldPrimary)))
                            .clickable { subDialog = WalletSubDialog.MANAGE_ACCOUNTS }
                            .padding(horizontal = 14.dp, vertical = 14.dp)
                            .testTag("wallet_manage_payment_card"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x33FFFFFF)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.CreditCard,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.wallet_payment_title),
                                color = Color.White,
                                fontFamily = BarlowCondensedFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                            )
                            Text(
                                text = "${stringResource(R.string.wallet_payment_desc)} (${state.linkedAccounts.size} akun)",
                                color = Color(0xFFD1FAE5),
                                fontSize = 11.sp,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp),
                        )
                    }

                    // Transaction History Card inside Wallet Modal
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF0F2C63), Color(0xFF1D4ED8))))
                            .clickable { subDialog = WalletSubDialog.HISTORY }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("wallet_history_card"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x33FFFFFF)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = GoldPrimary,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "RIWAYAT TRANSAKSI",
                                color = Color.White,
                                fontFamily = BarlowCondensedFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp,
                            )
                            Text(
                                text = "${state.transactions.size} catatan deposit, penarikan & menang game",
                                color = Color(0xFFDBEAFE),
                                fontSize = 10.5.sp,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp),
                        )
                    }

                    // Disclaimer
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = Color(0xFF64748B),
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "Seluruh saldo & penarikan bersifat 100% simulasi lokal.",
                            color = Color(0xFF64748B),
                            fontSize = 10.sp,
                        )
                    }
                }
            }
        }
    }

    // Sub-Dialogs
    when (subDialog) {
        WalletSubDialog.PHONE -> PhoneBindDialog(
            currentPhone = state.boundPhone,
            onDismiss = { subDialog = WalletSubDialog.NONE },
            onSave = {
                onBindPhone(it)
                subDialog = WalletSubDialog.NONE
            },
        )
        WalletSubDialog.VAULT -> VaultDialog(
            cashBalance = state.cashBalance,
            vaultBalance = state.vaultBalance,
            onDismiss = { subDialog = WalletSubDialog.NONE },
            onDeposit = onVaultDeposit,
            onWithdraw = onVaultWithdraw,
        )
        WalletSubDialog.WITHDRAW -> WithdrawDialog(
            withdrawableBalance = state.withdrawableBalance,
            accountName = state.linkedAccounts.firstOrNull()?.bankName ?: "Belum ada akun",
            onDismiss = { subDialog = WalletSubDialog.NONE },
            onConfirm = {
                onSimulateWithdraw(it)
                subDialog = WalletSubDialog.NONE
            },
        )
        WalletSubDialog.BONUS_DETAIL -> ClaimInfoDialog(
            title = "Detail Saldo Bonus",
            amount = state.bonusBalance,
            desc = "Pindahkan koin bonus simulasi langsung ke saldo utama agar dapat digunakan pada papan ubin Mahjong.",
            claimLabel = "Pindahkan ke Saldo Utama",
            onDismiss = { subDialog = WalletSubDialog.NONE },
            onClaim = {
                onClaimBonus()
                subDialog = WalletSubDialog.NONE
            },
        )
        WalletSubDialog.POT_DETAIL -> ClaimInfoDialog(
            title = "Detail Pot Uang Virtual",
            amount = state.potBalance,
            desc = "Setiap kali Anda memutar ubin Mahjong, sebagian kecil taruhan simulasi terkumpul di Pot Uang ini.",
            claimLabel = "Klaim Pot Uang",
            onDismiss = { subDialog = WalletSubDialog.NONE },
            onClaim = {
                onClaimPot()
                subDialog = WalletSubDialog.NONE
            },
        )
        WalletSubDialog.MANAGE_ACCOUNTS -> ManageAccountsDialog(
            accounts = state.linkedAccounts,
            onDismiss = { subDialog = WalletSubDialog.NONE },
            onSave = onSaveAccount,
            onDelete = onDeleteAccount,
        )
        WalletSubDialog.HISTORY -> TransactionHistoryDialog(
            transactions = state.transactions,
            onDismiss = { subDialog = WalletSubDialog.NONE },
        )
        WalletSubDialog.NONE -> {}
    }
}

@Composable
private fun WalletBalanceRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    amount: Long,
    actionLabel: String,
    actionColors: List<Color>,
    actionTextColor: Color,
    onAction: () -> Unit,
    tag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(WalletCardWhite)
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(21.dp),
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color(0xFF475569),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = formatCoins(amount),
                color = Color(0xFF0F172A),
                fontFamily = BarlowCondensedFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 19.sp,
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(Brush.verticalGradient(actionColors))
                .clickable(onClick = onAction)
                .padding(horizontal = 12.dp, vertical = 9.dp)
                .testTag(tag),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = actionLabel,
                color = actionTextColor,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun PhoneBindDialog(
    currentPhone: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var phone by remember { mutableStateOf(currentPhone.ifEmpty { "0812" }) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ikat Nomor Ponsel (Simulasi)", fontFamily = FredokaFamily) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Masukkan nomor ponsel contoh untuk melengkapi profil dompet simulasi lokal (tidak dikirim ke server mana pun).")
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { ch -> ch.isDigit() || ch == '-' || ch == '+' }.take(15) },
                    label = { Text("Nomor Ponsel Simulasi") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(phone) }) {
                Text("Simpan", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
    )
}

@Composable
private fun VaultDialog(
    cashBalance: Long,
    vaultBalance: Long,
    onDismiss: () -> Unit,
    onDeposit: (Long) -> Unit,
    onWithdraw: (Long) -> Unit,
) {
    var input by remember { mutableStateOf("50000") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Brankas Koin Virtual", fontFamily = FredokaFamily) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Saldo Utama: ${formatCoins(cashBalance)} koin")
                Text("Saldo Brankas: ${formatCoins(vaultBalance)} koin", fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it.filter { c -> c.isDigit() }.take(9) },
                    label = { Text("Jumlah Koin") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = { input.toLongOrNull()?.let(onDeposit) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Simpan", fontSize = 12.sp)
                    }
                    Button(
                        onClick = { input.toLongOrNull()?.let(onWithdraw) },
                        colors = ButtonDefaults.buttonColors(containerColor = AzurePrimary),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Ambil", fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Selesai") }
        },
    )
}

@Composable
private fun WithdrawDialog(
    withdrawableBalance: Long,
    accountName: String,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit,
) {
    var input by remember { mutableStateOf("25000") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Penarikan Simulasi", fontFamily = FredokaFamily) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Dapat ditarik (virtual): ${formatCoins(withdrawableBalance)} koin")
                Text("Tujuan simulasi: $accountName", fontSize = 12.sp, color = Color(0xFF94A3B8))
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it.filter { c -> c.isDigit() }.take(9) },
                    label = { Text("Nominal Penarikan") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { input.toLongOrNull()?.let(onConfirm) }) {
                Text("Konfirmasi", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
    )
}

@Composable
private fun ClaimInfoDialog(
    title: String,
    amount: Long,
    desc: String,
    claimLabel: String,
    onDismiss: () -> Unit,
    onClaim: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontFamily = FredokaFamily) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${formatCoins(amount)} koin virtual", fontFamily = BarlowCondensedFamily, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = GoldPrimary)
                Text(desc)
            }
        },
        confirmButton = {
            TextButton(onClick = onClaim, enabled = amount > 0L) {
                Text(claimLabel, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Tutup") }
        },
    )
}

@Composable
private fun ManageAccountsDialog(
    accounts: List<LinkedAccount>,
    onDismiss: () -> Unit,
    onSave: (LinkedAccount) -> Unit,
    onDelete: (String) -> Unit,
) {
    var editingId by remember { mutableStateOf<String?>(null) }
    var bankName by remember { mutableStateOf("") }
    var holder by remember { mutableStateOf("Raka Nusantara") }
    var number by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("E-Wallet") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Kelola Akun Simulasi", fontFamily = FredokaFamily) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                accounts.forEach { acc ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF1E293B))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(acc.bankName, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                            Text("${acc.accountType} • ${acc.accountNumber}", fontSize = 10.sp, color = Color(0xFFCBD5E1))
                        }
                        IconButton(onClick = {
                            editingId = acc.id
                            bankName = acc.bankName
                            holder = acc.accountHolder
                            number = acc.accountNumber
                            type = acc.accountType
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = GoldPrimary, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { onDelete(acc.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = RubyHot, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))
                Text(if (editingId == null) "Tambah Akun Baru" else "Edit Akun", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                OutlinedTextField(
                    value = bankName,
                    onValueChange = { bankName = it },
                    label = { Text("Nama E-Wallet / Bank") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = number,
                    onValueChange = { number = it },
                    label = { Text("Nomor Rekening / Akun") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("E-Wallet", "Bank").forEach { opt ->
                        Button(
                            onClick = { type = opt },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (type == opt) EmeraldPrimary else Color(0xFF334155)
                            ),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(opt, fontSize = 11.sp)
                        }
                    }
                }
                Button(
                    onClick = {
                        if (bankName.isNotBlank() && number.isNotBlank()) {
                            onSave(
                                LinkedAccount(
                                    id = editingId ?: "acc_${System.currentTimeMillis()}",
                                    bankName = bankName.trim(),
                                    accountHolder = holder.ifBlank { "Raka Nusantara" },
                                    accountNumber = number.trim(),
                                    accountType = type,
                                )
                            )
                            editingId = null
                            bankName = ""
                            number = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (editingId == null) "Simpan Akun" else "Perbarui Akun")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Selesai") }
        },
    )
}
