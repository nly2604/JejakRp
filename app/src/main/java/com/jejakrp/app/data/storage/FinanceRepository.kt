package com.jejakrp.app.data.storage

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.jejakrp.app.data.auth.AuthLogic
import com.jejakrp.app.data.model.AccountWallet
import com.jejakrp.app.data.model.AppNotification
import com.jejakrp.app.data.model.CustomCategory
import com.jejakrp.app.data.model.SavingsTarget
import com.jejakrp.app.data.model.TargetContribution
import com.jejakrp.app.data.model.Transaction
import com.jejakrp.app.data.model.TransactionType
import org.json.JSONArray
import org.json.JSONObject

data class UserFinanceSnapshot(
    val wallets: List<AccountWallet> = emptyList(),
    val transactions: List<Transaction> = emptyList(),
    val targets: List<SavingsTarget> = emptyList(),
    val notifications: List<AppNotification> = emptyList(),
    val customCategories: List<CustomCategory> = emptyList(),
    val dailyBudgetLimit: Long = 0L,
    val unassignedNetBalance: Long = 0L,
    val reminderEnabled: Boolean = false
)

/**
 * Serialisasi JSON untuk seluruh data keuangan lokal agar mudah diuji dan stabil.
 */
object FinanceJsonCodec {
    fun encodeWallets(wallets: List<AccountWallet>): String {
        val array = JSONArray()
        wallets.forEach { w ->
            array.put(
                JSONObject().apply {
                    put("id", w.id)
                    put("badgeText", w.badgeText)
                    put("name", w.name)
                    put("typeLabel", w.typeLabel)
                    put("balance", w.balance)
                    put("containerColor", w.containerColor.toArgb())
                    put("subtitleColor", w.subtitleColor.toArgb())
                    put("hasWaveDecoration", w.hasWaveDecoration)
                }
            )
        }
        return array.toString()
    }

    fun decodeWallets(raw: String?): List<AccountWallet> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        AccountWallet(
                            id = obj.optString("id"),
                            badgeText = obj.optString("badgeText"),
                            name = obj.optString("name"),
                            typeLabel = obj.optString("typeLabel"),
                            balance = obj.optLong("balance"),
                            containerColor = Color(obj.optInt("containerColor")),
                            subtitleColor = Color(obj.optInt("subtitleColor")),
                            hasWaveDecoration = obj.optBoolean("hasWaveDecoration", false)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun encodeTransactions(transactions: List<Transaction>): String {
        val array = JSONArray()
        transactions.forEach { tx ->
            array.put(
                JSONObject().apply {
                    put("id", tx.id)
                    put("title", tx.title)
                    put("amount", tx.amount)
                    put("type", tx.type.name)
                    put("categoryId", tx.categoryId)
                    put("categoryName", tx.categoryName)
                    put("emoji", tx.emoji)
                    put("walletName", tx.walletName)
                    put("dateGroup", tx.dateGroup)
                    put("timeLabel", tx.timeLabel)
                    put("note", tx.note)
                    put("isVerified", tx.isVerified)
                    put("createdAtMillis", tx.createdAtMillis)
                    if (!tx.targetId.isNullOrBlank()) put("targetId", tx.targetId)
                    if (!tx.targetContributionId.isNullOrBlank()) put("targetContributionId", tx.targetContributionId)
                    if (!tx.destinationWalletName.isNullOrBlank()) put("destinationWalletName", tx.destinationWalletName)
                }
            )
        }
        return array.toString()
    }

    fun decodeTransactions(raw: String?): List<Transaction> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val type = runCatching {
                        TransactionType.valueOf(obj.optString("type", TransactionType.EXPENSE.name))
                    }.getOrDefault(TransactionType.EXPENSE)
                    add(
                        Transaction(
                            id = obj.optString("id"),
                            title = obj.optString("title"),
                            amount = obj.optLong("amount"),
                            type = type,
                            categoryId = obj.optString("categoryId"),
                            categoryName = obj.optString("categoryName"),
                            emoji = obj.optString("emoji"),
                            walletName = obj.optString("walletName"),
                            dateGroup = obj.optString("dateGroup"),
                            timeLabel = obj.optString("timeLabel"),
                            note = obj.optString("note"),
                            isVerified = obj.optBoolean("isVerified", false),
                            createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis()),
                            targetId = obj.optString("targetId").takeIf { it.isNotBlank() },
                            targetContributionId = obj.optString("targetContributionId").takeIf { it.isNotBlank() },
                            destinationWalletName = obj.optString("destinationWalletName").takeIf { it.isNotBlank() }
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun encodeTargets(targets: List<SavingsTarget>): String {
        val array = JSONArray()
        targets.forEach { t ->
            val contributionsArray = JSONArray()
            t.contributions.forEach { c ->
                contributionsArray.put(
                    JSONObject().apply {
                        put("id", c.id)
                        put("amount", c.amount)
                        if (!c.sourceWalletName.isNullOrBlank()) {
                            put("sourceWalletName", c.sourceWalletName)
                        }
                        put("createdAtMillis", c.createdAtMillis)
                        if (c.isWithdrawal) put("isWithdrawal", true)
                        if (c.note.isNotBlank()) put("note", c.note)
                    }
                )
            }
            array.put(
                JSONObject().apply {
                    put("id", t.id)
                    put("title", t.title)
                    put("emoji", t.emoji)
                    put("currentAmount", t.currentAmount)
                    put("targetAmount", t.targetAmount)
                    put("deadlineLabel", t.deadlineLabel)
                    put("accentColor", t.accentColor.toArgb())
                    put("contributions", contributionsArray)
                }
            )
        }
        return array.toString()
    }

    fun decodeTargets(raw: String?): List<SavingsTarget> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val contributionsJson = obj.optJSONArray("contributions")
                    val contributions = if (contributionsJson != null) {
                        buildList {
                            for (j in 0 until contributionsJson.length()) {
                                val cObj = contributionsJson.getJSONObject(j)
                                add(
                                    TargetContribution(
                                        id = cObj.optString("id"),
                                        amount = cObj.optLong("amount"),
                                        sourceWalletName = cObj.optString("sourceWalletName").takeIf { it.isNotBlank() },
                                        createdAtMillis = cObj.optLong("createdAtMillis", System.currentTimeMillis()),
                                        isWithdrawal = cObj.optBoolean("isWithdrawal", false),
                                        note = cObj.optString("note", "")
                                    )
                                )
                            }
                        }
                    } else {
                        emptyList()
                    }
                    add(
                        SavingsTarget(
                            id = obj.optString("id"),
                            title = obj.optString("title"),
                            emoji = obj.optString("emoji"),
                            currentAmount = obj.optLong("currentAmount"),
                            targetAmount = obj.optLong("targetAmount"),
                            deadlineLabel = obj.optString("deadlineLabel"),
                            accentColor = Color(obj.optInt("accentColor")),
                            contributions = contributions
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun encodeNotifications(notifications: List<AppNotification>): String {
        val array = JSONArray()
        notifications.forEach { n ->
            array.put(
                JSONObject().apply {
                    put("id", n.id)
                    put("emoji", n.emoji)
                    put("title", n.title)
                    put("message", n.message)
                    put("timeLabel", n.timeLabel)
                    put("isRead", n.isRead)
                }
            )
        }
        return array.toString()
    }

    fun decodeNotifications(raw: String?): List<AppNotification> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        AppNotification(
                            id = obj.optString("id"),
                            emoji = obj.optString("emoji"),
                            title = obj.optString("title"),
                            message = obj.optString("message"),
                            timeLabel = obj.optString("timeLabel"),
                            isRead = obj.optBoolean("isRead", false)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun encodeCustomCategories(categories: List<CustomCategory>): String {
        val array = JSONArray()
        categories.forEach { c ->
            array.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("name", c.name)
                    put("emoji", c.emoji)
                    put("type", c.type.name)
                }
            )
        }
        return array.toString()
    }

    fun decodeCustomCategories(raw: String?): List<CustomCategory> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val type = runCatching {
                        TransactionType.valueOf(obj.optString("type", TransactionType.EXPENSE.name))
                    }.getOrDefault(TransactionType.EXPENSE)
                    add(
                        CustomCategory(
                            id = obj.optString("id"),
                            name = obj.optString("name"),
                            emoji = obj.optString("emoji").ifBlank { "🏷️" },
                            type = type
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}

/**
 * Penyimpanan permanen data keuangan per akun di perangkat menggunakan SharedPreferences.
 */
class FinanceRepository(private val context: Context) {
    private val appContext = context.applicationContext

    private fun prefsForUser(userEmail: String) =
        appContext.getSharedPreferences(prefsNameForUser(userEmail), Context.MODE_PRIVATE)

    private fun prefsNameForUser(accountKey: String): String {
        val key = AuthLogic.normalizeUsername(accountKey)
            .ifBlank { "default" }
            .replace(Regex("[^a-z0-9._-]"), "_")
        return "jejakrp_finance_$key"
    }

    fun loadSnapshot(userEmail: String): UserFinanceSnapshot {
        val prefs = prefsForUser(userEmail)
        return UserFinanceSnapshot(
            wallets = FinanceJsonCodec.decodeWallets(prefs.getString(KEY_WALLETS, null)),
            transactions = FinanceJsonCodec.decodeTransactions(prefs.getString(KEY_TRANSACTIONS, null)),
            targets = FinanceJsonCodec.decodeTargets(prefs.getString(KEY_TARGETS, null)),
            notifications = FinanceJsonCodec.decodeNotifications(prefs.getString(KEY_NOTIFICATIONS, null)),
            customCategories = FinanceJsonCodec.decodeCustomCategories(prefs.getString(KEY_CUSTOM_CATEGORIES, null)),
            dailyBudgetLimit = prefs.getLong(KEY_DAILY_BUDGET, 0L),
            unassignedNetBalance = prefs.getLong(KEY_UNASSIGNED_BALANCE, 0L),
            reminderEnabled = prefs.getBoolean(KEY_REMINDER_ENABLED, false)
        )
    }

    fun saveCustomCategories(userEmail: String, categories: List<CustomCategory>) {
        prefsForUser(userEmail).edit()
            .putString(KEY_CUSTOM_CATEGORIES, FinanceJsonCodec.encodeCustomCategories(categories))
            .apply()
    }

    /**
     * Mengekspor seluruh data keuangan pengguna menjadi string JSON untuk cadangan.
     */
    fun exportBackupJson(userEmail: String): String {
        val snap = loadSnapshot(userEmail)
        return JSONObject().apply {
            put("app", "JejakRp")
            put("version", 1)
            put("exportedAtMillis", System.currentTimeMillis())
            put("wallets", JSONArray(FinanceJsonCodec.encodeWallets(snap.wallets)))
            put("transactions", JSONArray(FinanceJsonCodec.encodeTransactions(snap.transactions)))
            put("targets", JSONArray(FinanceJsonCodec.encodeTargets(snap.targets)))
            put("notifications", JSONArray(FinanceJsonCodec.encodeNotifications(snap.notifications)))
            put("customCategories", JSONArray(FinanceJsonCodec.encodeCustomCategories(snap.customCategories)))
            put("dailyBudgetLimit", snap.dailyBudgetLimit)
            put("unassignedNetBalance", snap.unassignedNetBalance)
            put("reminderEnabled", snap.reminderEnabled)
        }.toString(2)
    }

    /**
     * Memulihkan data keuangan pengguna dari string JSON cadangan dan menyimpannya ke perangkat.
     */
    fun importBackupJson(userEmail: String, rawJson: String): Result<UserFinanceSnapshot> = runCatching {
        val root = JSONObject(rawJson)
        if (root.optString("app") != "JejakRp") {
            error("File cadangan bukan format JejakRp yang valid.")
        }
        val wallets = FinanceJsonCodec.decodeWallets(root.optJSONArray("wallets")?.toString())
        val transactions = FinanceJsonCodec.decodeTransactions(root.optJSONArray("transactions")?.toString())
        val targets = FinanceJsonCodec.decodeTargets(root.optJSONArray("targets")?.toString())
        val notifications = FinanceJsonCodec.decodeNotifications(root.optJSONArray("notifications")?.toString())
        val customCategories = FinanceJsonCodec.decodeCustomCategories(root.optJSONArray("customCategories")?.toString())
        val dailyBudget = root.optLong("dailyBudgetLimit", 0L)
        val unassignedBalance = root.optLong("unassignedNetBalance", 0L)
        val reminder = root.optBoolean("reminderEnabled", false)

        prefsForUser(userEmail).edit()
            .putString(KEY_WALLETS, FinanceJsonCodec.encodeWallets(wallets))
            .putString(KEY_TRANSACTIONS, FinanceJsonCodec.encodeTransactions(transactions))
            .putString(KEY_TARGETS, FinanceJsonCodec.encodeTargets(targets))
            .putString(KEY_NOTIFICATIONS, FinanceJsonCodec.encodeNotifications(notifications))
            .putString(KEY_CUSTOM_CATEGORIES, FinanceJsonCodec.encodeCustomCategories(customCategories))
            .putLong(KEY_DAILY_BUDGET, dailyBudget)
            .putLong(KEY_UNASSIGNED_BALANCE, unassignedBalance)
            .putBoolean(KEY_REMINDER_ENABLED, reminder)
            .apply()

        UserFinanceSnapshot(
            wallets = wallets,
            transactions = transactions,
            targets = targets,
            notifications = notifications,
            customCategories = customCategories,
            dailyBudgetLimit = dailyBudget,
            unassignedNetBalance = unassignedBalance,
            reminderEnabled = reminder
        )
    }

    fun saveWallets(userEmail: String, wallets: List<AccountWallet>) {
        prefsForUser(userEmail).edit()
            .putString(KEY_WALLETS, FinanceJsonCodec.encodeWallets(wallets))
            .apply()
    }

    fun saveTransactions(userEmail: String, transactions: List<Transaction>) {
        prefsForUser(userEmail).edit()
            .putString(KEY_TRANSACTIONS, FinanceJsonCodec.encodeTransactions(transactions))
            .apply()
    }

    fun saveTargets(userEmail: String, targets: List<SavingsTarget>) {
        prefsForUser(userEmail).edit()
            .putString(KEY_TARGETS, FinanceJsonCodec.encodeTargets(targets))
            .apply()
    }

    fun saveNotifications(userEmail: String, notifications: List<AppNotification>) {
        prefsForUser(userEmail).edit()
            .putString(KEY_NOTIFICATIONS, FinanceJsonCodec.encodeNotifications(notifications))
            .apply()
    }

    fun saveBalancesAndBudget(userEmail: String, dailyBudgetLimit: Long, unassignedNetBalance: Long) {
        prefsForUser(userEmail).edit()
            .putLong(KEY_DAILY_BUDGET, dailyBudgetLimit)
            .putLong(KEY_UNASSIGNED_BALANCE, unassignedNetBalance)
            .apply()
    }

    fun saveReminderEnabled(userEmail: String, enabled: Boolean) {
        prefsForUser(userEmail).edit()
            .putBoolean(KEY_REMINDER_ENABLED, enabled)
            .apply()
    }

    fun deleteUserData(userEmail: String) {
        prefsForUser(userEmail).edit().clear().apply()
    }

    private companion object {
        const val KEY_WALLETS = "wallets_json"
        const val KEY_TRANSACTIONS = "transactions_json"
        const val KEY_TARGETS = "targets_json"
        const val KEY_NOTIFICATIONS = "notifications_json"
        const val KEY_CUSTOM_CATEGORIES = "custom_categories_json"
        const val KEY_DAILY_BUDGET = "daily_budget_limit"
        const val KEY_UNASSIGNED_BALANCE = "unassigned_net_balance"
        const val KEY_REMINDER_ENABLED = "reminder_enabled"
    }
}
