package com.jejakrp.app.data.model

import androidx.compose.ui.graphics.Color

enum class TransactionType(val label: String, val emoji: String) {
    EXPENSE("Pengeluaran", "💸"),
    INCOME("Pemasukan", "💰")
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
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class SavingsTarget(
    val id: String,
    val title: String,
    val emoji: String,
    val currentAmount: Long,
    val targetAmount: Long,
    val deadlineLabel: String,
    val accentColor: Color
)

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
