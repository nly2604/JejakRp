package com.jejakrp.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jejakrp.app.data.model.Transaction
import com.jejakrp.app.data.model.TransactionType
import com.jejakrp.app.ui.components.JejakRpCard
import com.jejakrp.app.ui.components.JejakRpChip
import com.jejakrp.app.ui.components.JejakRpTextField
import com.jejakrp.app.ui.components.TransactionRow
import com.jejakrp.app.ui.theme.ErrorCoral
import com.jejakrp.app.ui.theme.ErrorRed
import com.jejakrp.app.ui.theme.InkBlack
import com.jejakrp.app.ui.theme.InkVariant
import com.jejakrp.app.ui.theme.OnErrorCoral
import com.jejakrp.app.ui.theme.OnPrimaryPinkDark
import com.jejakrp.app.ui.theme.OnSecondarySky
import com.jejakrp.app.ui.theme.OutlineMuted
import com.jejakrp.app.ui.theme.OutlineVariant
import com.jejakrp.app.ui.theme.PastelLavender
import com.jejakrp.app.ui.theme.PrimaryPinkLight
import com.jejakrp.app.ui.theme.PrimaryPlum
import com.jejakrp.app.ui.theme.SecondarySky
import com.jejakrp.app.ui.theme.SecondarySkyLight
import com.jejakrp.app.ui.theme.SecondaryTeal
import com.jejakrp.app.ui.theme.SurfaceWhite
import com.jejakrp.app.ui.theme.isBoldUiStyle
import com.jejakrp.app.ui.util.DateTimeUtils
import com.jejakrp.app.ui.util.formatRupiah
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class TransactionFilter {
    ALL,
    INCOME,
    EXPENSE,
    TRANSFER
}

@Composable
fun TransactionsScreen(
    transactions: List<Transaction>,
    onEditTransaction: (Transaction) -> Unit,
    onDeleteTransaction: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val monthFormatter = remember {
        SimpleDateFormat("MMMM yyyy", Locale.forLanguageTag("id-ID"))
    }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(TransactionFilter.ALL) }
    var selectedMonth by remember { mutableStateOf("Semua Bulan") }
    var selectedCategoryFilter by remember { mutableStateOf<String?>(null) }

    var showMonthDialog by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var deletingTransaction by remember { mutableStateOf<Transaction?>(null) }

    val availableCategories = remember(transactions) {
        transactions.map { it.categoryName }.distinct()
    }
    val availableMonths = remember(transactions) {
        listOf("Semua Bulan") + transactions
            .sortedByDescending { it.createdAtMillis }
            .map { monthFormatter.format(Date(it.createdAtMillis)) }
            .distinct()
    }
    if (selectedMonth !in availableMonths) {
        selectedMonth = "Semua Bulan"
    }

    val filteredTransactions = remember(
        transactions,
        searchQuery,
        selectedFilter,
        selectedCategoryFilter,
        selectedMonth
    ) {
        transactions.filter { tx ->
            val matchesFilter = when (selectedFilter) {
                TransactionFilter.ALL -> true
                TransactionFilter.INCOME -> tx.type == TransactionType.INCOME
                TransactionFilter.EXPENSE -> tx.type == TransactionType.EXPENSE
                TransactionFilter.TRANSFER -> tx.type == TransactionType.TRANSFER
            }
            val matchesCategory = selectedCategoryFilter == null || tx.categoryName == selectedCategoryFilter
            val matchesMonth = selectedMonth == "Semua Bulan" ||
                monthFormatter.format(Date(tx.createdAtMillis)).equals(selectedMonth, ignoreCase = true)
            val matchesSearch = searchQuery.isBlank() ||
                tx.title.contains(searchQuery, ignoreCase = true) ||
                tx.categoryName.contains(searchQuery, ignoreCase = true) ||
                tx.walletName.contains(searchQuery, ignoreCase = true) ||
                tx.destinationWalletName.orEmpty().contains(searchQuery, ignoreCase = true) ||
                tx.note.contains(searchQuery, ignoreCase = true)
            matchesFilter && matchesCategory && matchesMonth && matchesSearch
        }.sortedByDescending { it.createdAtMillis }
    }

    val groupedTransactions = remember(filteredTransactions) {
        filteredTransactions.groupBy { DateTimeUtils.formatRelativeDateLabel(it.createdAtMillis) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header + Badge Jumlah
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Daftar Transaksi 💳",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkBlack,
                    modifier = Modifier.weight(1f)
                )
                JejakRpChip(
                    label = "• ${filteredTransactions.size} TRANSAKSI",
                    selected = true,
                    selectedColor = PrimaryPinkLight,
                    selectedTextColor = OnPrimaryPinkDark,
                    shadowOffset = 2.dp
                )
            }
        }

        // Search Bar
        item {
            JejakRpTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = "Cari transaksi...",
                shadowOffset = 3.dp,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Cari",
                        tint = OutlineMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
        }

        // Horizontal Filter Pills
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    JejakRpChip(
                        label = "Semua",
                        selected = selectedFilter == TransactionFilter.ALL,
                        onClick = { selectedFilter = TransactionFilter.ALL },
                        selectedColor = InkBlack,
                        selectedTextColor = SurfaceWhite,
                        unselectedColor = SurfaceWhite,
                        unselectedTextColor = InkBlack
                    )
                }
                item {
                    JejakRpChip(
                        label = "Masuk 💰",
                        selected = selectedFilter == TransactionFilter.INCOME,
                        onClick = { selectedFilter = TransactionFilter.INCOME },
                        selectedColor = InkBlack,
                        selectedTextColor = SurfaceWhite,
                        unselectedColor = SecondarySky,
                        unselectedTextColor = OnSecondarySky
                    )
                }
                item {
                    JejakRpChip(
                        label = "Keluar 💸",
                        selected = selectedFilter == TransactionFilter.EXPENSE,
                        onClick = { selectedFilter = TransactionFilter.EXPENSE },
                        selectedColor = InkBlack,
                        selectedTextColor = SurfaceWhite,
                        unselectedColor = ErrorCoral,
                        unselectedTextColor = OnErrorCoral
                    )
                }
                item {
                    JejakRpChip(
                        label = "Pindah Saldo 🔄",
                        selected = selectedFilter == TransactionFilter.TRANSFER,
                        onClick = { selectedFilter = TransactionFilter.TRANSFER },
                        selectedColor = InkBlack,
                        selectedTextColor = SurfaceWhite,
                        unselectedColor = PastelLavender,
                        unselectedTextColor = InkBlack
                    )
                }
                item {
                    JejakRpChip(
                        label = "$selectedMonth 📅",
                        selected = false,
                        onClick = { showMonthDialog = true },
                        unselectedColor = PrimaryPinkLight,
                        unselectedTextColor = OnPrimaryPinkDark
                    )
                }
                item {
                    JejakRpChip(
                        label = selectedCategoryFilter ?: "Kategori 🏷️",
                        selected = selectedCategoryFilter != null,
                        onClick = { showCategoryDialog = true },
                        selectedColor = InkBlack,
                        selectedTextColor = SurfaceWhite,
                        unselectedColor = SurfaceWhite,
                        unselectedTextColor = InkBlack
                    )
                }
            }
        }

        if (groupedTransactions.isEmpty()) {
            item {
                JejakRpCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Text(
                        text = "Tidak ada transaksi yang sesuai filter.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkVariant
                    )
                }
            }
        } else {
            groupedTransactions.forEach { (dateLabel, itemsInGroup) ->
                val dayOut = itemsInGroup
                    .filter { it.type == TransactionType.EXPENSE }
                    .sumOf { it.amount }
                val dayIn = itemsInGroup
                    .filter { it.type == TransactionType.INCOME }
                    .sumOf { it.amount }

                item(key = "header-$dateLabel") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .background(
                                            if (dateLabel.startsWith("Hari Ini")) PrimaryPlum else OutlineMuted,
                                            CircleShape
                                        )
                                )
                                Text(
                                    text = dateLabel,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkBlack
                                )
                            }

                            val isBold = isBoldUiStyle()
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SurfaceWhite,
                                border = BorderStroke(
                                    width = if (isBold) 1.5.dp else 1.dp,
                                    color = if (isBold) InkBlack else OutlineVariant.copy(alpha = 0.85f)
                                )
                            ) {
                                Text(
                                    text = "${itemsInGroup.size} Transaksi",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PrimaryPlum,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Keluar: ${formatRupiah(dayOut)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ErrorRed
                            )
                            Text(text = "•", style = MaterialTheme.typography.bodySmall, color = OutlineMuted)
                            Text(
                                text = "Masuk: ${formatRupiah(dayIn)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryTeal
                            )
                        }
                    }
                }

                items(itemsInGroup, key = { it.id }) { transaction ->
                    TransactionRow(
                        transaction = transaction,
                        compactMode = false,
                        onEditClick = if (transaction.type == TransactionType.TRANSFER) null else ({ onEditTransaction(transaction) }),
                        onDeleteClick = { deletingTransaction = transaction }
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showMonthDialog) {
        AlertDialog(
            onDismissRequest = { showMonthDialog = false },
            containerColor = SurfaceWhite,
            title = { Text("Pilih Bulan", style = MaterialTheme.typography.titleMedium, color = InkBlack) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    availableMonths.forEach { month ->
                        JejakRpCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = if (month == selectedMonth) PrimaryPinkLight else SurfaceWhite,
                            shadowOffset = 2.dp,
                            contentPadding = PaddingValues(12.dp),
                            onClick = {
                                selectedMonth = month
                                showMonthDialog = false
                                onShowMessage("Menampilkan periode $month")
                            }
                        ) {
                            Text(month, style = MaterialTheme.typography.titleSmall, color = InkBlack)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMonthDialog = false }) { Text("Tutup", color = PrimaryPlum) }
            }
        )
    }

    if (showCategoryDialog) {
        AlertDialog(
            onDismissRequest = { showCategoryDialog = false },
            containerColor = SurfaceWhite,
            title = { Text("Filter Kategori", style = MaterialTheme.typography.titleMedium, color = InkBlack) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    JejakRpCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = if (selectedCategoryFilter == null) PrimaryPinkLight else SurfaceWhite,
                        shadowOffset = 2.dp,
                        contentPadding = PaddingValues(12.dp),
                        onClick = {
                            selectedCategoryFilter = null
                            showCategoryDialog = false
                        }
                    ) {
                        Text("Semua Kategori", style = MaterialTheme.typography.titleSmall, color = InkBlack)
                    }
                    availableCategories.forEach { cat ->
                        JejakRpCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = if (selectedCategoryFilter == cat) PrimaryPinkLight else SurfaceWhite,
                            shadowOffset = 2.dp,
                            contentPadding = PaddingValues(12.dp),
                            onClick = {
                                selectedCategoryFilter = cat
                                showCategoryDialog = false
                            }
                        ) {
                            Text(cat, style = MaterialTheme.typography.titleSmall, color = InkBlack)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCategoryDialog = false }) { Text("Tutup", color = PrimaryPlum) }
            }
        )
    }

    deletingTransaction?.let { tx ->
        AlertDialog(
            onDismissRequest = { deletingTransaction = null },
            containerColor = SurfaceWhite,
            title = {
                Text("Hapus Transaksi?", style = MaterialTheme.typography.titleMedium, color = InkBlack)
            },
            text = {
                Text(
                    text = when {
                        tx.type == TransactionType.TRANSFER && tx.targetId != null && !tx.destinationWalletName.isNullOrBlank() ->
                            "Penarikan tabungan \"${tx.title}\" (${formatRupiah(tx.amount)}) akan dibatalkan, saldo \"${tx.destinationWalletName}\" dan jumlah terkumpul di target terkait akan disesuaikan kembali."
                        tx.type == TransactionType.TRANSFER && !tx.destinationWalletName.isNullOrBlank() ->
                            "Pemindahan saldo \"${tx.title}\" (${formatRupiah(tx.amount)}) akan dibatalkan dan saldo \"${tx.walletName}\" serta \"${tx.destinationWalletName}\" akan disesuaikan kembali."
                        tx.type == TransactionType.TRANSFER ->
                            "Pemindahan saldo \"${tx.title}\" (${formatRupiah(tx.amount)}) akan dihapus, saldo kantong dan jumlah terkumpul di target terkait akan disesuaikan kembali."
                        else ->
                            "Transaksi \"${tx.title}\" (${formatRupiah(tx.amount)}) akan dihapus dan saldo kantong terkait akan disesuaikan kembali."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = InkVariant
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteTransaction(tx.id)
                    deletingTransaction = null
                }) {
                    Text("Hapus", color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingTransaction = null }) {
                    Text("Batal", color = InkVariant)
                }
            }
        )
    }
}
