package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppUiState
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
import com.example.ui.theme.NavyStroke
import com.example.ui.theme.NavyVault
import com.example.ui.theme.RubyHot
import com.example.ui.theme.TextDarkOnGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun PromoScreen(
    state: AppUiState,
    onClaimMission: (String) -> Unit,
    onGoDeposit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0A1D44), NavyAbyss))),
    ) {
        TabSimpleHeader(title = "PROMO & BONUS", subtitle = "Klaim bonus koin virtual simulasi lokal")
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF1E3A8A), Color(0xFF0F766E))))
                        .border(1.5.dp, GoldPrimary, RoundedCornerShape(18.dp))
                        .padding(16.dp),
                ) {
                    Text("EVENT UTAMA SIMULASI", color = GoldBright, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.promo_banner_title),
                        color = Color.White,
                        fontFamily = FredokaFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.promo_banner_desc),
                        color = Color(0xFFDCEBFF),
                        fontSize = 12.sp,
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onGoDeposit,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                        modifier = Modifier.testTag("promo_go_deposit_btn"),
                    ) {
                        Text("Lihat Bonus Top-Up", color = TextDarkOnGold, fontWeight = FontWeight.Bold)
                    }
                }
            }

            items(state.promoMissions.size) { idx ->
                val mission = state.promoMissions[idx]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(NavyCard)
                        .border(1.dp, if (mission.claimed) NavyStroke else GoldPrimary.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (mission.claimed) Color(0xFF1E293B) else Color(0x33FFD447)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.CardGiftcard,
                            contentDescription = null,
                            tint = if (mission.claimed) TextSecondary else GoldBright,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(mission.title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                        Text(mission.description, color = TextSecondary, fontSize = 11.sp)
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "+${formatCoins(mission.reward)} Koin Virtual",
                            color = EmeraldBright,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onClaimMission(mission.id) },
                        enabled = !mission.claimed,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            disabledContainerColor = Color(0xFF334155),
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("claim_mission_${mission.id}"),
                    ) {
                        Text(
                            text = if (mission.claimed) "Diklaim" else "Klaim",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EarnReferralScreen(
    state: AppUiState,
    onClaimReferral: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val availableClaims = (state.invitedFriendsCount - state.referralClaimedCount).coerceAtLeast(0)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0A1D44), NavyAbyss))),
    ) {
        TabSimpleHeader(title = "DAPATKAN (REFERRAL)", subtitle = "Program ajak teman simulasi koin virtual")
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFF15367A), NavyCard)))
                        .border(1.5.dp, GoldPrimary, RoundedCornerShape(18.dp))
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(Color(0x33FFD447)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.GroupAdd, contentDescription = null, tint = GoldBright, modifier = Modifier.size(32.dp))
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Ajak Teman, Bonus 20%", color = GoldBright, fontFamily = FredokaFamily, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Bagikan kode undangan simulasi di bawah untuk mencoba klaim komisi koin virtual.",
                        color = TextSecondary,
                        fontSize = 12.sp,
                    )
                    Spacer(Modifier.height(14.dp))

                    // Copyable code box
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF06132E))
                            .border(1.2.dp, AzureBright, RoundedCornerShape(12.dp))
                            .clickable {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("Referral", state.referralCode))
                                onShowMessage("Kode ${state.referralCode} disalin!")
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("referral_copy_code_btn"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = state.referralCode,
                            color = GoldBright,
                            fontFamily = BarlowCondensedFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp,
                            letterSpacing = 1.5.sp,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Salin", tint = AzureBright, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Salin", color = AzureBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ReferralStatCard("Teman Bergabung", "${state.invitedFriendsCount}", AzureBright, Modifier.weight(1f))
                    ReferralStatCard("Siap Diklaim", "${availableClaims * 15_000L}", GoldBright, Modifier.weight(1f))
                }
            }

            item {
                Button(
                    onClick = onClaimReferral,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(0.dp),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("referral_claim_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.horizontalGradient(listOf(EmeraldDeep, EmeraldPrimary, EmeraldBright))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (availableClaims > 0) "Klaim Bonus +${formatCoins(availableClaims * 15_000L)}" else "Simulasikan Teman Baru (+1)",
                            color = Color(0xFF042213),
                            fontFamily = FredokaFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReferralStatCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(NavyCard)
            .border(1.dp, NavyStroke, RoundedCornerShape(14.dp))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label, color = TextSecondary, fontSize = 11.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, color = color, fontFamily = BarlowCondensedFamily, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun MenuScreen(
    state: AppUiState,
    onOpenWallet: () -> Unit,
    onOpenSupport: () -> Unit,
    onClaimDailyCheckIn: () -> Unit,
    onToggleSound: () -> Unit,
    onResetSimulation: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showResetConfirm by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0A1D44), NavyAbyss))),
    ) {
        TabSimpleHeader(title = "MENU & PROFIL", subtitle = "Pengaturan simulasi lokal KoinNusantara")
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Player Profile Card
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF10306B), NavyCard)))
                        .border(1.5.dp, GoldPrimary.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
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
                            .size(56.dp)
                            .clip(CircleShape)
                            .border(2.dp, GoldPrimary, CircleShape),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(state.playerName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Brush.horizontalGradient(listOf(GoldDeep, GoldBright)))
                                    .padding(horizontal = 6.dp, vertical = 1.dp),
                            ) {
                                Text("VIP ${state.vipLevel}", color = TextDarkOnGold, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Spacer(Modifier.width(8.dp))
                            VirtualCoinIcon(size = 14.dp)
                            Spacer(Modifier.width(4.dp))
                            Text(formatCoins(state.cashBalance), color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Daily Check-in Card
            item {
                MenuActionRow(
                    icon = Icons.Default.CalendarMonth,
                    iconTint = GoldBright,
                    title = "Check-In Harian (Hari ke-${state.dailyCheckInDay})",
                    subtitle = if (state.dailyCheckInClaimedToday) "Sudah diklaim hari ini" else "Klaim +${formatCoins(state.dailyCheckInDay * 5_000L + 10_000L)} koin virtual",
                    trailing = {
                        Button(
                            onClick = onClaimDailyCheckIn,
                            enabled = !state.dailyCheckInClaimedToday,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("menu_checkin_button"),
                        ) {
                            Text(if (state.dailyCheckInClaimedToday) "Selesai" else "Klaim", fontSize = 11.sp)
                        }
                    },
                    onClick = onClaimDailyCheckIn,
                )
            }

            // Sound Toggle (Synthesized Web Audio equivalent)
            item {
                MenuActionRow(
                    icon = if (state.soundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                    iconTint = AzureBright,
                    title = "Efek Suara Sintesis",
                    subtitle = "Klik tombol, putaran ubin Mahjong & bunyi menang",
                    trailing = {
                        Switch(
                            checked = state.soundEnabled,
                            onCheckedChange = { onToggleSound() },
                            colors = SwitchDefaults.colors(checkedTrackColor = EmeraldPrimary),
                            modifier = Modifier.testTag("menu_sound_switch"),
                        )
                    },
                    onClick = onToggleSound,
                )
            }

            item {
                MenuActionRow(
                    icon = Icons.Default.AccountBalanceWallet,
                    iconTint = GoldPrimary,
                    title = "Dompet Virtual",
                    subtitle = "Kelola saldo, brankas, dan akun penarikan simulasi",
                    onClick = onOpenWallet,
                )
            }

            item {
                MenuActionRow(
                    icon = Icons.Default.History,
                    iconTint = EmeraldBright,
                    title = "Riwayat Transaksi Lengkap",
                    subtitle = "${state.transactions.size} catatan deposit, penarikan & menang game",
                    onClick = { showHistoryDialog = true },
                )
            }

            item {
                MenuActionRow(
                    icon = Icons.Default.SupportAgent,
                    iconTint = AzureBright,
                    title = "Live Chat / CS Simulasi",
                    subtitle = "Tanya jawab seputar fitur prototipe",
                    onClick = onOpenSupport,
                )
            }

            item {
                MenuActionRow(
                    icon = Icons.Default.RestartAlt,
                    iconTint = RubyHot,
                    title = "Reset Data Simulasi Lokal",
                    subtitle = "Kembalikan saldo & riwayat ke kondisi awal",
                    onClick = { showResetConfirm = true },
                )
            }

            // Disclaimer Card
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x1AFFC928))
                        .border(1.dp, Color(0x44FFC928), RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Default.Shield, contentDescription = null, tint = GoldBright, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.sim_disclaimer),
                        color = Color(0xFFFFF3C4),
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                    )
                }
            }
        }
    }

    if (showHistoryDialog) {
        TransactionHistoryDialog(
            transactions = state.transactions,
            onDismiss = { showHistoryDialog = false },
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Simulasi Lokal?", fontFamily = FredokaFamily) },
            text = { Text("Seluruh saldo virtual, brankas, dan riwayat transaksi lokal akan dikembalikan ke nilai awal.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        onResetSimulation()
                    },
                ) {
                    Text("Reset", color = RubyHot, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Batal") }
            },
        )
    }
}

@Composable
private fun TabSimpleHeader(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(NavyVault)
            .border(0.5.dp, Color(0x33284D94))
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(title, color = GoldBright, fontFamily = BarlowCondensedFamily, fontWeight = FontWeight.ExtraBold, fontSize = 23.sp)
        Text(subtitle, color = TextSecondary, fontSize = 10.5.sp)
    }
}

@Composable
private fun MenuActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    trailing: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(NavyCard)
            .border(1.dp, NavyStroke, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
            Text(subtitle, color = TextSecondary, fontSize = 11.sp)
        }
        trailing?.invoke()
    }
}
