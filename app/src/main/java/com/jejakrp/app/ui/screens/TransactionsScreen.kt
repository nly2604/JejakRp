package com.jejakrp.app.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.jejakrp.app.ui.theme.PrimaryPinkLight
import com.jejakrp.app.ui.theme.PrimaryPlum
import com.jejakrp.app.ui.theme.SecondarySky
import com.jejakrp.app.ui.theme.SecondarySkyLight
import com.jejakrp.app.ui.theme.SecondaryTeal
import com.jejakrp.app.ui.theme.SurfaceWhite
import com.jejakrp.app.ui.util.formatRupiah
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class TransactionFilter {
    ALL,
    INCOME,
    EXPENSE
}

@Composable
fun TransactionsScreen(
    transactions: List<Transaction>,
    onEditTransaction: (Transaction) -> Unit,
    onDeleteTransaction: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val monthFormatter = remember {
        SimpleDateFormat("MMMM yyyy", Locale.forLanguageTag("id-ID"))
    }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(TransactionFilter.ALL) }
    var selectedMonth by remember { mutableStateOf("Semua Bulan") }
    var selectedCategoryFilter by remember { mutableStateOf<String?>(null) }

    var showMonthDialog by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var receiptPreviewTx by remember { mutableStateOf<Transaction?>(null) }

    val availableCategories = remember(transactions) {
        transactions.map { it.categoryName }.distinct()
    }
    val availableMonths = remember(transactions) {
        listOf("Semua Bulan") + transactions
            .map { monthFormatter.format(Date(it.createdAtMillis)) }
            .distinct()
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
            }
            val matchesCategory = selectedCategoryFilter == null || tx.categoryName == selectedCategoryFilter
            val matchesMonth = selectedMonth == "Semua Bulan" ||
                monthFormatter.format(Date(tx.createdAtMillis)).equals(selectedMonth, ignoreCase = true)
            val matchesSearch = searchQuery.isBlank() ||
                tx.title.contains(searchQuery, ignoreCase = true) ||
                tx.categoryName.contains(searchQuery, ignoreCase = true) ||
                tx.walletName.contains(searchQuery, ignoreCase = true) ||
                tx.note.contains(searchQuery, ignoreCase = true)
            matchesFilter && matchesCategory && matchesMonth && matchesSearch
        }
    }

    val groupedTransactions = remember(filteredTransactions) {
        filteredTransactions.groupBy { it.dateGroup }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header + Badge Bulanan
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

        // Export Banner Card
        item {
            JejakRpCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = PrimaryPinkLight,
                shadowOffset = 3.dp,
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(modifier = Modifier.padding(end = 2.dp, bottom = 2.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .offset(x = 2.dp, y = 2.dp)
                                    .background(InkBlack, RoundedCornerShape(10.dp))
                            )
                            Surface(
                                modifier = Modifier.size(36.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = SurfaceWhite,
                                border = BorderStroke(1.5.dp, InkBlack)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = "📥", fontSize = 18.sp)
                                }
                            }
                        }
                        Text(
                            text = "Export Laporan",
                            style = MaterialTheme.typography.labelLarge,
                            color = OnPrimaryPinkDark
                        )
                    }

                    JejakRpChip(
                        label = "Download",
                        onClick = { showExportDialog = true },
                        unselectedColor = SurfaceWhite,
                        unselectedTextColor = InkBlack,
                        shadowOffset = 2.dp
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

                            Box(modifier = Modifier.padding(end = 1.dp, bottom = 1.dp)) {
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .offset(x = 1.dp, y = 1.dp)
                                        .background(InkBlack, RoundedCornerShape(6.dp))
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = SurfaceWhite,
                                    border = BorderStroke(1.5.dp, InkBlack)
                                ) {
                                    Text(
                                        text = "${itemsInGroup.size} Pos",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkBlack,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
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
                        onEditClick = { onEditTransaction(transaction) },
                        onDeleteClick = { onDeleteTransaction(transaction.id) },
                        onReceiptClick = { receiptPreviewTx = transaction }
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

    if (showExportDialog) {
        val totalIn = filteredTransactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        val totalOut = filteredTransactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
        val summaryText = buildString {
            appendLine("Rekap Transaksi JejakRp ($selectedMonth)")
            appendLine("Total Pemasukan: ${formatRupiah(totalIn)}")
            appendLine("Total Pengeluaran: ${formatRupiah(totalOut)}")
            appendLine("Jumlah Transaksi: ${filteredTransactions.size}")
            appendLine()
            filteredTransactions.forEach {
                val sign = if (it.type == TransactionType.INCOME) "+" else "-"
                appendLine("• ${it.title} ($sign${formatRupiah(it.amount)}) - ${it.walletName}")
            }
        }
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            containerColor = SurfaceWhite,
            title = { Text("Export Laporan ($selectedMonth)", style = MaterialTheme.typography.titleMedium, color = InkBlack) },
            text = {
                Text(
                    text = summaryText,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkVariant
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Rekap Keuangan JejakRp - $selectedMonth")
                        putExtra(Intent.EXTRA_TEXT, summaryText)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Bagikan Rekap Transaksi"))
                    showExportDialog = false
                }) {
                    Text("Bagikan / Simpan", color = PrimaryPlum)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) { Text("Tutup", color = InkVariant) }
            }
        )
    }

    receiptPreviewTx?.let { tx ->
        val receiptBitmap by produceState<Bitmap?>(initialValue = null, tx.receiptImagePath) {
            value = withContext(Dispatchers.IO) {
                val path = tx.receiptImagePath
                if (!path.isNullOrBlank() && File(path).exists()) {
                    BitmapFactory.decodeFile(path)
                } else null
            }
        }
        AlertDialog(
            onDismissRequest = { receiptPreviewTx = null },
            containerColor = SurfaceWhite,
            title = { Text("Detail Struk Terlampir 🧾", style = MaterialTheme.typography.titleMedium, color = InkBlack) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (receiptBitmap != null) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, InkBlack)
                        ) {
                            Image(
                                bitmap = receiptBitmap!!.asImageBitmap(),
                                contentDescription = "Foto Struk ${tx.title}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
                    }
                    Text("Merchant: ${tx.title}", style = MaterialTheme.typography.titleSmall, color = InkBlack)
                    Text("Tanggal: ${tx.dateGroup} (${tx.timeLabel})", style = MaterialTheme.typography.bodySmall, color = InkVariant)
                    Text("Dompet: ${tx.walletName}", style = MaterialTheme.typography.bodySmall, color = InkVariant)
                    Text("Total Struk: ${formatRupiah(tx.amount)}", style = MaterialTheme.typography.titleMedium, color = ErrorRed)
                    Text("Status: ✅ Cocok dengan struk (Offline)", style = MaterialTheme.typography.bodySmall, color = SecondaryTeal)
                }
            },
            confirmButton = {
                TextButton(onClick = { receiptPreviewTx = null }) { Text("Tutup", color = PrimaryPlum) }
            }
        )
    }
}
