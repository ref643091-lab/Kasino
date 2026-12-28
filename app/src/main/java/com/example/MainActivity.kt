package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppTab
import com.example.data.GameMode
import com.example.ui.components.InboxModal
import com.example.ui.components.SupportChatDialog
import com.example.ui.components.WinCelebrationOverlay
import com.example.ui.screens.BaccaratScreen
import com.example.ui.screens.CrashRocketScreen
import com.example.ui.screens.DepositScreen
import com.example.ui.screens.EarnReferralScreen
import com.example.ui.screens.GatesThunderScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.screens.MahjongGameScreen
import com.example.ui.screens.MenuScreen
import com.example.ui.screens.MinesScreen
import com.example.ui.screens.PromoScreen
import com.example.ui.screens.RouletteScreen
import com.example.ui.screens.Slot777Screen
import com.example.ui.screens.WalletModal
import com.example.ui.screens.WildBountyScreen
import com.example.ui.screens.WithdrawScreen
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.KoinNusantaraTheme
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyStroke
import com.example.ui.theme.NavyVault
import com.example.ui.theme.RubyHot
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KoinNusantaraTheme {
                KoinNusantaraApp()
            }
        }
    }
}

@Composable
fun KoinNusantaraApp(
    viewModel: AppViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.toastEvent.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyAbyss),
        contentAlignment = Alignment.TopCenter,
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp),
            containerColor = NavyAbyss,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = NavyCard,
                        contentColor = GoldBright,
                        shape = RoundedCornerShape(12.dp),
                    )
                }
            },
            bottomBar = {
                if (state.activeGame == null && !state.showWithdrawScreen) {
                    AppBottomNavBar(
                        currentTab = state.currentTab,
                        onSelectTab = viewModel::selectTab,
                    )
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                AnimatedContent(
                    targetState = Triple(state.activeGame != null, state.showWithdrawScreen, state.currentTab),
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "mainScreenSwitch",
                ) { (inGame, showWithdraw, tab) ->
                    if (inGame) {
                        when (state.activeGame?.gameMode) {
                            GameMode.WILD_BOUNTY -> WildBountyScreen(
                                state = state,
                                onClose = viewModel::closeGame,
                                onSpin = viewModel::spin,
                                onIncreaseBet = viewModel::increaseBet,
                                onDecreaseBet = viewModel::decreaseBet,
                                onToggleTurbo = viewModel::toggleTurbo,
                                onBuyFreeGame = viewModel::buyFreeGame,
                                onStartAutoSpin = viewModel::startAutoSpin,
                            )
                            GameMode.GATES_THUNDER -> GatesThunderScreen(
                                state = state,
                                onClose = viewModel::closeGame,
                                onTryDeductBet = viewModel::tryDeductBet,
                                onAwardWin = viewModel::awardGameWin,
                                onIncreaseBet = viewModel::increaseBet,
                                onDecreaseBet = viewModel::decreaseBet,
                            )
                            GameMode.CRASH_ROCKET -> CrashRocketScreen(
                                state = state,
                                onClose = viewModel::closeGame,
                                onTryDeductBet = viewModel::tryDeductBet,
                                onAwardWin = viewModel::awardGameWin,
                                onIncreaseBet = viewModel::increaseBet,
                                onDecreaseBet = viewModel::decreaseBet,
                            )
                            GameMode.ROULETTE -> RouletteScreen(
                                state = state,
                                onClose = viewModel::closeGame,
                                onTryDeductBet = viewModel::tryDeductBet,
                                onAwardWin = viewModel::awardGameWin,
                                onIncreaseBet = viewModel::increaseBet,
                                onDecreaseBet = viewModel::decreaseBet,
                            )
                            GameMode.CARD_TABLE -> BaccaratScreen(
                                state = state,
                                onClose = viewModel::closeGame,
                                onTryDeductBet = viewModel::tryDeductBet,
                                onAwardWin = viewModel::awardGameWin,
                                onIncreaseBet = viewModel::increaseBet,
                                onDecreaseBet = viewModel::decreaseBet,
                            )
                            GameMode.MINES -> MinesScreen(
                                state = state,
                                onClose = viewModel::closeGame,
                                onTryDeductBet = viewModel::tryDeductBet,
                                onAwardWin = viewModel::awardGameWin,
                                onIncreaseBet = viewModel::increaseBet,
                                onDecreaseBet = viewModel::decreaseBet,
                            )
                            GameMode.SLOT_777 -> Slot777Screen(
                                state = state,
                                onClose = viewModel::closeGame,
                                onTryDeductBet = viewModel::tryDeductBet,
                                onAwardWin = viewModel::awardGameWin,
                                onIncreaseBet = viewModel::increaseBet,
                                onDecreaseBet = viewModel::decreaseBet,
                            )
                            else -> MahjongGameScreen(
                                state = state,
                                onClose = viewModel::closeGame,
                                onSpin = viewModel::spin,
                                onIncreaseBet = viewModel::increaseBet,
                                onDecreaseBet = viewModel::decreaseBet,
                                onToggleTurbo = viewModel::toggleTurbo,
                                onBuyFreeGame = viewModel::buyFreeGame,
                                onStartAutoSpin = viewModel::startAutoSpin,
                            )
                        }
                    } else if (showWithdraw) {
                        WithdrawScreen(
                            state = state,
                            onBack = { viewModel.setWithdrawScreenVisible(false) },
                            onSwitchToDeposit = {
                                viewModel.setWithdrawScreenVisible(false)
                                viewModel.selectTab(AppTab.DEPOSIT)
                            },
                            onConfirmWithdraw = viewModel::simulateWithdrawWithChannel,
                        )
                    } else {
                        when (tab) {
                            AppTab.GAMES -> LobbyScreen(
                                state = state,
                                onOpenWallet = { viewModel.setWalletModalVisible(true) },
                                onOpenDeposit = { viewModel.selectTab(AppTab.DEPOSIT) },
                                onOpenInbox = { viewModel.setInboxModalVisible(true) },
                                onOpenSupport = { viewModel.setSupportSheetVisible(true) },
                                onOpenPromo = { viewModel.selectTab(AppTab.PROMO) },
                                onSelectCategory = viewModel::selectCategory,
                                onSearchChange = viewModel::updateSearchQuery,
                                onGameClick = viewModel::openGame,
                            )

                            AppTab.PROMO -> PromoScreen(
                                state = state,
                                onClaimMission = viewModel::claimPromoMission,
                                onGoDeposit = { viewModel.selectTab(AppTab.DEPOSIT) },
                            )

                            AppTab.DEPOSIT -> DepositScreen(
                                state = state,
                                computeBonus = viewModel::computeDepositBonus,
                                onSelectPreset = viewModel::selectDepositPreset,
                                onCustomInputChange = viewModel::updateCustomDepositInput,
                                onSelectPromo = viewModel::selectPromo,
                                onSelectPaymentMethod = viewModel::selectPaymentMethod,
                                onConfirmDeposit = viewModel::confirmDepositSimulation,
                                onOpenSupport = { viewModel.setSupportSheetVisible(true) },
                                onSwitchToWithdraw = { viewModel.setWithdrawScreenVisible(true) },
                            )

                            AppTab.EARN -> EarnReferralScreen(
                                state = state,
                                onClaimReferral = viewModel::claimReferralBonus,
                                onShowMessage = viewModel::showMessage,
                            )

                            AppTab.MENU -> MenuScreen(
                                state = state,
                                onOpenWallet = { viewModel.setWalletModalVisible(true) },
                                onOpenSupport = { viewModel.setSupportSheetVisible(true) },
                                onClaimDailyCheckIn = viewModel::claimDailyCheckIn,
                                onToggleSound = viewModel::toggleSound,
                                onResetSimulation = viewModel::resetSimulation,
                            )
                        }
                    }
                }
            }
        }
    }

    // Overlays
    if (state.showWalletModal) {
        WalletModal(
            state = state,
            onDismiss = { viewModel.setWalletModalVisible(false) },
            onNavigateToDeposit = { viewModel.selectTab(AppTab.DEPOSIT) },
            onNavigateToWithdraw = { viewModel.setWithdrawScreenVisible(true) },
            onBindPhone = viewModel::bindPhone,
            onVaultDeposit = viewModel::depositToVault,
            onVaultWithdraw = viewModel::withdrawFromVault,
            onSimulateWithdraw = viewModel::simulateWithdraw,
            onClaimBonus = viewModel::claimBonusBalance,
            onClaimPot = viewModel::claimPotBalance,
            onSaveAccount = viewModel::addOrUpdateAccount,
            onDeleteAccount = viewModel::deleteAccount,
        )
    }

    if (state.showInboxModal) {
        InboxModal(
            messages = state.inboxMessages,
            onMarkAllRead = viewModel::markAllInboxRead,
            onReadMessage = viewModel::markInboxMessageRead,
            onDismiss = { viewModel.setInboxModalVisible(false) },
        )
    }

    if (state.showSupportSheet) {
        SupportChatDialog(
            messages = state.chatMessages,
            onSend = viewModel::sendChatMessage,
            onDismiss = { viewModel.setSupportSheetVisible(false) },
        )
    }

    state.winCelebration?.let { win ->
        WinCelebrationOverlay(
            tier = win.tier,
            amount = win.amount,
            onDismiss = viewModel::dismissWinCelebration,
        )
    }
}

@Composable
private fun AppBottomNavBar(
    currentTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(listOf(NavyVault, Color(0xFF061229)))
            )
            .border(width = 0.8.dp, color = NavyStroke.copy(alpha = 0.7f))
            .navigationBarsPadding()
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppTab.entries.forEach { tab ->
            val selected = tab == currentTab
            val icon = tabIcon(tab)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (selected) Color(0x28FFC928) else Color.Transparent
                    )
                    .clickable { onSelectTab(tab) }
                    .testTag("bottom_nav_${tab.name.lowercase()}"),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.label,
                            tint = if (selected) GoldBright else TextSecondary,
                            modifier = Modifier.size(22.dp),
                        )
                        if (tab.showAlertDot) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 7.dp, y = (-4).dp)
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(RubyHot)
                                    .border(1.dp, NavyVault, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "!",
                                    color = Color.White,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    lineHeight = 9.sp,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = tab.label,
                        color = if (selected) GoldBright else TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

private fun tabIcon(tab: AppTab): ImageVector = when (tab) {
    AppTab.GAMES -> Icons.Default.Casino
    AppTab.PROMO -> Icons.Default.CardGiftcard
    AppTab.DEPOSIT -> Icons.Default.AccountBalanceWallet
    AppTab.EARN -> Icons.Default.GroupAdd
    AppTab.MENU -> Icons.Default.Menu
}
