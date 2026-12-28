package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Persistent local storage using SharedPreferences + JSON
 * (native Android equivalent of browser localStorage).
 */
class LocalStateStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): AppUiState {
        val raw = prefs.getString(KEY_STATE, null) ?: return defaultState()
        return runCatching {
            val obj = JSONObject(raw)
            val accounts = parseAccounts(obj.optJSONArray("linkedAccounts"))
            val txList = parseTransactions(obj.optJSONArray("transactions"))
            val inbox = parseInbox(obj.optJSONArray("inboxMessages"))
            val missions = parseMissions(obj.optJSONArray("promoMissions"))

            AppUiState(
                cashBalance = obj.optLong("cashBalance", 250_000L),
                withdrawableBalance = obj.optLong("withdrawableBalance", 120_000L),
                bonusBalance = obj.optLong("bonusBalance", 35_000L),
                vaultBalance = obj.optLong("vaultBalance", 500_000L),
                potBalance = obj.optLong("potBalance", 18_500L),
                lastWinMultiplierText = obj.optString("lastWinMultiplierText", "Win 108X"),
                playerName = obj.optString("playerName", "Raka Nusantara"),
                vipLevel = obj.optInt("vipLevel", 7),
                boundPhone = obj.optString("boundPhone", ""),
                invitedFriendsCount = obj.optInt("invitedFriendsCount", 3),
                referralClaimedCount = obj.optInt("referralClaimedCount", 0),
                dailyCheckInDay = obj.optInt("dailyCheckInDay", 1),
                dailyCheckInClaimedToday = obj.optBoolean("dailyCheckInClaimedToday", false),
                soundEnabled = obj.optBoolean("soundEnabled", true),
                jackpotGrand = obj.optLong("jackpotGrand", 3_179_295_373L),
                jackpotMajor = obj.optLong("jackpotMajor", 1_978_192_467L),
                jackpotMinor = obj.optLong("jackpotMinor", 340_546_175L),
                currentBet = obj.optLong("currentBet", 50L),
                totalSpinsCount = obj.optInt("totalSpinsCount", 0),
                linkedAccounts = accounts.ifEmpty { GameCatalog.defaultLinkedAccounts() },
                transactions = txList.ifEmpty { GameCatalog.defaultTransactions() },
                inboxMessages = inbox.ifEmpty { GameCatalog.defaultInboxMessages() },
                promoMissions = missions.ifEmpty { GameCatalog.defaultPromoMissions() },
                chatMessages = defaultChat(),
                board = MahjongEngine.createInitialBoard(),
                bountyBoard = WildBountyEngine.createInitialBoard(),
            )
        }.getOrElse { defaultState() }
    }

    fun save(state: AppUiState) {
        val obj = JSONObject().apply {
            put("cashBalance", state.cashBalance)
            put("withdrawableBalance", state.withdrawableBalance)
            put("bonusBalance", state.bonusBalance)
            put("vaultBalance", state.vaultBalance)
            put("potBalance", state.potBalance)
            put("lastWinMultiplierText", state.lastWinMultiplierText)
            put("playerName", state.playerName)
            put("vipLevel", state.vipLevel)
            put("boundPhone", state.boundPhone)
            put("invitedFriendsCount", state.invitedFriendsCount)
            put("referralClaimedCount", state.referralClaimedCount)
            put("dailyCheckInDay", state.dailyCheckInDay)
            put("dailyCheckInClaimedToday", state.dailyCheckInClaimedToday)
            put("soundEnabled", state.soundEnabled)
            put("jackpotGrand", state.jackpotGrand)
            put("jackpotMajor", state.jackpotMajor)
            put("jackpotMinor", state.jackpotMinor)
            put("currentBet", state.currentBet)
            put("totalSpinsCount", state.totalSpinsCount)

            put("linkedAccounts", JSONArray().apply {
                state.linkedAccounts.forEach { acc ->
                    put(JSONObject().apply {
                        put("id", acc.id)
                        put("bankName", acc.bankName)
                        put("accountHolder", acc.accountHolder)
                        put("accountNumber", acc.accountNumber)
                        put("accountType", acc.accountType)
                    })
                }
            })

            put("transactions", JSONArray().apply {
                state.transactions.take(50).forEach { tx ->
                    put(JSONObject().apply {
                        put("id", tx.id)
                        put("title", tx.title)
                        put("amount", tx.amount)
                        put("bonus", tx.bonus)
                        put("method", tx.method)
                        put("type", tx.type)
                        put("timestamp", tx.timestamp)
                    })
                }
            })

            put("inboxMessages", JSONArray().apply {
                state.inboxMessages.forEach { msg ->
                    put(JSONObject().apply {
                        put("id", msg.id)
                        put("title", msg.title)
                        put("body", msg.body)
                        put("time", msg.time)
                        put("isRead", msg.isRead)
                    })
                }
            })

            put("promoMissions", JSONArray().apply {
                state.promoMissions.forEach { m ->
                    put(JSONObject().apply {
                        put("id", m.id)
                        put("title", m.title)
                        put("description", m.description)
                        put("reward", m.reward)
                        put("claimed", m.claimed)
                    })
                }
            })
        }
        prefs.edit().putString(KEY_STATE, obj.toString()).apply()
    }

    fun clear() {
        prefs.edit().remove(KEY_STATE).apply()
    }

    fun defaultState(): AppUiState = AppUiState(
        linkedAccounts = GameCatalog.defaultLinkedAccounts(),
        transactions = GameCatalog.defaultTransactions(),
        inboxMessages = GameCatalog.defaultInboxMessages(),
        promoMissions = GameCatalog.defaultPromoMissions(),
        chatMessages = defaultChat(),
        board = MahjongEngine.createInitialBoard(),
        bountyBoard = WildBountyEngine.createInitialBoard(),
    )

    private fun defaultChat(): List<ChatBubble> = listOf(
        ChatBubble(
            id = "c1",
            fromUser = false,
            text = "Halo Raka! Ada yang bisa kami bantu seputar simulasi koin virtual KoinNusantara?",
            time = "Online",
        ),
    )

    private fun parseAccounts(arr: JSONArray?): List<LinkedAccount> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                add(
                    LinkedAccount(
                        id = o.optString("id"),
                        bankName = o.optString("bankName"),
                        accountHolder = o.optString("accountHolder"),
                        accountNumber = o.optString("accountNumber"),
                        accountType = o.optString("accountType"),
                    )
                )
            }
        }
    }

    private fun parseTransactions(arr: JSONArray?): List<TransactionRecord> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                add(
                    TransactionRecord(
                        id = o.optString("id"),
                        title = o.optString("title"),
                        amount = o.optLong("amount"),
                        bonus = o.optLong("bonus"),
                        method = o.optString("method"),
                        type = o.optString("type"),
                        timestamp = o.optString("timestamp"),
                    )
                )
            }
        }
    }

    private fun parseInbox(arr: JSONArray?): List<InboxMessage> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                add(
                    InboxMessage(
                        id = o.optString("id"),
                        title = o.optString("title"),
                        body = o.optString("body"),
                        time = o.optString("time"),
                        isRead = o.optBoolean("isRead", false),
                    )
                )
            }
        }
    }

    private fun parseMissions(arr: JSONArray?): List<PromoMission> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                add(
                    PromoMission(
                        id = o.optString("id"),
                        title = o.optString("title"),
                        description = o.optString("description"),
                        reward = o.optLong("reward"),
                        claimed = o.optBoolean("claimed", false),
                    )
                )
            }
        }
    }

    companion object {
        private const val PREFS_NAME = "koin_nusantara_local_state"
        private const val KEY_STATE = "app_ui_state_v1"
    }
}
