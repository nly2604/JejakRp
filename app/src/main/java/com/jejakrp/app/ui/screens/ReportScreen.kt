package com.jejakrp.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jejakrp.app.data.dummy.DummyFinanceData
import com.jejakrp.app.data.model.AccountWallet
import com.jejakrp.app.data.model.Transaction
import com.jejakrp.app.data.model.TransactionType
import com.jejakrp.app.data.model.WeeklyTrendPoint
import com.jejakrp.app.ui.components.JejakRpCard
import com.jejakrp.app.ui.components.JejakRpChip
import com.jejakrp.app.ui.components.JejakRpOutlinedButton
import com.jejakrp.app.ui.components.SegmentedTabs
import com.jejakrp.app.ui.theme.ErrorCoral
import com.jejakrp.app.ui.theme.ErrorRed
import com.jejakrp.app.ui.theme.InkBlack
import com.jejakrp.app.ui.theme.InkVariant
import com.jejakrp.app.ui.theme.OnErrorCoral
import com.jejakrp.app.ui.theme.OnPrimaryPinkDark
import com.jejakrp.app.ui.theme.OnSecondarySky
import com.jejakrp.app.ui.theme.OnSecondarySkyDark
import com.jejakrp.app.ui.theme.OutlineMuted
import com.jejakrp.app.ui.theme.OutlineVariant
import com.jejakrp.app.ui.theme.PrimaryPink
import com.jejakrp.app.ui.theme.PrimaryPinkLight
import com.jejakrp.app.ui.theme.PrimaryPinkVariant
import com.jejakrp.app.ui.theme.PrimaryPlum
import com.jejakrp.app.ui.theme.SecondarySky
import com.jejakrp.app.ui.theme.SecondaryTeal
import com.jejakrp.app.ui.theme.SurfaceContainer
import com.jejakrp.app.ui.theme.SurfaceLow
import com.jejakrp.app.ui.theme.SurfaceWhite
import com.jejakrp.app.ui.util.formatCompactMillions
import com.jejakrp.app.ui.util.formatRupiah

@Composable
fun ReportScreen(
    wallets: List<AccountWallet>,
    transactions: List<Transaction>,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var periodIndex by remember { mutableIntStateOf(0) }
    var viewTabIndex by remember { mutableIntStateOf(0) }
    var selectedMonth by remember { mutableStateOf("Mei 2025") }
    var showMonthDialog by remember { mutableStateOf(false) }
    var showPdfPreviewDialog by remember { mutableStateOf(false) }

    val periodMultiplier = when (periodIndex) {
        1 -> 3L
        2 -> 12L
        else -> 1L
    }
    val totalIncome = remember(transactions, periodMultiplier) {
        transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount } * periodMultiplier
    }
    val totalExpense = remember(transactions, periodMultiplier) {
        transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount } * periodMultiplier
    }
    val netCashflow = totalIncome - totalExpense
    val savingRate = if (totalIncome > 0) ((netCashflow.toDouble() / totalIncome) * 100) else 0.0

    val topCategories = remember(transactions, totalExpense) {
        val expenseTx = transactions.filter { it.type == TransactionType.EXPENSE }
        if (expenseTx.isEmpty()) {
            emptyList()
        } else {
            val palette = listOf(
                PrimaryPink,
                SecondarySky,
                com.jejakrp.app.ui.theme.PrimaryPinkDim,
                com.jejakrp.app.ui.theme.TertiarySageContainer,
                OutlineVariant
            )
            expenseTx.groupBy { it.categoryName }
                .entries
                .mapIndexed { idx, (name, list) ->
                    val sum = list.sumOf { it.amount } * periodMultiplier
                    val pct = if (totalExpense > 0L) ((sum * 100.0) / totalExpense).toInt().coerceIn(1, 100) else 0
                    com.jejakrp.app.data.model.TopCategorySpend(
                        name = name,
                        emoji = list.first().emoji,
                        amount = sum,
                        percentage = pct,
                        barColor = palette[idx % palette.size]
                    )
                }
                .sortedByDescending { it.amount }
                .take(5)
        }
    }

    val dynamicTrends = remember(totalIncome, totalExpense) {
        if (totalIncome == 0L && totalExpense == 0L) {
            listOf(
                WeeklyTrendPoint("W1", 0L, 0L),
                WeeklyTrendPoint("W2", 0L, 0L),
                WeeklyTrendPoint("W3", 0L, 0L),
                WeeklyTrendPoint("W4", 0L, 0L)
            )
        } else {
            listOf(
                WeeklyTrendPoint("W1", totalIncome, totalExpense),
                WeeklyTrendPoint("W2", 0L, 0L),
                WeeklyTrendPoint("W3", 0L, 0L),
                WeeklyTrendPoint("W4", 0L, 0L)
            )
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + Period Pill
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Laporan Keuangan 📊",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkBlack,
                    modifier = Modifier.weight(1f)
                )
                JejakRpChip(
                    label = "$selectedMonth ⌄",
                    selected = true,
                    onClick = { showMonthDialog = true },
                    selectedColor = PrimaryPinkLight,
                    selectedTextColor = OnPrimaryPinkDark,
                    shadowOffset = 2.dp
                )
            }
        }

        // Timeframe Segmented Control
        item {
            SegmentedTabs(
                options = listOf("Bulanan", "Kuartal", "Tahunan"),
                selectedIndex = periodIndex,
                onSelect = { periodIndex = it },
                selectedContainerColor = InkBlack,
                selectedContentColor = SurfaceWhite,
                shadowOffset = 2.5.dp
            )
        }

        // Mode Laporan Segmented Switch
        item {
            SegmentedTabs(
                options = listOf("📊 Ringkasan", "💼 Kantong"),
                selectedIndex = viewTabIndex,
                onSelect = { viewTabIndex = it },
                selectedContainerColor = SecondarySky,
                selectedContentColor = OnSecondarySkyDark,
                cornerRadius = 16.dp,
                shadowOffset = 3.dp
            )
        }

        if (viewTabIndex == 0) {
            // 3 Kartu Ringkasan: Pemasukan, Pengeluaran, Selisih Bersih
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ReportSummaryRowCard(
                        emoji = "💰",
                        label = "PEMASUKAN",
                        amount = formatRupiah(totalIncome),
                        badgeText = if (totalIncome > 0L) "Masuk" else "0%",
                        badgeTextColor = SecondaryTeal,
                        containerColor = SecondarySky,
                        labelColor = OnSecondarySky
                    )

                    ReportSummaryRowCard(
                        emoji = "💸",
                        label = "PENGELUARAN",
                        amount = formatRupiah(totalExpense),
                        badgeText = if (totalExpense > 0L) "Keluar" else "0%",
                        badgeTextColor = ErrorRed,
                        containerColor = ErrorCoral,
                        labelColor = OnErrorCoral
                    )

                    JejakRpCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = PrimaryPink,
                        shadowOffset = 3.5.dp,
                        cornerRadius = 18.dp,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SELISIH BERSIH",
                                style = MaterialTheme.typography.labelSmall,
                                color = PrimaryPinkVariant
                            )
                            JejakRpChip(
                                label = "Rate: ${String.format(java.util.Locale.US, "%.1f", savingRate)}% 🚀",
                                selected = true,
                                selectedColor = SurfaceWhite,
                                selectedTextColor = InkBlack,
                                shadowOffset = 1.5.dp
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "+${formatRupiah(netCashflow)}",
                            style = MaterialTheme.typography.displaySmall,
                            color = InkBlack
                        )
                    }
                }
            }

            // Kartu JejakRp AI Financial Summary
            item {
                JejakRpCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = PrimaryPinkLight,
                    shadowOffset = 4.dp,
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(16.dp)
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
                                        .size(40.dp)
                                        .offset(x = 2.dp, y = 2.dp)
                                        .background(InkBlack, CircleShape)
                                )
                                Surface(
                                    modifier = Modifier.size(40.dp),
                                    shape = CircleShape,
                                    color = SurfaceWhite,
                                    border = BorderStroke(1.5.dp, InkBlack)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(text = "🤓", fontSize = 20.sp)
                                    }
                                }
                            }
                            Column {
                                Text(
                                    text = "JejakRp AI",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkBlack
                                )
                                Text(
                                    text = "Ringkasan",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PrimaryPinkVariant
                                )
                            }
                        }

                        JejakRpChip(
                            label = selectedMonth,
                            selected = true,
                            selectedColor = SurfaceWhite,
                            selectedTextColor = InkBlack,
                            shadowOffset = 2.dp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    JejakRpCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = SurfaceWhite.copy(alpha = 0.9f),
                        shadowOffset = 2.dp,
                        cornerRadius = 14.dp,
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Text(
                            text = if (transactions.isEmpty()) {
                                "Belum ada data. Mulai catat transaksi!"
                            } else {
                                "Saving rate ${String.format(java.util.Locale.US, "%.1f", savingRate)}% 🔥"
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = InkBlack
                        )
                    }

                    if (transactions.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            DummyFinanceData.reportInsights.forEach { insight ->
                                JejakRpCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    containerColor = SurfaceWhite,
                                    shadowOffset = 2.dp,
                                    cornerRadius = 12.dp,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(text = insight.emoji, fontSize = 18.sp)
                                        Text(
                                            text = insight.text,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = InkBlack
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Neo-Brutalist Trend Chart
            item {
                JejakRpCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = SurfaceWhite,
                    shadowOffset = 3.5.dp,
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "📈 Trend Harian",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkBlack
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ChartLegendDot(color = SecondarySky, label = "Masuk")
                            ChartLegendDot(color = PrimaryPink, label = "Keluar")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    JejakRpCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = SurfaceLow,
                        shadowOffset = 2.dp,
                        cornerRadius = 14.dp,
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        NeoBrutalBarChart(points = dynamicTrends)
                    }
                }
            }

            // Top 5 Pengeluaran
            item {
                JejakRpCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = SurfaceWhite,
                    shadowOffset = 3.5.dp,
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🍕 Top 5 Pengeluaran",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkBlack
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ErrorCoral,
                            border = BorderStroke(1.dp, InkBlack)
                        ) {
                            Text(
                                text = "Total Rp ${formatCompactMillions(totalExpense)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnErrorCoral,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (topCategories.isEmpty()) {
                        Text(
                            text = "Belum ada pengeluaran tercatat.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            topCategories.forEach { category ->
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${category.emoji} ${category.name}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = InkBlack
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = "${category.percentage}%",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkVariant
                                        )
                                        Text(
                                            text = formatRupiah(category.amount),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = InkBlack
                                        )
                                    }
                                }

                                Box(modifier = Modifier.padding(end = 1.dp, bottom = 1.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(14.dp)
                                            .offset(x = 1.dp, y = 1.dp)
                                            .background(InkBlack, RoundedCornerShape(50))
                                    )
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(14.dp),
                                        shape = RoundedCornerShape(50),
                                        color = SurfaceContainer,
                                        border = BorderStroke(1.5.dp, InkBlack)
                                    ) {
                                        Box(modifier = Modifier.fillMaxWidth()) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(category.percentage / 100f)
                                                    .fillMaxHeight()
                                                    .background(category.barColor, RoundedCornerShape(50))
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    }
                }
            }

            item {
                JejakRpOutlinedButton(
                    text = "Download PDF 📄",
                    onClick = { showPdfPreviewDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    shadowOffset = 4.dp,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.PictureAsPdf,
                            contentDescription = null,
                            tint = InkBlack,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        } else {
            // Tab Kekayaan & Portofolio
            val totalAssets = wallets.sumOf { it.balance }
            item {
                JejakRpCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = PrimaryPink,
                    shadowOffset = 4.dp,
                    cornerRadius = 20.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Text(
                        text = "TOTAL SALDO KANTONG",
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryPinkVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatRupiah(totalAssets),
                        style = MaterialTheme.typography.displaySmall,
                        color = InkBlack
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tersebar di ${wallets.size} kantong keuangan aktif",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnPrimaryPinkDark
                    )
                }
            }

            items(wallets, key = { it.id }) { wallet ->
                val share = if (totalAssets > 0) (wallet.balance.toFloat() / totalAssets) else 0f
                val percent = (share * 100).toInt()
                JejakRpCard(
                    modifier = Modifier.fillMaxWidth(),
                    shadowOffset = 3.dp,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(wallet.name, style = MaterialTheme.typography.titleSmall, color = InkBlack)
                            Text("${wallet.typeLabel} • $percent%", style = MaterialTheme.typography.bodySmall, color = InkVariant)
                        }
                        Text(formatRupiah(wallet.balance), style = MaterialTheme.typography.titleMedium, color = InkBlack)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp),
                        shape = RoundedCornerShape(50),
                        color = SurfaceContainer,
                        border = BorderStroke(1.5.dp, InkBlack)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(share)
                                    .fillMaxHeight()
                                    .background(wallet.containerColor, RoundedCornerShape(50))
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showMonthDialog) {
        val months = listOf("Mei 2025", "April 2025", "Maret 2025")
        AlertDialog(
            onDismissRequest = { showMonthDialog = false },
            containerColor = SurfaceWhite,
            title = { Text("Pilih Bulan Laporan", style = MaterialTheme.typography.titleMedium, color = InkBlack) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    months.forEach { month ->
                        JejakRpCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = if (month == selectedMonth) PrimaryPinkLight else SurfaceWhite,
                            shadowOffset = 2.dp,
                            contentPadding = PaddingValues(12.dp),
                            onClick = {
                                selectedMonth = month
                                showMonthDialog = false
                                onShowMessage("Laporan diperbarui ke periode $month")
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

    if (showPdfPreviewDialog) {
        val reportText = buildString {
            appendLine("LAPORAN KEUANGAN JEJAKRP - $selectedMonth")
            appendLine("Pemasukan: ${formatRupiah(totalIncome)}")
            appendLine("Pengeluaran: ${formatRupiah(totalExpense)}")
            appendLine("Selisih Bersih: +${formatRupiah(netCashflow)}")
            appendLine("Saving Rate: ${String.format(java.util.Locale.US, "%.1f", savingRate)}%")
        }
        AlertDialog(
            onDismissRequest = { showPdfPreviewDialog = false },
            containerColor = SurfaceWhite,
            title = { Text("Ringkasan Laporan ($selectedMonth) 📄", style = MaterialTheme.typography.titleMedium, color = InkBlack) },
            text = {
                Text(reportText, style = MaterialTheme.typography.bodySmall, color = InkVariant)
            },
            confirmButton = {
                TextButton(onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Laporan Keuangan JejakRp - $selectedMonth")
                        putExtra(Intent.EXTRA_TEXT, reportText)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Bagikan Laporan Keuangan"))
                    showPdfPreviewDialog = false
                }) {
                    Text("Bagikan Laporan", color = PrimaryPlum)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPdfPreviewDialog = false }) { Text("Tutup", color = InkVariant) }
            }
        )
    }
}

@Composable
private fun ReportSummaryRowCard(
    emoji: String,
    label: String,
    amount: String,
    badgeText: String,
    badgeTextColor: Color,
    containerColor: Color,
    labelColor: Color
) {
    JejakRpCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = containerColor,
        shadowOffset = 3.5.dp,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.padding(end = 2.dp, bottom = 2.dp)) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .offset(x = 2.dp, y = 2.dp)
                            .background(InkBlack, RoundedCornerShape(12.dp))
                    )
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.5.dp, InkBlack)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = emoji, fontSize = 20.sp)
                        }
                    }
                }

                Column {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = labelColor
                    )
                    Text(
                        text = amount,
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkBlack
                    )
                }
            }

            JejakRpChip(
                label = badgeText,
                selected = true,
                selectedColor = SurfaceWhite,
                selectedTextColor = badgeTextColor,
                shadowOffset = 1.5.dp
            )
        }
    }
}

@Composable
private fun ChartLegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Surface(
            modifier = Modifier.size(11.dp),
            shape = CircleShape,
            color = color,
            border = BorderStroke(1.dp, InkBlack)
        ) {}
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = InkVariant
        )
    }
}

@Composable
private fun NeoBrutalBarChart(points: List<WeeklyTrendPoint>) {
    val maxAmount = remember(points) {
        points.maxOfOrNull { maxOf(it.incomeAmount, it.expenseAmount) }?.coerceAtLeast(1L) ?: 1L
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom
        ) {
            Column(
                modifier = Modifier.height(110.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text("4jt", style = MaterialTheme.typography.labelSmall, color = OutlineMuted)
                Text("2jt", style = MaterialTheme.typography.labelSmall, color = OutlineMuted)
                Text("0", style = MaterialTheme.typography.labelSmall, color = OutlineMuted)
            }

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(110.dp)
                    .padding(start = 8.dp)
            ) {
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                listOf(0.15f, 0.55f).forEach { yRatio ->
                    drawLine(
                        color = OutlineVariant,
                        start = Offset(0f, size.height * yRatio),
                        end = Offset(size.width, size.height * yRatio),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = dashEffect
                    )
                }

                val groupWidth = size.width / points.size.coerceAtLeast(1)
                val barWidth = (groupWidth * 0.22f).coerceAtMost(18.dp.toPx())
                val gap = 5.dp.toPx()
                val usableHeight = size.height - 6.dp.toPx()

                points.forEachIndexed { index, point ->
                    val centerX = groupWidth * index + groupWidth / 2f
                    val incomeH = (point.incomeAmount.toFloat() / maxAmount) * usableHeight
                    val expenseH = (point.expenseAmount.toFloat() / maxAmount) * usableHeight
                    val corner = CornerRadius(4.dp.toPx(), 4.dp.toPx())

                    val inTopLeft = Offset(centerX - barWidth - gap / 2f, size.height - incomeH)
                    val inSize = Size(barWidth, incomeH)
                    drawRoundRect(color = SecondarySky, topLeft = inTopLeft, size = inSize, cornerRadius = corner)
                    drawRoundRect(
                        color = InkBlack,
                        topLeft = inTopLeft,
                        size = inSize,
                        cornerRadius = corner,
                        style = Stroke(width = 1.8.dp.toPx())
                    )

                    val exTopLeft = Offset(centerX + gap / 2f, size.height - expenseH)
                    val exSize = Size(barWidth, expenseH)
                    drawRoundRect(color = PrimaryPink, topLeft = exTopLeft, size = exSize, cornerRadius = corner)
                    drawRoundRect(
                        color = InkBlack,
                        topLeft = exTopLeft,
                        size = exSize,
                        cornerRadius = corner,
                        style = Stroke(width = 1.8.dp.toPx())
                    )
                }

                drawLine(
                    color = InkBlack,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 2.dp.toPx()
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 26.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            points.forEach { point ->
                Text(
                    text = point.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = InkBlack
                )
            }
        }
    }
}
