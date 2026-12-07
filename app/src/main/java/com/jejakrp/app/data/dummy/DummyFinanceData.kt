package com.jejakrp.app.data.dummy

import com.jejakrp.app.data.model.AccountWallet
import com.jejakrp.app.data.model.AppNotification
import com.jejakrp.app.data.model.CategoryItem
import com.jejakrp.app.data.model.InsightPoint
import com.jejakrp.app.data.model.SampleReceiptTemplate
import com.jejakrp.app.data.model.SavingsTarget
import com.jejakrp.app.data.model.ScannedReceiptItem
import com.jejakrp.app.data.model.TopCategorySpend
import com.jejakrp.app.data.model.Transaction
import com.jejakrp.app.data.model.TransactionType
import com.jejakrp.app.data.model.WeeklyTrendPoint
import com.jejakrp.app.ui.theme.ErrorCoral
import com.jejakrp.app.ui.theme.OnPrimaryPinkDark
import com.jejakrp.app.ui.theme.OnSecondarySky
import com.jejakrp.app.ui.theme.OnTertiarySage
import com.jejakrp.app.ui.theme.OutlineVariant
import com.jejakrp.app.ui.theme.PrimaryPink
import com.jejakrp.app.ui.theme.PrimaryPinkDim
import com.jejakrp.app.ui.theme.PrimaryPinkLight
import com.jejakrp.app.ui.theme.PrimaryPinkVariant
import com.jejakrp.app.ui.theme.SecondarySky
import com.jejakrp.app.ui.theme.SecondarySkyLight
import com.jejakrp.app.ui.theme.TertiarySageContainer
import com.jejakrp.app.ui.theme.TertiarySageLight

/**
 * Data dummy sementara untuk UI JejakRp.
 *
 * TODO: Ganti seluruh sumber data statis di bawah ini dengan Room Database / Repository / API.
 */
object DummyFinanceData {

    // TODO: Ambil nama, email, dan badge pengguna dari sesi login / database profil
    const val userName = "Teman"
    const val userEmail = "user@jejakrp.id"
    const val userBadge = "Pengguna Baru"

    // Aplikasi baru diinstal mulai dalam keadaan kosong (tidak terhubung ke bank manapun)
    // TODO: Integrasikan daftar kantong keuangan lokal dari Room Database
    val wallets: List<AccountWallet> = emptyList()

    val walletColorOptions = listOf(
        Triple("Biru Langit", SecondarySky, OnSecondarySky),
        Triple("Pink Pastel", PrimaryPinkLight, PrimaryPinkVariant),
        Triple("Pink Cerah", PrimaryPink, OnPrimaryPinkDark),
        Triple("Sage", TertiarySageLight, OnTertiarySage),
        Triple("Biru Lembut", SecondarySkyLight, OnSecondarySky)
    )

    // TODO: Muat kategori transaksi dari konfigurasi aplikasi atau tabel lokal
    val expenseCategories = listOf(
        CategoryItem("food", "Makan", "🍔", PrimaryPinkLight),
        CategoryItem("shopping", "Belanja", "🛒", SecondarySkyLight),
        CategoryItem("transport", "Transport", "🛵", ErrorCoral),
        CategoryItem("entertainment", "Hiburan", "🎮", TertiarySageLight),
        CategoryItem("bills", "Tagihan", "⚡", PrimaryPinkLight),
        CategoryItem("sport", "Olahraga", "🏃", SecondarySkyLight),
        CategoryItem("donation", "Donasi", "🤲", TertiarySageLight),
        CategoryItem("other", "Lainnya", "➕", PrimaryPinkLight)
    )

    val incomeCategories = listOf(
        CategoryItem("salary", "Gaji", "💵", SecondarySkyLight),
        CategoryItem("project", "Proyek", "💻", PrimaryPinkLight),
        CategoryItem("other_in", "Lainnya", "💰", TertiarySageLight)
    )

    // TODO: Ambil transaksi langsung dari database lokal (Room)
    val initialTransactions: List<Transaction> = emptyList()

    // TODO: Ganti daftar struk simulasi dengan hasil kamera + OCR ML Kit
    val sampleReceipts = listOf(
        SampleReceiptTemplate(
            id = "rec-1",
            merchantName = "Superindo Express",
            dateLabel = "24 Mei 2025",
            items = listOf(
                ScannedReceiptItem("sr-1", "Belanja Harian Superindo", 45_000L, "shopping", "Belanja", "🛒"),
                ScannedReceiptItem("sr-2", "Roti & Susu Segar", 20_000L, "food", "Makan", "🍔")
            )
        ),
        SampleReceiptTemplate(
            id = "rec-2",
            merchantName = "Kopi Kenangan",
            dateLabel = "24 Mei 2025",
            items = listOf(
                ScannedReceiptItem("sr-3", "Kopi Kenangan Mantan (L)", 28_000L, "food", "Makan", "🍔"),
                ScannedReceiptItem("sr-4", "Croissant Mentega", 22_000L, "food", "Makan", "🍔")
            )
        ),
        SampleReceiptTemplate(
            id = "rec-3",
            merchantName = "Alfamart",
            dateLabel = "24 Mei 2025",
            items = listOf(
                ScannedReceiptItem("sr-5", "Token Listrik PLN", 52_500L, "bills", "Tagihan", "⚡"),
                ScannedReceiptItem("sr-6", "Air Mineral & Snack", 30_000L, "shopping", "Belanja", "🛒")
            )
        )
    )

    val dummyScannedReceipt = sampleReceipts.first().items

    // TODO: Simpan & ambil target tabungan pengguna dari database lokal
    val initialTargets: List<SavingsTarget> = emptyList()

    // TODO: Ambil riwayat notifikasi dari push notification / event lokal
    val initialNotifications: List<AppNotification> = emptyList()

    // TODO: Hitung tren mingguan dari transaksi aktual
    val weeklyTrends = listOf(
        WeeklyTrendPoint("W1", 3_900_000L, 1_850_000L),
        WeeklyTrendPoint("W2", 2_600_000L, 1_400_000L),
        WeeklyTrendPoint("W3", 1_750_000L, 3_000_000L),
        WeeklyTrendPoint("W4", 3_450_000L, 2_300_000L)
    )

    // TODO: Hitung top 5 pengeluaran dari riwayat transaksi pengguna
    val topSpendingCategories = listOf(
        TopCategorySpend("Makanan & Minuman", "🍜", 2_091_000L, 42, PrimaryPink),
        TopCategorySpend("Belanja Bulanan", "🛒", 1_245_000L, 25, SecondarySky),
        TopCategorySpend("Transportasi", "🛵", 747_000L, 15, PrimaryPinkDim),
        TopCategorySpend("Hiburan & Langganan", "🎬", 498_000L, 10, TertiarySageContainer),
        TopCategorySpend("Tagihan Rumah", "⚡", 399_000L, 8, OutlineVariant)
    )

    // TODO: Ganti insight statis dengan ringkasan harian dari transaksi lokal
    val reportInsights = listOf(
        InsightPoint("🎯", "Jaga pengeluaran di bawah batas harian"),
        InsightPoint("💡", "Catat setiap pengeluaran kecil harian"),
        InsightPoint("🚀", "Sisihkan selisih harian ke tabungan")
    )
}
