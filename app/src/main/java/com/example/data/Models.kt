package com.example.data

import java.text.NumberFormat
import java.util.Locale

enum class AppTab(val label: String, val showAlertDot: Boolean = false) {
    GAMES("Permainan"),
    PROMO("Promo", showAlertDot = true),
    DEPOSIT("Deposit", showAlertDot = true),
    EARN("Dapatkan"),
    MENU("Menu"),
}

enum class GameCategory(val label: String, val isHot: Boolean = false) {
    ALL("Semua"),
    ARCADE("777 Arkade", isHot = true),
    ACTION("Ikan/Aksi"),
    CRASH("Roket/Crash", isHot = true),
    SPIN("Roda/Spin"),
    CARD("Kartu"),
}

enum class TileSymbol(
    val code: String,
    val displayLabel: String,
    val payoutBase: Int,
) {
    WAN_ONE("1W", "一", 10),
    WAN_FIVE("5W", "五", 14),
    BAMBOO("BM", "竹", 18),
    CIRCLE("CC", "筒", 22),
    DRAGON_GREEN("DG", "發", 30),
    DRAGON_RED("DR", "中", 36),
    WILD("WD", "WILD", 0),
    SCATTER("SC", "SCATTER", 0),
}

enum class GameMode {
    MAHJONG,
    WILD_BOUNTY,
    GATES_THUNDER,
    CRASH_ROCKET,
    ROULETTE,
    CARD_TABLE,
    MINES,
    SLOT_777,
}

enum class BountySymbol(
    val code: String,
    val label: String,
    val payoutBase: Int,
) {
    JACK("J", "J", 8),
    QUEEN("Q", "Q", 10),
    KING("K", "K", 12),
    ACE("A", "A", 14),
    COMPASS("KP", "KOMPAS", 20),
    COIN_BAG("KB", "KARUNG", 26),
    HAT("TP", "TOPI", 32),
    BADGE("BS", "SHERIFF", 40),
    WILD("WD", "WILD", 0),
    SCATTER("SC", "SCATTER", 0),
}

enum class CardArtStyle {
    IMAGE_MAHJONG,
    IMAGE_THUNDER,
    IMAGE_BOUNTY,
    IMAGE_AZTEC,
    IMAGE_ROYAL777,
    IMAGE_DRAGON,
    IMAGE_MONKEY,
    IMAGE_ROCKET,
    IMAGE_OCEAN,
    IMAGE_CARDS,
    IMAGE_GEMS,
    IMAGE_NEKO,
}

data class GameItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: GameCategory,
    val artStyle: CardArtStyle,
    val gameMode: GameMode = GameMode.MAHJONG,
    val isHot: Boolean = true,
    val isMahjongPlayable: Boolean = true,
)

data class DepositPreset(
    val amount: Long,
    val bonus: Long,
    val badgeText: String,
)

data class PromoOption(
    val id: String,
    val title: String,
    val description: String,
    val bonusPercent: Int,
    val maxBonus: Long,
    val minAmount: Long,
)

data class PaymentMethod(
    val id: String,
    val name: String,
    val type: String,
    val feeLabel: String,
)

data class LinkedAccount(
    val id: String,
    val bankName: String,
    val accountHolder: String,
    val accountNumber: String,
    val accountType: String,
)

data class TransactionRecord(
    val id: String,
    val title: String,
    val amount: Long,
    val bonus: Long,
    val method: String,
    val type: String, // "DEPOSIT", "WITHDRAW", "VAULT", "BONUS", "GAME"
    val timestamp: String,
)

data class InboxMessage(
    val id: String,
    val title: String,
    val body: String,
    val time: String,
    val isRead: Boolean = false,
)

data class PromoMission(
    val id: String,
    val title: String,
    val description: String,
    val reward: Long,
    val claimed: Boolean = false,
)

data class ChatBubble(
    val id: String,
    val fromUser: Boolean,
    val text: String,
    val time: String,
)

data class MahjongCell(
    val id: Long,
    val symbol: TileSymbol,
    val isMatched: Boolean = false,
    val isNew: Boolean = false,
)

data class BountyCell(
    val id: Long,
    val symbol: BountySymbol,
    val isGoldFramed: Boolean = false,
    val isMatched: Boolean = false,
    val isNew: Boolean = false,
)

data class WinCelebration(
    val tier: String, // "BIG WIN", "MEGA WIN", "SUPER WIN"
    val amount: Long,
)

data class AppUiState(
    val currentTab: AppTab = AppTab.GAMES,
    val activeGame: GameItem? = null,
    val showWalletModal: Boolean = false,
    val showWithdrawScreen: Boolean = false,
    val showInboxModal: Boolean = false,
    val showSupportSheet: Boolean = false,

    // Persistent Virtual Coin Balances
    val cashBalance: Long = 250_000L,
    val withdrawableBalance: Long = 120_000L,
    val bonusBalance: Long = 35_000L,
    val vaultBalance: Long = 500_000L,
    val potBalance: Long = 18_500L,
    val lastWinMultiplierText: String = "Win 108X",

    // Player & Preferences
    val playerName: String = "Raka Nusantara",
    val vipLevel: Int = 7,
    val boundPhone: String = "",
    val referralCode: String = "NUSANTARA77",
    val invitedFriendsCount: Int = 3,
    val referralClaimedCount: Int = 0,
    val dailyCheckInDay: Int = 1,
    val dailyCheckInClaimedToday: Boolean = false,
    val soundEnabled: Boolean = true,

    // Lobby State
    val selectedCategory: GameCategory = GameCategory.ALL,
    val searchQuery: String = "",
    val jackpotGrand: Long = 3_179_295_373L,
    val jackpotMajor: Long = 1_978_192_467L,
    val jackpotMinor: Long = 340_546_175L,

    // Deposit State
    val selectedDepositAmount: Long? = null,
    val customDepositInput: String = "",
    val selectedPromoId: String = "promo_extra_max",
    val selectedPaymentMethodId: String = "ewallet_sim",

    // Lists
    val linkedAccounts: List<LinkedAccount> = emptyList(),
    val transactions: List<TransactionRecord> = emptyList(),
    val inboxMessages: List<InboxMessage> = emptyList(),
    val promoMissions: List<PromoMission> = emptyList(),
    val chatMessages: List<ChatBubble> = emptyList(),

    // Mahjong Game State (5 cols x 4 rows)
    val board: List<List<MahjongCell>> = emptyList(),
    val currentBet: Long = 50L,
    val currentWin: Long = 0L,
    val totalRoundWin: Long = 0L,
    val multiplierIndex: Int = 0, // 0->x1, 1->x2, 2->x3, 3->x5
    val isSpinning: Boolean = false,
    val isTurbo: Boolean = false,
    val freeSpinsRemaining: Int = 0,
    val autoSpinsRemaining: Int = 0,
    val statusBanner: String? = null,
    val totalSpinsCount: Int = 0,

    // Wild Bounty Showdown State (5 cols x 3 rows)
    val bountyBoard: List<List<BountyCell>> = emptyList(),
    val bountyMultiplierIndex: Int = 0, // 0->x1, 1->x2, 2->x4, 3->x8, 4->x16, 5->x32

    // Casino 777 & Fortune Wheel State
    val classicReels: List<String> = listOf("7", "7", "7"),
    val wheelRotationDeg: Float = 0f,
    val wheelLastPrizeLabel: String = "Siap Putar!",
    val isWheelSpinning: Boolean = false,

    // Celebration overlay
    val winCelebration: WinCelebration? = null,
) {
    val unreadInboxCount: Int
        get() = inboxMessages.count { !it.isRead }

    val activeMultiplier: Int
        get() = when (multiplierIndex) {
            0 -> 1
            1 -> 2
            2 -> 3
            else -> 5
        }

    val activeBountyMultiplier: Int
        get() = when (bountyMultiplierIndex) {
            0 -> 1
            1 -> 2
            2 -> 4
            3 -> 8
            4 -> 16
            else -> 32
        }
}

private val usFormat: NumberFormat
    get() = NumberFormat.getNumberInstance(Locale.US)

fun formatCoins(value: Long): String = usFormat.format(value)

fun formatRupiahSim(value: Long): String = "Koin ${formatCoins(value)}"
