package com.jejakrp.app.data.model

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FinanceModelsTest {

    @Test
    fun calculateRefundableByWallet_respectsWithdrawalsAndRemainingTargetAmount() {
        val target = SavingsTarget(
            id = "tg-1",
            title = "Dana Darurat",
            emoji = "🚨",
            currentAmount = 60_000L,
            targetAmount = 200_000L,
            deadlineLabel = "14 Jun 2027",
            accentColor = Color.Blue,
            contributions = listOf(
                TargetContribution(
                    id = "c-3",
                    amount = 20_000L,
                    sourceWalletName = null,
                    isWithdrawal = true,
                    note = "Keperluan mendadak"
                ),
                TargetContribution(
                    id = "c-2",
                    amount = 20_000L,
                    sourceWalletName = "jajan",
                    isWithdrawal = true
                ),
                TargetContribution(
                    id = "c-1",
                    amount = 100_000L,
                    sourceWalletName = "jajan",
                    isWithdrawal = false
                )
            )
        )

        val refunds = calculateRefundableByWallet(target, setOf("jajan", "skincare"))
        assertEquals(mapOf("jajan" to 60_000L), refunds)
    }

    @Test
    fun calculateRefundableByWallet_skipsDeletedWalletsAndReturnsEmptyWhenZero() {
        val target = SavingsTarget(
            id = "tg-2",
            title = "Liburan",
            emoji = "✈️",
            currentAmount = 0L,
            targetAmount = 100_000L,
            deadlineLabel = "14 Jun 2027",
            accentColor = Color.Cyan,
            contributions = listOf(
                TargetContribution(id = "c-1", amount = 50_000L, sourceWalletName = "dompet_lama")
            )
        )

        assertEquals(emptyMap<String, Long>(), calculateRefundableByWallet(target, setOf("jajan")))
    }

    private fun sampleTx(
        id: String = "tx-1",
        amount: Long,
        type: TransactionType,
        walletName: String = "neli"
    ) = Transaction(
        id = id,
        title = "Sample",
        amount = amount,
        type = type,
        categoryId = "cat",
        categoryName = "Kategori",
        emoji = "💰",
        walletName = walletName,
        dateGroup = "Hari Ini",
        timeLabel = "10:00"
    )

    @Test
    fun computeTransactionEditBalanceDeltas_reducingIncomeAfterExpensePreservesRemainingBalance() {
        // Dompet neli: +100.000 lalu -50.000 => sisa 50.000.
        // Edit pemasukan 100.000 -> 60.000 harus menyisakan 10.000 (delta -40.000), bukan 60.000.
        val oldTx = sampleTx(amount = 100_000L, type = TransactionType.INCOME, walletName = "neli")
        val newTx = oldTx.copy(amount = 60_000L)
        val result = computeTransactionEditBalanceDeltas(
            oldTx = oldTx,
            newTx = newTx,
            walletBalances = mapOf("neli" to 50_000L)
        )

        assertTrue(result is TransactionEditBalanceResult.Valid)
        val valid = result as TransactionEditBalanceResult.Valid
        assertEquals(mapOf("neli" to -40_000L), valid.balanceDeltas)
        assertEquals(10_000L, 50_000L + (valid.balanceDeltas["neli"] ?: 0L))
    }

    @Test
    fun computeTransactionEditBalanceDeltas_allowsNegativeResultingBalance() {
        val oldTx = sampleTx(amount = 100_000L, type = TransactionType.INCOME, walletName = "neli")
        val newTx = oldTx.copy(amount = 40_000L)
        val result = computeTransactionEditBalanceDeltas(
            oldTx = oldTx,
            newTx = newTx,
            walletBalances = mapOf("neli" to 50_000L)
        )

        assertTrue(result is TransactionEditBalanceResult.Valid)
        val valid = result as TransactionEditBalanceResult.Valid
        assertEquals(mapOf("neli" to -60_000L), valid.balanceDeltas)
        assertEquals(-10_000L, 50_000L + (valid.balanceDeltas["neli"] ?: 0L))
    }

    @Test
    fun computeTransactionEditBalanceDeltas_handlesCrossWalletMoveAndDeletedSourceWallet() {
        val oldTx = sampleTx(amount = 30_000L, type = TransactionType.EXPENSE, walletName = "jajan")
        val movedTx = oldTx.copy(walletName = "neli", amount = 20_000L)

        val moveResult = computeTransactionEditBalanceDeltas(
            oldTx = oldTx,
            newTx = movedTx,
            walletBalances = mapOf("jajan" to 10_000L, "neli" to 50_000L)
        )
        assertTrue(moveResult is TransactionEditBalanceResult.Valid)
        assertEquals(
            mapOf("jajan" to 30_000L, "neli" to -20_000L),
            (moveResult as TransactionEditBalanceResult.Valid).balanceDeltas
        )

        val deletedSourceResult = computeTransactionEditBalanceDeltas(
            oldTx = oldTx.copy(walletName = "terhapus"),
            newTx = movedTx,
            walletBalances = mapOf("neli" to 50_000L)
        )
        assertTrue(deletedSourceResult is TransactionEditBalanceResult.Invalid)
    }
}
