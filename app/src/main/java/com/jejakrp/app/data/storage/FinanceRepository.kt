package com.jejakrp.app.data.storage

import android.content.Context
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.jejakrp.app.data.auth.AuthLogic
import com.jejakrp.app.data.model.AccountWallet
import com.jejakrp.app.data.model.AppNotification
import com.jejakrp.app.data.model.SavingsTarget
import com.jejakrp.app.data.model.Transaction
import com.jejakrp.app.data.model.TransactionType
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class UserFinanceSnapshot(
    val wallets: List<AccountWallet> = emptyList(),
    val transactions: List<Transaction> = emptyList(),
    val targets: List<SavingsTarget> = emptyList(),
    val notifications: List<AppNotification> = emptyList(),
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
                    put("hasReceipt", tx.hasReceipt)
                    if (tx.receiptImagePath != null) {
                        put("receiptImagePath", tx.receiptImagePath)
                    }
                    put("createdAtMillis", tx.createdAtMillis)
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
                            hasReceipt = obj.optBoolean("hasReceipt", false),
                            receiptImagePath = obj.optString("receiptImagePath", "").takeIf { it.isNotBlank() },
                            createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis())
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun encodeTargets(targets: List<SavingsTarget>): String {
        val array = JSONArray()
        targets.forEach { t ->
            array.put(
                JSONObject().apply {
                    put("id", t.id)
                    put("title", t.title)
                    put("emoji", t.emoji)
                    put("currentAmount", t.currentAmount)
                    put("targetAmount", t.targetAmount)
                    put("deadlineLabel", t.deadlineLabel)
                    put("accentColor", t.accentColor.toArgb())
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
                    add(
                        SavingsTarget(
                            id = obj.optString("id"),
                            title = obj.optString("title"),
                            emoji = obj.optString("emoji"),
                            currentAmount = obj.optLong("currentAmount"),
                            targetAmount = obj.optLong("targetAmount"),
                            deadlineLabel = obj.optString("deadlineLabel"),
                            accentColor = Color(obj.optInt("accentColor"))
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
}

/**
 * Penyimpanan permanen data keuangan per akun di perangkat menggunakan SharedPreferences + internal storage untuk foto struk.
 */
class FinanceRepository(private val context: Context) {
    private val appContext = context.applicationContext

    private fun prefsForUser(userEmail: String) =
        appContext.getSharedPreferences(prefsNameForUser(userEmail), Context.MODE_PRIVATE)

    private fun prefsNameForUser(userEmail: String): String {
        val key = AuthLogic.normalizeEmail(userEmail)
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
            dailyBudgetLimit = prefs.getLong(KEY_DAILY_BUDGET, 0L),
            unassignedNetBalance = prefs.getLong(KEY_UNASSIGNED_BALANCE, 0L),
            reminderEnabled = prefs.getBoolean(KEY_REMINDER_ENABLED, false)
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

    /**
     * Menyalin foto struk sementara ke direktori internal permanen agar tidak hilang saat cache dibersihkan.
     */
    fun persistReceiptImage(sourceUriString: String?): String? {
        if (sourceUriString.isNullOrBlank()) return null
        val receiptsDir = File(appContext.filesDir, "receipts").apply { mkdirs() }

        // Jika sudah berada di folder permanen receipts/, langsung pakai
        val parsedUri = runCatching { Uri.parse(sourceUriString) }.getOrNull()
        val existingPath = if (parsedUri?.scheme == "file") parsedUri.path else sourceUriString
        if (existingPath != null && existingPath.startsWith(receiptsDir.absolutePath) && File(existingPath).exists()) {
            return existingPath
        }

        val destFile = File(receiptsDir, "receipt_${System.currentTimeMillis()}.jpg")
        return runCatching {
            val copied = when {
                parsedUri?.scheme == "content" || parsedUri?.scheme == "file" -> {
                    appContext.contentResolver.openInputStream(parsedUri)?.use { input ->
                        destFile.outputStream().use { output -> input.copyTo(output) }
                        true
                    } ?: false
                }
                else -> {
                    val srcFile = File(sourceUriString)
                    if (srcFile.exists()) {
                        srcFile.copyTo(destFile, overwrite = true)
                        true
                    } else {
                        false
                    }
                }
            }
            if (copied && destFile.exists() && destFile.length() > 0L) destFile.absolutePath else null
        }.getOrNull()
    }

    private companion object {
        const val KEY_WALLETS = "wallets_json"
        const val KEY_TRANSACTIONS = "transactions_json"
        const val KEY_TARGETS = "targets_json"
        const val KEY_NOTIFICATIONS = "notifications_json"
        const val KEY_DAILY_BUDGET = "daily_budget_limit"
        const val KEY_UNASSIGNED_BALANCE = "unassigned_net_balance"
        const val KEY_REMINDER_ENABLED = "reminder_enabled"
    }
}
