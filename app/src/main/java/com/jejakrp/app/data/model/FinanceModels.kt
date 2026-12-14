package com.jejakrp.app.data.model

import androidx.compose.ui.graphics.Color

enum class TransactionType(val label: String, val emoji: String) {
    EXPENSE("Pengeluaran", "💸"),
    INCOME("Pemasukan", "💰"),
    TRANSFER("Pemindahan Saldo", "🔄")
}

data class AccountWallet(
    val id: String,
    val badgeText: String,
    val name: String,
    val typeLabel: String,
    val balance: Long,
    val containerColor: Color,
    val subtitleColor: Color,
    val hasWaveDecoration: Boolean = false
)

data class CategoryItem(
    val id: String,
    val name: String,
    val emoji: String,
    val accentColor: Color
)

data class CustomCategory(
    val id: String,
    val name: String,
    val emoji: String,
    val type: TransactionType
)

data class Transaction(
    val id: String,
    val title: String,
    val amount: Long,
    val type: TransactionType,
    val categoryId: String,
    val categoryName: String,
    val emoji: String,
    val walletName: String,
    val dateGroup: String,
    val timeLabel: String,
    val note: String = "",
    val isVerified: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val targetId: String? = null,
    val targetContributionId: String? = null,
    val destinationWalletName: String? = null
)

data class TargetContribution(
    val id: String,
    val amount: Long,
    val sourceWalletName: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val isWithdrawal: Boolean = false,
    val note: String = ""
)

data class SavingsTarget(
    val id: String,
    val title: String,
    val emoji: String,
    val currentAmount: Long,
    val targetAmount: Long,
    val deadlineLabel: String,
    val accentColor: Color,
    val contributions: List<TargetContribution> = emptyList()
)

fun calculateRefundableByWallet(
    target: SavingsTarget,
    existingWalletNames: Set<String>
): Map<String, Long> {
    if (target.currentAmount <= 0L) return emptyMap()
    val netByWallet = linkedMapOf<String, Long>()
    target.contributions.forEach { entry ->
        val walletName = entry.sourceWalletName
        if (!walletName.isNullOrBlank()) {
            val delta = if (entry.isWithdrawal) -entry.amount else entry.amount
            netByWallet[walletName] = (netByWallet[walletName] ?: 0L) + delta
        }
    }
    var remainingInTarget = target.currentAmount
    val refunds = linkedMapOf<String, Long>()
    netByWallet.forEach { (walletName, netAmount) ->
        if (netAmount > 0L && walletName in existingWalletNames && remainingInTarget > 0L) {
            val refund = minOf(netAmount, remainingInTarget)
            refunds[walletName] = refund
            remainingInTarget -= refund
        }
    }
    return refunds
}

sealed interface TransactionEditBalanceResult {
    data class Valid(val balanceDeltas: Map<String, Long>) : TransactionEditBalanceResult
    data class Invalid(val message: String) : TransactionEditBalanceResult
}

/**
 * Menghitung perubahan saldo per kantong saat mengubah transaksi agar tidak terjadi
 * pemotongan saldo ke nol di tengah langkah sebelum nominal baru diterapkan.
 */
fun computeTransactionEditBalanceDeltas(
    oldTx: Transaction,
    newTx: Transaction,
    walletBalances: Map<String, Long>
): TransactionEditBalanceResult {
    val oldBal = walletBalances[oldTx.walletName]
    val newBal = walletBalances[newTx.walletName]
    val revertDelta = if (oldTx.type == TransactionType.INCOME) -oldTx.amount else oldTx.amount
    val applyDelta = if (newTx.type == TransactionType.INCOME) newTx.amount else -newTx.amount

    if (oldTx.walletName == newTx.walletName) {
        if (oldBal == null) {
            return if (oldTx.amount != newTx.amount || oldTx.type != newTx.type) {
                TransactionEditBalanceResult.Invalid(
                    "Kantong \"${oldTx.walletName}\" sudah dihapus sehingga nominal/jenis transaksi tidak dapat diubah."
                )
            } else {
                TransactionEditBalanceResult.Valid(emptyMap())
            }
        }
        val netDelta = revertDelta + applyDelta
        if (oldBal + netDelta < 0L) {
            return TransactionEditBalanceResult.Invalid(
                "Saldo kantong \"${newTx.walletName}\" tidak mencukupi untuk perubahan transaksi ini."
            )
        }
        return TransactionEditBalanceResult.Valid(
            if (netDelta == 0L) emptyMap() else mapOf(newTx.walletName to netDelta)
        )
    }

    if (oldBal == null) {
        return TransactionEditBalanceResult.Invalid(
            "Kantong asal \"${oldTx.walletName}\" sudah dihapus sehingga transaksi tidak dapat dipindahkan."
        )
    }
    if (newBal == null) {
        return TransactionEditBalanceResult.Invalid(
            "Kantong tujuan \"${newTx.walletName}\" tidak ditemukan."
        )
    }
    if (oldBal + revertDelta < 0L) {
        return TransactionEditBalanceResult.Invalid(
            "Tidak dapat mengubah transaksi karena saldo di \"${oldTx.walletName}\" sudah terpakai sebagian."
        )
    }
    if (newBal + applyDelta < 0L) {
        return TransactionEditBalanceResult.Invalid(
            "Saldo kantong \"${newTx.walletName}\" tidak mencukupi."
        )
    }
    return TransactionEditBalanceResult.Valid(
        mapOf(
            oldTx.walletName to revertDelta,
            newTx.walletName to applyDelta
        )
    )
}

data class AppNotification(
    val id: String,
    val emoji: String,
    val title: String,
    val message: String,
    val timeLabel: String,
    val isRead: Boolean = false
)

data class WeeklyTrendPoint(
    val label: String,
    val incomeAmount: Long,
    val expenseAmount: Long
)

data class TopCategorySpend(
    val name: String,
    val emoji: String,
    val amount: Long,
    val percentage: Int,
    val barColor: Color
)
