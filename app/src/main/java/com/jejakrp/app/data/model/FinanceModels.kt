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
    val hasReceipt: Boolean = false,
    val receiptImagePath: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class ScannedReceiptItem(
    val id: String,
    val name: String,
    val amount: Long,
    val categoryId: String,
    val categoryName: String,
    val emoji: String
)

data class SampleReceiptTemplate(
    val id: String,
    val merchantName: String,
    val dateLabel: String,
    val items: List<ScannedReceiptItem>
)

data class ReceiptScanResult(
    val merchantName: String,
    val detectedTotal: Long,
    val items: List<ScannedReceiptItem>,
    val rawText: String,
    val imageUriString: String? = null,
    val isFromRealOcr: Boolean = true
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

data class InsightPoint(
    val emoji: String,
    val text: String
)
