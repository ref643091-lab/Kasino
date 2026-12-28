package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundSynthesizer
import com.example.data.AppTab
import com.example.data.AppUiState
import com.example.data.ChatBubble
import com.example.data.GameCatalog
import com.example.data.GameCategory
import com.example.data.GameItem
import com.example.data.GameMode
import com.example.data.LinkedAccount
import com.example.data.LocalStateStore
import com.example.data.MahjongEngine
import com.example.data.TransactionRecord
import com.example.data.WildBountyEngine
import com.example.data.WinCelebration
import com.example.data.formatCoins
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val store = LocalStateStore(application)
    private val _uiState = MutableStateFlow(store.load())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    private val _toastEvent = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvent = _toastEvent.asSharedFlow()

    private var spinJob: Job? = null
    private var autoSpinJob: Job? = null

    init {
        SoundSynthesizer.enabled = _uiState.value.soundEnabled
        startJackpotTicker()
    }

    private fun startJackpotTicker() {
        viewModelScope.launch {
            while (true) {
                delay(1200L)
                _uiState.update { s ->
                    s.copy(
                        jackpotGrand = s.jackpotGrand + Random.nextLong(115, 790),
                        jackpotMajor = s.jackpotMajor + Random.nextLong(65, 420),
                        jackpotMinor = s.jackpotMinor + Random.nextLong(22, 180),
                    )
                }
            }
        }
    }

    private fun persist(state: AppUiState) {
        store.save(state)
    }

    private fun updateAndPersist(transform: (AppUiState) -> AppUiState) {
        _uiState.update { current ->
            val updated = transform(current)
            persist(updated)
            updated
        }
    }

    private fun nowStamp(): String {
        val sdf = SimpleDateFormat("dd MMM, HH:mm", Locale.forLanguageTag("id-ID"))
        return sdf.format(Date())
    }

    fun showMessage(message: String) {
        SoundSynthesizer.playClick()
        notify(message)
    }

    private fun notify(message: String) {
        _toastEvent.tryEmit(message)
    }

    // Navigation & Modals
    fun selectTab(tab: AppTab) {
        SoundSynthesizer.playClick()
        _uiState.update { it.copy(currentTab = tab, activeGame = null, showWalletModal = false, showWithdrawScreen = false) }
    }

    fun setWithdrawScreenVisible(visible: Boolean) {
        SoundSynthesizer.playClick()
        _uiState.update { it.copy(showWithdrawScreen = visible, showWalletModal = false) }
    }

    fun openGame(game: GameItem) {
        SoundSynthesizer.playClick()
        _uiState.update {
            it.copy(
                activeGame = game,
                currentWin = 0L,
                totalRoundWin = 0L,
                multiplierIndex = 0,
                bountyMultiplierIndex = 0,
                freeSpinsRemaining = 0,
                statusBanner = when (game.gameMode) {
                    GameMode.WILD_BOUNTY -> "Gold Frame jadi WILD! Multiplier hingga x32"
                    GameMode.GATES_THUNDER -> "Cocokkan 8+ simbol di mana saja! + Petir x100"
                    GameMode.CRASH_ROCKET -> "Tarik koin sebelum roket meledak!"
                    GameMode.ROULETTE -> "Pilih taruhan meja lalu putar roda 0–36!"
                    GameMode.CARD_TABLE -> "Pilih PLAYER, BANKER, atau SERI!"
                    GameMode.MINES -> "Buka ubin permata, hindari bom!"
                    GameMode.SLOT_777 -> "Tarik tuas drum 3-reel untuk Jackpot 7-7-7!"
                    GameMode.MAHJONG -> "Putar papan ubin untuk mulai cascade!"
                },
                board = MahjongEngine.createInitialBoard(),
                bountyBoard = WildBountyEngine.createInitialBoard(),
                winCelebration = null,
            )
        }
    }

    fun dismissWinCelebration() {
        _uiState.update { it.copy(winCelebration = null) }
    }

    /**
     * Safely deducts a virtual coin bet for any standalone casino game.
     * Returns true if balance was sufficient and deducted.
     */
    fun tryDeductBet(amount: Long): Boolean {
        val current = _uiState.value
        if (amount <= 0L || current.cashBalance < amount) {
            notify("Saldo koin tidak cukup! Isi ulang simulasi di tab Deposit.")
            return false
        }
        SoundSynthesizer.playSpin()
        updateAndPersist { s ->
            s.copy(
                cashBalance = s.cashBalance - amount,
                potBalance = s.potBalance + (amount / 10L).coerceAtLeast(2L),
                totalSpinsCount = s.totalSpinsCount + 1,
                totalRoundWin = 0L,
            )
        }
        return true
    }

    /**
     * Awards a virtual coin win, saves to persistent Transaction History,
     * plays synthesized win chime, and triggers Big/Mega/Super Win popup.
     */
    fun awardGameWin(gameTitle: String, bet: Long, winAmount: Long, method: String) {
        if (winAmount <= 0L) return
        SoundSynthesizer.playWin()
        val celebration = triggerCelebrationIfBig(winAmount, bet)
        val ratio = if (bet > 0L) (winAmount / bet).toInt() else 1
        updateAndPersist { s ->
            s.copy(
                cashBalance = s.cashBalance + winAmount,
                withdrawableBalance = s.withdrawableBalance + (winAmount / 2L),
                totalRoundWin = winAmount,
                lastWinMultiplierText = if (ratio >= 1) "Win ${ratio}X" else s.lastWinMultiplierText,
                winCelebration = celebration,
                transactions = listOf(
                    TransactionRecord(
                        id = "tx_${System.currentTimeMillis()}",
                        title = "Menang $gameTitle",
                        amount = winAmount,
                        bonus = 0L,
                        method = method,
                        type = "GAME",
                        timestamp = nowStamp(),
                    )
                ) + s.transactions,
            )
        }
    }

    fun closeGame() {
        SoundSynthesizer.playClick()
        autoSpinJob?.cancel()
        _uiState.update {
            it.copy(
                activeGame = null,
                autoSpinsRemaining = 0,
                statusBanner = null,
            )
        }
    }

    fun setWalletModalVisible(visible: Boolean) {
        SoundSynthesizer.playClick()
        _uiState.update { it.copy(showWalletModal = visible) }
    }

    fun setInboxModalVisible(visible: Boolean) {
        SoundSynthesizer.playClick()
        _uiState.update { it.copy(showInboxModal = visible) }
    }

    fun setSupportSheetVisible(visible: Boolean) {
        SoundSynthesizer.playClick()
        _uiState.update { it.copy(showSupportSheet = visible) }
    }

    // Lobby Filters
    fun selectCategory(category: GameCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    // Inbox & Support
    fun markAllInboxRead() {
        updateAndPersist { s ->
            s.copy(inboxMessages = s.inboxMessages.map { it.copy(isRead = true) })
        }
        notify("Semua pesan ditandai sudah dibaca")
    }

    fun markInboxMessageRead(id: String) {
        updateAndPersist { s ->
            s.copy(inboxMessages = s.inboxMessages.map { if (it.id == id) it.copy(isRead = true) else it })
        }
    }

    fun sendChatMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val userBubble = ChatBubble("u_${System.currentTimeMillis()}", true, trimmed, "Baru saja")
        val replyText = when {
            trimmed.contains("deposit", ignoreCase = true) || trimmed.contains("top", ignoreCase = true) ->
                "Untuk simulasi top-up, buka tab Deposit, pilih nominal koin, lalu klik Konfirmasi Top-Up Simulasi."
            trimmed.contains("brankas", ignoreCase = true) || trimmed.contains("dompet", ignoreCase = true) ->
                "Anda dapat menyimpan atau mengambil koin virtual di Brankas melalui ikon Dompet di pojok kanan atas."
            trimmed.contains("free", ignoreCase = true) || trimmed.contains("mahjong", ignoreCase = true) ->
                "Dapatkan 3 simbol Scatter di papan Mahjong atau tekan BUY FREE GAME untuk 10x putaran gratis!"
            else ->
                "Terima kasih! Ini adalah layanan CS simulasi KoinNusantara. Semua transaksi dan koin bersifat 100% virtual lokal."
        }
        val botBubble = ChatBubble("b_${System.currentTimeMillis() + 1}", false, replyText, "CS Simulasi")
        _uiState.update { s ->
            s.copy(chatMessages = s.chatMessages + userBubble + botBubble)
        }
    }

    // Wallet Actions
    fun bindPhone(phone: String) {
        val cleaned = phone.trim()
        if (cleaned.length < 8) {
            notify("Masukkan nomor ponsel simulasi minimal 8 digit")
            return
        }
        updateAndPersist { s ->
            s.copy(boundPhone = cleaned)
        }
        notify("Nomor ponsel simulasi berhasil diikat!")
    }

    fun depositToVault(amount: Long) {
        val current = _uiState.value
        if (amount <= 0L || amount > current.cashBalance) {
            notify("Saldo koin utama tidak mencukupi")
            return
        }
        updateAndPersist { s ->
            s.copy(
                cashBalance = s.cashBalance - amount,
                vaultBalance = s.vaultBalance + amount,
                transactions = listOf(
                    TransactionRecord(
                        id = "tx_${System.currentTimeMillis()}",
                        title = "Simpan ke Brankas",
                        amount = amount,
                        bonus = 0L,
                        method = "Brankas Virtual",
                        type = "VAULT",
                        timestamp = nowStamp(),
                    )
                ) + s.transactions,
            )
        }
        notify("${formatCoins(amount)} koin disimpan ke Brankas")
    }

    fun withdrawFromVault(amount: Long) {
        val current = _uiState.value
        if (amount <= 0L || amount > current.vaultBalance) {
            notify("Saldo Brankas tidak mencukupi")
            return
        }
        updateAndPersist { s ->
            s.copy(
                vaultBalance = s.vaultBalance - amount,
                cashBalance = s.cashBalance + amount,
                transactions = listOf(
                    TransactionRecord(
                        id = "tx_${System.currentTimeMillis()}",
                        title = "Ambil dari Brankas",
                        amount = amount,
                        bonus = 0L,
                        method = "Brankas Virtual",
                        type = "VAULT",
                        timestamp = nowStamp(),
                    )
                ) + s.transactions,
            )
        }
        notify("${formatCoins(amount)} koin dipindahkan ke Saldo Utama")
    }

    fun simulateWithdraw(amount: Long) {
        simulateWithdrawWithChannel(amount, _uiState.value.linkedAccounts.firstOrNull()?.bankName ?: "Akun Simulasi")
    }

    fun simulateWithdrawWithChannel(amount: Long, channelName: String): Boolean {
        val current = _uiState.value
        if (amount <= 0L || amount > current.withdrawableBalance) {
            notify("Jumlah melebihi saldo yang dapat ditarik (virtual)")
            return false
        }
        SoundSynthesizer.playSuccess()
        updateAndPersist { s ->
            s.copy(
                withdrawableBalance = s.withdrawableBalance - amount,
                transactions = listOf(
                    TransactionRecord(
                        id = "tx_${System.currentTimeMillis()}",
                        title = "Penarikan Simulasi",
                        amount = amount,
                        bonus = 0L,
                        method = channelName,
                        type = "WITHDRAW",
                        timestamp = nowStamp(),
                    )
                ) + s.transactions,
            )
        }
        notify("Penarikan simulasi ${formatCoins(amount)} berhasil dicatat!")
        return true
    }

    fun claimBonusBalance() {
        val bonus = _uiState.value.bonusBalance
        if (bonus <= 0L) {
            notify("Tidak ada bonus yang siap dipindahkan")
            return
        }
        updateAndPersist { s ->
            s.copy(
                cashBalance = s.cashBalance + s.bonusBalance,
                bonusBalance = 0L,
                transactions = listOf(
                    TransactionRecord(
                        id = "tx_${System.currentTimeMillis()}",
                        title = "Klaim Saldo Bonus",
                        amount = bonus,
                        bonus = 0L,
                        method = "Dompet Virtual",
                        type = "BONUS",
                        timestamp = nowStamp(),
                    )
                ) + s.transactions,
            )
        }
        SoundSynthesizer.playSuccess()
        notify("${formatCoins(bonus)} koin bonus masuk ke Saldo Utama!")
    }

    fun claimPotBalance() {
        val pot = _uiState.value.potBalance
        if (pot <= 0L) {
            notify("Pot uang masih kosong, mainkan ubin untuk mengisi!")
            return
        }
        updateAndPersist { s ->
            s.copy(
                cashBalance = s.cashBalance + s.potBalance,
                potBalance = 0L,
                transactions = listOf(
                    TransactionRecord(
                        id = "tx_${System.currentTimeMillis()}",
                        title = "Klaim Pot Uang Virtual",
                        amount = pot,
                        bonus = 0L,
                        method = "Pot Uang",
                        type = "BONUS",
                        timestamp = nowStamp(),
                    )
                ) + s.transactions,
            )
        }
        SoundSynthesizer.playSuccess()
        notify("Pot uang ${formatCoins(pot)} koin berhasil diklaim!")
    }

    fun addOrUpdateAccount(account: LinkedAccount) {
        updateAndPersist { s ->
            val exists = s.linkedAccounts.any { it.id == account.id }
            val newList = if (exists) {
                s.linkedAccounts.map { if (it.id == account.id) account else it }
            } else {
                listOf(account) + s.linkedAccounts
            }
            s.copy(linkedAccounts = newList)
        }
        notify("Akun pembayaran simulasi disimpan")
    }

    fun deleteAccount(id: String) {
        updateAndPersist { s ->
            s.copy(linkedAccounts = s.linkedAccounts.filterNot { it.id == id })
        }
        notify("Akun simulasi dihapus")
    }

    // Deposit Screen Actions
    fun selectDepositPreset(amount: Long) {
        SoundSynthesizer.playClick()
        _uiState.update {
            it.copy(
                selectedDepositAmount = amount,
                customDepositInput = amount.toString(),
            )
        }
    }

    fun updateCustomDepositInput(raw: String) {
        val digits = raw.filter { it.isDigit() }.take(10)
        val parsed = digits.toLongOrNull()
        _uiState.update {
            it.copy(
                customDepositInput = digits,
                selectedDepositAmount = if (parsed != null && parsed >= 10_000L) parsed else null,
            )
        }
    }

    fun selectPromo(promoId: String) {
        SoundSynthesizer.playClick()
        _uiState.update { it.copy(selectedPromoId = promoId) }
    }

    fun selectPaymentMethod(methodId: String) {
        SoundSynthesizer.playClick()
        _uiState.update { it.copy(selectedPaymentMethodId = methodId) }
    }

    fun computeDepositBonus(amount: Long?, promoId: String): Long {
        if (amount == null || amount <= 0L) return 0L
        val presetBonus = GameCatalog.depositPresets.firstOrNull { it.amount == amount }?.bonus
            ?: (amount * 3L / 100L)
        val promo = GameCatalog.promoOptions.firstOrNull { it.id == promoId }
        val promoExtra = if (promo != null && amount >= promo.minAmount && promo.bonusPercent > 0) {
            (amount * promo.bonusPercent / 100L).coerceAtMost(promo.maxBonus)
        } else {
            0L
        }
        return presetBonus.coerceAtLeast(promoExtra)
    }

    fun confirmDepositSimulation(): TransactionRecord? {
        val s = _uiState.value
        val amount = s.selectedDepositAmount ?: return null
        if (amount < 10_000L) {
            notify("Minimal simulasi top-up 10,000 koin")
            return null
        }
        val bonus = computeDepositBonus(amount, s.selectedPromoId)
        val method = GameCatalog.paymentMethods.firstOrNull { it.id == s.selectedPaymentMethodId }?.name
            ?: "Simulasi Lokal"
        val tx = TransactionRecord(
            id = "tx_${System.currentTimeMillis()}",
            title = "Top-Up Koin Simulasi",
            amount = amount,
            bonus = bonus,
            method = method,
            type = "DEPOSIT",
            timestamp = nowStamp(),
        )
        SoundSynthesizer.playSuccess()
        updateAndPersist { cur ->
            cur.copy(
                cashBalance = cur.cashBalance + amount + bonus,
                withdrawableBalance = cur.withdrawableBalance + amount,
                transactions = listOf(tx) + cur.transactions,
                selectedDepositAmount = null,
                customDepositInput = "",
            )
        }
        return tx
    }

    // Promo, Referral & Menu Actions
    fun claimPromoMission(id: String) {
        val mission = _uiState.value.promoMissions.firstOrNull { it.id == id } ?: return
        if (mission.claimed) return
        SoundSynthesizer.playSuccess()
        updateAndPersist { s ->
            s.copy(
                cashBalance = s.cashBalance + mission.reward,
                promoMissions = s.promoMissions.map { if (it.id == id) it.copy(claimed = true) else it },
                transactions = listOf(
                    TransactionRecord(
                        id = "tx_${System.currentTimeMillis()}",
                        title = "Klaim ${mission.title}",
                        amount = mission.reward,
                        bonus = 0L,
                        method = "Promo Simulasi",
                        type = "BONUS",
                        timestamp = nowStamp(),
                    )
                ) + s.transactions,
            )
        }
        notify("+${formatCoins(mission.reward)} koin dari promo simulasi!")
    }

    fun claimReferralBonus() {
        val s = _uiState.value
        val available = s.invitedFriendsCount - s.referralClaimedCount
        if (available <= 0) {
            SoundSynthesizer.playClick()
            // Simulate inviting a new friend for prototype interactivity
            _uiState.update { it.copy(invitedFriendsCount = it.invitedFriendsCount + 1) }
            notify("1 teman simulasi berhasil bergabung! Tekan Klaim lagi.")
            return
        }
        val reward = available * 15_000L
        SoundSynthesizer.playSuccess()
        updateAndPersist { cur ->
            cur.copy(
                cashBalance = cur.cashBalance + reward,
                referralClaimedCount = cur.invitedFriendsCount,
                transactions = listOf(
                    TransactionRecord(
                        id = "tx_${System.currentTimeMillis()}",
                        title = "Bonus Referral Simulasi",
                        amount = reward,
                        bonus = 0L,
                        method = "Kode ${cur.referralCode}",
                        type = "BONUS",
                        timestamp = nowStamp(),
                    )
                ) + cur.transactions,
            )
        }
        notify("Bonus referral +${formatCoins(reward)} koin virtual diklaim!")
    }

    fun claimDailyCheckIn() {
        if (_uiState.value.dailyCheckInClaimedToday) {
            notify("Bonus harian hari ini sudah diklaim")
            return
        }
        val reward = _uiState.value.dailyCheckInDay * 5_000L + 10_000L
        SoundSynthesizer.playSuccess()
        updateAndPersist { s ->
            s.copy(
                cashBalance = s.cashBalance + reward,
                dailyCheckInClaimedToday = true,
                dailyCheckInDay = (s.dailyCheckInDay % 7) + 1,
                transactions = listOf(
                    TransactionRecord(
                        id = "tx_${System.currentTimeMillis()}",
                        title = "Check-In Harian Simulasi",
                        amount = reward,
                        bonus = 0L,
                        method = "Bonus Harian",
                        type = "BONUS",
                        timestamp = nowStamp(),
                    )
                ) + s.transactions,
            )
        }
        notify("Check-in berhasil! +${formatCoins(reward)} koin virtual.")
    }

    fun toggleSound() {
        val next = !_uiState.value.soundEnabled
        SoundSynthesizer.enabled = next
        if (next) SoundSynthesizer.playClick()
        updateAndPersist { it.copy(soundEnabled = next) }
    }

    fun resetSimulation() {
        autoSpinJob?.cancel()
        spinJob?.cancel()
        store.clear()
        val fresh = store.defaultState()
        _uiState.value = fresh
        persist(fresh)
        notify("Data simulasi lokal telah direset ke awal")
    }

    // Mahjong Game Controls
    fun increaseBet() {
        SoundSynthesizer.playClick()
        val steps = GameCatalog.betSteps
        val idx = steps.indexOfFirst { it >= _uiState.value.currentBet }.coerceAtLeast(0)
        val next = steps.getOrNull(idx + 1) ?: steps.last()
        updateAndPersist { it.copy(currentBet = next) }
    }

    fun decreaseBet() {
        SoundSynthesizer.playClick()
        val steps = GameCatalog.betSteps
        val idx = steps.indexOfFirst { it >= _uiState.value.currentBet }.coerceAtLeast(0)
        val prev = steps.getOrNull(idx - 1) ?: steps.first()
        updateAndPersist { it.copy(currentBet = prev) }
    }

    fun toggleTurbo() {
        SoundSynthesizer.playClick()
        _uiState.update { it.copy(isTurbo = !it.isTurbo) }
    }

    fun buyFreeGame() {
        val s = _uiState.value
        if (s.isSpinning) return
        val cost = s.currentBet * 50L
        if (s.cashBalance < cost) {
            notify("Saldo butuh ${formatCoins(cost)} koin untuk BUY FREE GAME")
            return
        }
        updateAndPersist { cur ->
            cur.copy(
                cashBalance = cur.cashBalance - cost,
                freeSpinsRemaining = cur.freeSpinsRemaining + 10,
                statusBanner = "10x PUTARAN GRATIS AKTIF!",
            )
        }
        notify("Mode Putaran Gratis 10x aktif!")
        spin()
    }

    fun startAutoSpin(count: Int) {
        if (count <= 0) {
            autoSpinJob?.cancel()
            _uiState.update { it.copy(autoSpinsRemaining = 0) }
            return
        }
        autoSpinJob?.cancel()
        _uiState.update { it.copy(autoSpinsRemaining = count) }
        autoSpinJob = viewModelScope.launch {
            while (_uiState.value.autoSpinsRemaining > 0 && _uiState.value.activeGame != null) {
                if (!_uiState.value.isSpinning) {
                    val didSpin = performSpinInternal()
                    if (!didSpin) {
                        _uiState.update { it.copy(autoSpinsRemaining = 0) }
                        break
                    }
                    _uiState.update { it.copy(autoSpinsRemaining = (it.autoSpinsRemaining - 1).coerceAtLeast(0)) }
                    delay(if (_uiState.value.isTurbo) 220L else 520L)
                } else {
                    delay(120L)
                }
            }
        }
    }

    fun spin() {
        if (_uiState.value.isSpinning) return
        spinJob = viewModelScope.launch {
            performSpinInternal()
        }
    }

    private suspend fun performSpinInternal(): Boolean {
        return when (_uiState.value.activeGame?.gameMode) {
            GameMode.WILD_BOUNTY -> performWildBountySpin()
            else -> performMahjongSpin()
        }
    }

    private fun triggerCelebrationIfBig(roundTotal: Long, bet: Long): WinCelebration? {
        if (bet <= 0L) return null
        val ratio = roundTotal / bet
        return when {
            ratio >= 15L -> WinCelebration("SUPER WIN", roundTotal)
            ratio >= 8L -> WinCelebration("MEGA WIN", roundTotal)
            ratio >= 3L -> WinCelebration("BIG WIN", roundTotal)
            else -> null
        }
    }

    private suspend fun performWildBountySpin(): Boolean {
        val startState = _uiState.value
        val isFree = startState.freeSpinsRemaining > 0
        val bet = startState.currentBet
        if (!isFree && startState.cashBalance < bet) {
            notify("Saldo koin tidak cukup. Isi ulang simulasi di tab Deposit!")
            return false
        }
        val potContrib = if (isFree) 0L else (bet / 10L).coerceAtLeast(5L)
        val baseMultIdx = if (isFree) 3 else 0 // Free spins start at x8!
        updateAndPersist { s ->
            s.copy(
                cashBalance = if (isFree) s.cashBalance else s.cashBalance - bet,
                potBalance = s.potBalance + potContrib,
                freeSpinsRemaining = if (isFree) s.freeSpinsRemaining - 1 else s.freeSpinsRemaining,
                isSpinning = true,
                currentWin = 0L,
                totalRoundWin = 0L,
                bountyMultiplierIndex = baseMultIdx,
                statusBanner = if (isFree) "FREE GAME x8 berjalan..." else "Memutar reel Wild Bounty...",
                totalSpinsCount = s.totalSpinsCount + 1,
            )
        }

        val stepDelay = if (_uiState.value.isTurbo) 140L else 300L
        SoundSynthesizer.playSpin()
        var board = WildBountyEngine.spinBoard(isFree)
        _uiState.update { it.copy(bountyBoard = board) }
        delay(stepDelay)

        var cascadeStep = 0
        var roundTotal = 0L
        var triggeredFree = 0

        while (cascadeStep < 6) {
            val eval = WildBountyEngine.evaluate(board, bet)
            if (eval.matchedCoords.isEmpty()) break

            val multIdx = (baseMultIdx + cascadeStep).coerceAtMost(5)
            val multVal = when (multIdx) {
                0 -> 1
                1 -> 2
                2 -> 4
                3 -> 8
                4 -> 16
                else -> 32
            }
            val stepWin = eval.baseWin * multVal
            roundTotal += stepWin
            if (eval.triggeredFreeGame) triggeredFree += 10

            SoundSynthesizer.playMatch(multIdx + 1)
            board = WildBountyEngine.markMatched(board, eval.matchedCoords)
            _uiState.update { s ->
                s.copy(
                    bountyBoard = board,
                    bountyMultiplierIndex = multIdx,
                    currentWin = stepWin,
                    totalRoundWin = roundTotal,
                    statusBanner = if (eval.triggeredFreeGame) {
                        "SCATTER! +10 Free Game (x8) & +${formatCoins(stepWin)}"
                    } else {
                        "Bounty x$multVal! +${formatCoins(stepWin)} koin"
                    },
                )
            }
            delay(if (_uiState.value.isTurbo) 280L else 540L)

            board = WildBountyEngine.tumbleWithGoldTransform(board, isFree)
            _uiState.update { it.copy(bountyBoard = board) }
            delay(if (_uiState.value.isTurbo) 180L else 340L)
            cascadeStep++
        }

        val celebration = triggerCelebrationIfBig(roundTotal, bet)
        val winRatio = if (bet > 0) (roundTotal / bet).toInt() else 0
        val gameTitle = _uiState.value.activeGame?.title ?: "WILD BOUNTY"
        if (roundTotal > 0L) SoundSynthesizer.playWin()

        updateAndPersist { s ->
            val updatedTx = if (roundTotal > 0L) {
                listOf(
                    TransactionRecord(
                        id = "tx_${System.currentTimeMillis()}",
                        title = "Menang $gameTitle",
                        amount = roundTotal,
                        bonus = 0L,
                        method = "Bounty x${s.activeBountyMultiplier}",
                        type = "GAME",
                        timestamp = nowStamp(),
                    )
                ) + s.transactions
            } else s.transactions

            s.copy(
                cashBalance = s.cashBalance + roundTotal,
                withdrawableBalance = s.withdrawableBalance + (roundTotal / 2L),
                freeSpinsRemaining = s.freeSpinsRemaining + triggeredFree,
                isSpinning = false,
                lastWinMultiplierText = if (winRatio >= 1) "Win ${winRatio}X" else s.lastWinMultiplierText,
                transactions = updatedTx,
                winCelebration = celebration,
                statusBanner = if (roundTotal > 0L) "Total Menang: +${formatCoins(roundTotal)} koin!" else "Putar lagi untuk Golden WILD!",
            )
        }
        return true
    }

    fun spinClassic777() {
        val s = _uiState.value
        if (s.isSpinning) return
        val bet = s.currentBet
        if (s.cashBalance < bet) {
            notify("Saldo koin tidak cukup. Isi ulang simulasi di tab Deposit!")
            return
        }
        spinJob = viewModelScope.launch {
            val symbols = listOf("7", "💎", "👑", "BAR", "🍒", "⭐")
            SoundSynthesizer.playSpin()
            updateAndPersist { cur ->
                cur.copy(
                    cashBalance = cur.cashBalance - bet,
                    isSpinning = true,
                    totalRoundWin = 0L,
                    statusBanner = "Memutar Slot 777...",
                )
            }
            repeat(4) {
                _uiState.update { cur ->
                    cur.copy(classicReels = List(3) { symbols[Random.nextInt(symbols.size)] })
                }
                delay(110L)
            }
            val finalReels = if (Random.nextInt(100) < 42) {
                val winSym = if (Random.nextInt(100) < 20) "7" else symbols[Random.nextInt(symbols.size)]
                if (Random.nextInt(100) < 40) listOf(winSym, winSym, winSym)
                else listOf(winSym, winSym, symbols[Random.nextInt(symbols.size)])
            } else {
                List(3) { symbols[Random.nextInt(symbols.size)] }
            }
            val mult = when {
                finalReels.all { it == "7" } -> 50L
                finalReels.all { it == "💎" } -> 25L
                finalReels.distinct().size == 1 -> 10L
                finalReels.distinct().size == 2 -> 2L
                else -> 0L
            }
            val win = bet * mult
            if (win > 0L) SoundSynthesizer.playWin()
            val celebration = triggerCelebrationIfBig(win, bet)
            updateAndPersist { cur ->
                val updatedTx = if (win > 0L) {
                    listOf(
                        TransactionRecord(
                            id = "tx_${System.currentTimeMillis()}",
                            title = "Menang Slot 777",
                            amount = win,
                            bonus = 0L,
                            method = finalReels.joinToString(" - "),
                            type = "GAME",
                            timestamp = nowStamp(),
                        )
                    ) + cur.transactions
                } else cur.transactions
                cur.copy(
                    classicReels = finalReels,
                    cashBalance = cur.cashBalance + win,
                    withdrawableBalance = cur.withdrawableBalance + (win / 2L),
                    totalRoundWin = win,
                    isSpinning = false,
                    transactions = updatedTx,
                    winCelebration = celebration,
                    statusBanner = if (win > 0L) "Jackpot ${mult}x! +${formatCoins(win)} koin" else "Belum cocok, putar lagi!",
                )
            }
        }
    }

    fun spinFortuneWheel() {
        val s = _uiState.value
        if (s.isWheelSpinning) return
        val bet = s.currentBet
        if (s.cashBalance < bet) {
            notify("Saldo koin tidak cukup. Isi ulang simulasi di tab Deposit!")
            return
        }
        viewModelScope.launch {
            val prizes = listOf(0L, 1L, 2L, 3L, 5L, 10L, 2L, 1L)
            val idx = Random.nextInt(prizes.size)
            val mult = prizes[idx]
            val targetDeg = s.wheelRotationDeg + 1080f + (idx * 45f)
            SoundSynthesizer.playSpin()
            updateAndPersist { cur ->
                cur.copy(
                    cashBalance = cur.cashBalance - bet,
                    isWheelSpinning = true,
                    wheelRotationDeg = targetDeg,
                    wheelLastPrizeLabel = "Roda berputar...",
                )
            }
            delay(2250L)
            val win = bet * mult
            if (win > 0L) SoundSynthesizer.playWin()
            val celebration = triggerCelebrationIfBig(win, bet)
            updateAndPersist { cur ->
                val updatedTx = if (win > 0L) {
                    listOf(
                        TransactionRecord(
                            id = "tx_${System.currentTimeMillis()}",
                            title = "Menang Roda Kasino",
                            amount = win,
                            bonus = 0L,
                            method = "Pengali ${mult}x",
                            type = "GAME",
                            timestamp = nowStamp(),
                        )
                    ) + cur.transactions
                } else cur.transactions
                cur.copy(
                    cashBalance = cur.cashBalance + win,
                    withdrawableBalance = cur.withdrawableBalance + (win / 2L),
                    totalRoundWin = win,
                    isWheelSpinning = false,
                    transactions = updatedTx,
                    winCelebration = celebration,
                    wheelLastPrizeLabel = if (win > 0L) "Menang x$mult! +${formatCoins(win)} koin" else "Zonk x0, coba lagi!",
                )
            }
        }
    }

    private suspend fun performMahjongSpin(): Boolean {
        val startState = _uiState.value
        val isFree = startState.freeSpinsRemaining > 0
        val bet = startState.currentBet

        if (!isFree && startState.cashBalance < bet) {
            notify("Saldo koin tidak cukup. Isi ulang simulasi di tab Deposit!")
            return false
        }

        // Deduct bet (unless free game), add small share to virtual pot
        val potContrib = if (isFree) 0L else (bet / 10L).coerceAtLeast(5L)
        updateAndPersist { s ->
            s.copy(
                cashBalance = if (isFree) s.cashBalance else s.cashBalance - bet,
                potBalance = s.potBalance + potContrib,
                freeSpinsRemaining = if (isFree) s.freeSpinsRemaining - 1 else s.freeSpinsRemaining,
                isSpinning = true,
                currentWin = 0L,
                totalRoundWin = 0L,
                multiplierIndex = 0,
                statusBanner = if (isFree) "Putaran Gratis berjalan..." else "Mengacak ubin Mahjong...",
                totalSpinsCount = s.totalSpinsCount + 1,
            )
        }

        val stepDelay = if (_uiState.value.isTurbo) 140L else 320L

        // Initial reel shuffle animation frame
        SoundSynthesizer.playSpin()
        _uiState.update { it.copy(board = MahjongEngine.spinBoard(isFree)) }
        delay(stepDelay)

        var board = _uiState.value.board
        var cascadeStep = 0
        var roundTotal = 0L
        var triggeredFreeTotal = 0

        while (cascadeStep < 5) {
            val eval = MahjongEngine.evaluate(board, bet)
            if (eval.matchedCoords.isEmpty()) break

            val multIdx = cascadeStep.coerceAtMost(3)
            val multVal = when (multIdx) {
                0 -> 1
                1 -> 2
                2 -> 3
                else -> 5
            }
            val stepWin = eval.baseWin * multVal
            roundTotal += stepWin

            if (eval.triggeredFreeGame) {
                triggeredFreeTotal += 10
            }

            SoundSynthesizer.playMatch(multVal)

            // Highlight matched tiles
            board = MahjongEngine.markMatched(board, eval.matchedCoords)
            _uiState.update { s ->
                s.copy(
                    board = board,
                    multiplierIndex = multIdx,
                    currentWin = stepWin,
                    totalRoundWin = roundTotal,
                    statusBanner = if (eval.triggeredFreeGame) {
                        "SCATTER! +10 Putaran Gratis & Menang +${formatCoins(stepWin)}"
                    } else {
                        "Cascade x$multVal! +${formatCoins(stepWin)} koin"
                    },
                )
            }
            delay(if (_uiState.value.isTurbo) 280L else 560L)

            // Tumble new tiles from top
            board = MahjongEngine.tumble(board, isFree)
            _uiState.update { it.copy(board = board) }
            delay(if (_uiState.value.isTurbo) 190L else 380L)

            cascadeStep++
        }

        val celebration = triggerCelebrationIfBig(roundTotal, bet)
        val winRatio = if (bet > 0) (roundTotal / bet).toInt() else 0
        val gameTitle = _uiState.value.activeGame?.title ?: "MAHJONG WAYS"
        if (roundTotal > 0L) {
            SoundSynthesizer.playWin()
        }
        updateAndPersist { s ->
            val newMultText = if (winRatio >= 1) "Win ${winRatio}X" else s.lastWinMultiplierText
            val updatedTx = if (roundTotal > 0L) {
                listOf(
                    TransactionRecord(
                        id = "tx_${System.currentTimeMillis()}",
                        title = "Menang $gameTitle",
                        amount = roundTotal,
                        bonus = 0L,
                        method = if (cascadeStep > 1) "Cascade ${cascadeStep}x" else "Spin Papan Ubin",
                        type = "GAME",
                        timestamp = nowStamp(),
                    )
                ) + s.transactions
            } else {
                s.transactions
            }
            s.copy(
                cashBalance = s.cashBalance + roundTotal,
                withdrawableBalance = s.withdrawableBalance + (roundTotal / 2L),
                freeSpinsRemaining = s.freeSpinsRemaining + triggeredFreeTotal,
                isSpinning = false,
                lastWinMultiplierText = newMultText,
                transactions = updatedTx,
                winCelebration = celebration,
                statusBanner = when {
                    roundTotal > 0L -> "Total Menang: +${formatCoins(roundTotal)} koin!"
                    s.freeSpinsRemaining > 0 -> "Sisa ${s.freeSpinsRemaining} Putaran Gratis"
                    else -> "Belum cocok, coba putar lagi!"
                },
            )
        }
        return true
    }

    override fun onCleared() {
        super.onCleared()
        spinJob?.cancel()
        autoSpinJob?.cancel()
    }
}
