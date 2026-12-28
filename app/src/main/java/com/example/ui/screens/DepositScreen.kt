package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.SupportAgent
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppUiState
import com.example.data.GameCatalog
import com.example.data.TransactionRecord
import com.example.data.formatCoins
import com.example.ui.components.TransactionHistoryDialog
import com.example.ui.components.VirtualCoinIcon
import com.example.ui.theme.AzureBright
import com.example.ui.theme.AzurePrimary
import com.example.ui.theme.BarlowCondensedFamily
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FredokaFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyCardElevated
import com.example.ui.theme.NavyStroke
import com.example.ui.theme.NavyVault
import com.example.ui.theme.TextDarkOnGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun DepositScreen(
    state: AppUiState,
    computeBonus: (Long?, String) -> Long,
    onSelectPreset: (Long) -> Unit,
    onCustomInputChange: (String) -> Unit,
    onSelectPromo: (String) -> Unit,
    onSelectPaymentMethod: (String) -> Unit,
    onConfirmDeposit: () -> TransactionRecord?,
    onOpenSupport: () -> Unit,
    onSwitchToWithdraw: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showHistoryDialog by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var showPromoPicker by remember { mutableStateOf(false) }
    var lastSuccessTx by remember { mutableStateOf<TransactionRecord?>(null) }

    val selectedPromo = remember(state.selectedPromoId) {
        GameCatalog.promoOptions.firstOrNull { it.id == state.selectedPromoId } ?: GameCatalog.promoOptions.first()
    }
    val calculatedBonus = remember(state.selectedDepositAmount, state.selectedPromoId) {
        computeBonus(state.selectedDepositAmount, state.selectedPromoId)
    }
    val presetRows = remember { GameCatalog.depositPresets.chunked(3) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0A1D44), NavyAbyss))),
    ) {
        // Header: DEPOSIT | CS | History | Info !
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyVault)
                .border(0.5.dp, Color(0x33284D94))
                .padding(start = 16.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.deposit_title),
                    color = GoldBright,
                    fontFamily = BarlowCondensedFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                )
                Text(
                    text = "Simulasi Top-Up Koin Lokal • Tanpa Uang Asli",
                    color = TextSecondary,
                    fontSize = 10.sp,
                )
            }
            IconButton(
                onClick = onOpenSupport,
                modifier = Modifier.testTag("deposit_cs_button"),
            ) {
                Icon(Icons.Default.SupportAgent, contentDescription = stringResource(R.string.cd_live_chat), tint = EmeraldBright)
            }
            IconButton(
                onClick = { showHistoryDialog = true },
                modifier = Modifier.testTag("deposit_history_button"),
            ) {
                Icon(Icons.Default.History, contentDescription = stringResource(R.string.cd_history), tint = AzureBright)
            }
            IconButton(
                onClick = { showInfoDialog = true },
                modifier = Modifier.testTag("deposit_info_button"),
            ) {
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
                    .background(Brush.horizontalGradient(listOf(AzurePrimary, AzureBright)))
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text("Deposit", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(NavyCard)
                    .clickable(onClick = onSwitchToWithdraw)
                    .padding(vertical = 8.dp)
                    .testTag("deposit_to_withdraw_tab"),
                contentAlignment = Alignment.Center,
            ) {
                Text("Penarikan", color = TextSecondary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Current Balance Card
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF10306B), Color(0xFF1B4BA3))))
                        .border(1.5.dp, GoldPrimary.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.deposit_current_balance),
                            color = Color(0xFFD2E2FF),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        Spacer(Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            VirtualCoinIcon(size = 24.dp)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = formatCoins(state.cashBalance),
                                color = GoldBright,
                                fontFamily = BarlowCondensedFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 28.sp,
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x33FFC928))
                            .border(1.dp, GoldBright, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Text("VIRTUAL", color = GoldBright, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }

            // 12-Button Preset Grid with Yellow Bonus Badges
            item {
                Text(
                    text = "Pilih Nominal Isi Ulang (Simulasi)",
                    color = TextPrimary,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            items(presetRows.size) { rowIdx ->
                val rowPresets = presetRows[rowIdx]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowPresets.forEach { preset ->
                        val isSelected = state.selectedDepositAmount == preset.amount
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(top = 6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected) {
                                            Brush.verticalGradient(listOf(AzureBright, AzurePrimary))
                                        } else {
                                            Brush.verticalGradient(listOf(NavyCardElevated, NavyCard))
                                        }
                                    )
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) GoldBright else NavyStroke,
                                        shape = RoundedCornerShape(12.dp),
                                    )
                                    .clickable { onSelectPreset(preset.amount) }
                                    .testTag("deposit_preset_${preset.amount}"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = formatCoins(preset.amount),
                                    color = if (isSelected) Color.White else TextPrimary,
                                    fontFamily = BarlowCondensedFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    maxLines = 1,
                                )
                            }
                            // Yellow Bonus Badge above tile
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .offset(y = (-8).dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Brush.horizontalGradient(listOf(GoldPrimary, GoldDeep)))
                                    .border(0.8.dp, Color(0xFFFFF5BF), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 6.dp, vertical = 1.dp),
                            ) {
                                Text(
                                    text = preset.badgeText,
                                    color = TextDarkOnGold,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            // Custom Amount Input
            item {
                OutlinedTextField(
                    value = state.customDepositInput,
                    onValueChange = onCustomInputChange,
                    label = { Text(stringResource(R.string.deposit_custom_hint), fontSize = 12.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    leadingIcon = { VirtualCoinIcon(size = 20.dp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = NavyStroke,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = Color(0xFF06132E),
                        unfocusedContainerColor = Color(0xFF06132E),
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("deposit_custom_input"),
                )
            }

            // Promo Card: Ganti Promo
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF3B1D7A), Color(0xFF1D4ED8))))
                        .border(1.2.dp, GoldPrimary.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                        .clickable { showPromoPicker = true }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("deposit_promo_card"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0x33FFD447)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalOffer,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.deposit_promo_title),
                            color = GoldBright,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = selectedPromo.description,
                            color = Color.White,
                            fontSize = 11.5.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = GoldBright,
                    )
                }
            }

            // Payment Method Section (Activated when amount is selected)
            item {
                AnimatedVisibility(visible = state.selectedDepositAmount != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.deposit_payment_method),
                            color = TextPrimary,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                        )

                        GameCatalog.paymentMethods.forEach { method ->
                            val selected = method.id == state.selectedPaymentMethodId
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) Color(0xFF1A3A78) else NavyCard)
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) GoldBright else NavyStroke,
                                        shape = RoundedCornerShape(12.dp),
                                    )
                                    .clickable { onSelectPaymentMethod(method.id) }
                                    .padding(horizontal = 12.dp, vertical = 11.dp)
                                    .testTag("payment_method_${method.id}"),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = paymentIcon(method.id),
                                    contentDescription = null,
                                    tint = if (selected) GoldBright else AzureBright,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(method.name, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text("${method.type} • Biaya: ${method.feeLabel}", color = TextSecondary, fontSize = 10.5.sp)
                                }
                                if (selected) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Dipilih", tint = EmeraldBright)
                                }
                            }
                        }

                        // Summary Card: Uang Tunai, Bonus Extra, Total
                        val amount = state.selectedDepositAmount ?: 0L
                        val total = amount + calculatedBonus
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF06132E))
                                .border(1.2.dp, GoldPrimary.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            SummaryLine(stringResource(R.string.deposit_summary_cash), formatCoins(amount), TextPrimary)
                            SummaryLine(stringResource(R.string.deposit_summary_bonus), "+${formatCoins(calculatedBonus)}", GoldBright)
                            HorizontalDivider(color = NavyStroke)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = stringResource(R.string.deposit_summary_total),
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                )
                                Text(
                                    text = "${formatCoins(total)} Koin",
                                    color = EmeraldBright,
                                    fontFamily = BarlowCondensedFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 22.sp,
                                )
                            }
                        }

                        // Confirm Button
                        Button(
                            onClick = {
                                val tx = onConfirmDeposit()
                                if (tx != null) lastSuccessTx = tx
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(0.dp),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("deposit_confirm_button"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.horizontalGradient(listOf(EmeraldDeep, EmeraldPrimary, EmeraldBright))),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = stringResource(R.string.deposit_confirm_btn),
                                    color = Color(0xFF042213),
                                    fontFamily = FredokaFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                )
                            }
                        }
                    }
                }

                if (state.selectedDepositAmount == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x1A47B5FF))
                            .border(1.dp, Color(0x3347B5FF), RoundedCornerShape(12.dp))
                            .padding(14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Pilih salah satu nominal di atas untuk mengaktifkan Metode Pembayaran & Ringkasan Uang Tunai.",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(10.dp)) }
        }
    }

    if (showPromoPicker) {
        AlertDialog(
            onDismissRequest = { showPromoPicker = false },
            title = { Text("Pilih Promo Simulasi", fontFamily = FredokaFamily) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    GameCatalog.promoOptions.forEach { promo ->
                        val active = promo.id == state.selectedPromoId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) Color(0xFF1A3A78) else Color(0xFF0F1E3B))
                                .border(1.dp, if (active) GoldBright else NavyStroke, RoundedCornerShape(12.dp))
                                .clickable {
                                    onSelectPromo(promo.id)
                                    showPromoPicker = false
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(promo.title, color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(promo.description, color = TextSecondary, fontSize = 11.sp)
                            }
                            if (active) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldBright)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPromoPicker = false }) { Text("Tutup") }
            },
        )
    }

    if (showHistoryDialog) {
        TransactionHistoryDialog(
            transactions = state.transactions,
            onDismiss = { showHistoryDialog = false },
        )
    }

    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = { Text("Informasi Deposit Simulasi", fontFamily = FredokaFamily) },
            text = {
                Text(stringResource(R.string.sim_disclaimer) + "\n\nSemua koin dan bonus disimpan secara lokal di perangkat Anda dan dapat direset kapan saja melalui tab Menu.")
            },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) { Text("Mengerti") }
            },
        )
    }

    lastSuccessTx?.let { tx ->
        AlertDialog(
            onDismissRequest = { lastSuccessTx = null },
            title = { Text("Top-Up Simulasi Berhasil!", fontFamily = FredokaFamily, color = EmeraldBright) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Nominal: ${formatCoins(tx.amount)} koin virtual")
                    Text("Bonus Extra: +${formatCoins(tx.bonus)} koin virtual", color = GoldBright, fontWeight = FontWeight.Bold)
                    Text("Metode: ${tx.method}")
                    Text("Saldo koin lokal Anda telah diperbarui otomatis!", fontSize = 12.sp, color = TextSecondary)
                }
            },
            confirmButton = {
                TextButton(onClick = { lastSuccessTx = null }) {
                    Text("Mantap!", color = EmeraldBright, fontWeight = FontWeight.Bold)
                }
            },
        )
    }
}

@Composable
private fun SummaryLine(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, color = TextSecondary, fontSize = 12.5.sp)
        Text(value, color = valueColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

private fun paymentIcon(id: String): ImageVector = when (id) {
    "ewallet_sim" -> Icons.Default.AccountBalanceWallet
    "bank_sim" -> Icons.Default.AccountBalance
    "qris_sim" -> Icons.Default.QrCode2
    else -> Icons.Default.PhoneAndroid
}
