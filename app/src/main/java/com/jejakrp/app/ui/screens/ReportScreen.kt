package com.jejakrp.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jejakrp.app.data.model.AccountWallet
import com.jejakrp.app.data.model.Transaction
import com.jejakrp.app.data.model.TransactionType
import com.jejakrp.app.data.model.WeeklyTrendPoint
import com.jejakrp.app.ui.components.JejakRpCard
import com.jejakrp.app.ui.components.JejakRpChip
import com.jejakrp.app.ui.components.JejakRpOutlinedButton
import com.jejakrp.app.ui.components.PdfExportDialog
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
import com.jejakrp.app.ui.util.ReportPdfSpec
import com.jejakrp.app.ui.util.formatCompactMillions
import com.jejakrp.app.ui.util.formatRupiah
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

private val indonesianMonths = listOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember"
)

private val indonesianShortMonths = listOf(
    "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
    "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
)

@Composable
fun ReportScreen(
    wallets: List<AccountWallet>,
    transactions: List<Transaction>,
    onShowMessage: (String) -> Unit
) {
    val initialCalendar = remember { Calendar.getInstance() }
    var periodIndex by remember { mutableIntStateOf(0) }
    var viewTabIndex by remember { mutableIntStateOf(0) }
    var selectedYear by remember { mutableIntStateOf(initialCalendar.get(Calendar.YEAR)) }
    var selectedMonthIndex by remember { mutableIntStateOf(initialCalendar.get(Calendar.MONTH)) }
    var showMonthDialog by remember { mutableStateOf(false) }
    var showPdfPreviewDialog by remember { mutableStateOf(false) }

    val selectedQuarter = (selectedMonthIndex / 3) + 1
    val periodLabel = when (periodIndex) {
        1 -> "Q$selectedQuarter $selectedYear"
        2 -> "Tahun $selectedYear"
        else -> "${indonesianMonths[selectedMonthIndex]} $selectedYear"
    }

    val filteredTransactions = remember(transactions, periodIndex, selectedYear, selectedMonthIndex) {
        val cal = Calendar.getInstance()
        transactions.filter { tx ->
            cal.timeInMillis = tx.createdAtMillis
            val txYear = cal.get(Calendar.YEAR)
            val txMonth = cal.get(Calendar.MONTH)
            when (periodIndex) {
                1 -> txYear == selectedYear && (txMonth / 3) == (selectedMonthIndex / 3)
                2 -> txYear == selectedYear
                else -> txYear == selectedYear && txMonth == selectedMonthIndex
            }
        }
    }

    val totalIncome = remember(filteredTransactions) {
        filteredTransactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
    }
    val totalExpense = remember(filteredTransactions) {
        filteredTransactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    }
    val netCashflow = totalIncome - totalExpense
    val savingRate = if (totalIncome > 0) ((netCashflow.toDouble() / totalIncome) * 100) else 0.0

    val previousPeriodTransactions = remember(transactions, periodIndex, selectedYear, selectedMonthIndex) {
        val cal = Calendar.getInstance()
        val (prevYear, prevMonthOrQuarter) = when (periodIndex) {
            1 -> {
                val q = selectedMonthIndex / 3
                if (q == 0) (selectedYear - 1) to 3 else selectedYear to (q - 1)
            }
            2 -> (selectedYear - 1) to 0
            else -> {
                if (selectedMonthIndex == 0) (selectedYear - 1) to 11 else selectedYear to (selectedMonthIndex - 1)
            }
        }
        transactions.filter { tx ->
            cal.timeInMillis = tx.createdAtMillis
            val txYear = cal.get(Calendar.YEAR)
            val txMonth = cal.get(Calendar.MONTH)
            when (periodIndex) {
                1 -> txYear == prevYear && (txMonth / 3) == prevMonthOrQuarter
                2 -> txYear == prevYear
                else -> txYear == prevYear && txMonth == prevMonthOrQuarter
            }
        }
    }
    val prevIncome = remember(previousPeriodTransactions) {
        previousPeriodTransactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
    }
    val prevExpense = remember(previousPeriodTransactions) {
        previousPeriodTransactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    }
    val incomeBadgeText = remember(totalIncome, prevIncome) {
        when {
            prevIncome > 0L -> {
                val pct = (((totalIncome - prevIncome) * 100.0) / prevIncome).roundToInt()
                val sign = if (pct >= 0) "+" else ""
                "$sign$pct% vs lalu"
            }
            totalIncome > 0L -> "Masuk"
            else -> "0%"
        }
    }
    val expenseBadgeText = remember(totalExpense, prevExpense) {
        when {
            prevExpense > 0L -> {
                val pct = (((totalExpense - prevExpense) * 100.0) / prevExpense).roundToInt()
                val sign = if (pct >= 0) "+" else ""
                "$sign$pct% vs lalu"
            }
            totalExpense > 0L -> "Keluar"
            else -> "0%"
        }
    }

    val topCategories = remember(filteredTransactions, totalExpense) {
        val expenseTx = filteredTransactions.filter { it.type == TransactionType.EXPENSE }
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
                    val sum = list.sumOf { it.amount }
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

    val dynamicTrends = remember(filteredTransactions, periodIndex, selectedMonthIndex) {
        val cal = Calendar.getInstance()
        when (periodIndex) {
            1 -> {
                val quarterStartMonth = (selectedMonthIndex / 3) * 3
                (0..2).map { offset ->
                    val targetMonth = quarterStartMonth + offset
                    val monthTxs = filteredTransactions.filter { tx ->
                        cal.timeInMillis = tx.createdAtMillis
                        cal.get(Calendar.MONTH) == targetMonth
                    }
                    WeeklyTrendPoint(
                        label = indonesianShortMonths[targetMonth],
                        incomeAmount = monthTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
                        expenseAmount = monthTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
                    )
                }
            }
            2 -> {
                (0..3).map { qIndex ->
                    val qTxs = filteredTransactions.filter { tx ->
                        cal.timeInMillis = tx.createdAtMillis
                        (cal.get(Calendar.MONTH) / 3) == qIndex
                    }
                    WeeklyTrendPoint(
                        label = "Q${qIndex + 1}",
                        incomeAmount = qTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
                        expenseAmount = qTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
                    )
                }
            }
            else -> {
                (0..3).map { weekIdx ->
                    val weekTxs = filteredTransactions.filter { tx ->
                        cal.timeInMillis = tx.createdAtMillis
                        val day = cal.get(Calendar.DAY_OF_MONTH)
                        when (weekIdx) {
                            0 -> day in 1..7
                            1 -> day in 8..14
                            2 -> day in 15..21
                            else -> day >= 22
                        }
                    }
                    WeeklyTrendPoint(
                        label = "W${weekIdx + 1}",
                        incomeAmount = weekTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
                        expenseAmount = weekTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
                    )
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + Period Pill (hanya tampil pada tab Ringkasan)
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
                if (viewTabIndex == 0) {
                    JejakRpChip(
                        label = "$periodLabel ⌄",
                        selected = true,
                        onClick = { showMonthDialog = true },
                        selectedColor = PrimaryPinkLight,
                        selectedTextColor = OnPrimaryPinkDark,
                        shadowOffset = 2.dp
                    )
                }
            }
        }

        // Timeframe Segmented Control (hanya tampil pada tab Ringkasan)
        if (viewTabIndex == 0) {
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
                        badgeText = incomeBadgeText,
                        badgeTextColor = SecondaryTeal,
                        containerColor = SecondarySky,
                        labelColor = OnSecondarySky
                    )

                    ReportSummaryRowCard(
                        emoji = "💸",
                        label = "PENGELUARAN",
                        amount = formatRupiah(totalExpense),
                        badgeText = expenseBadgeText,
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
                                label = "Rate: ${String.format(Locale.US, "%.1f", savingRate)}% 🚀",
                                selected = true,
                                selectedColor = SurfaceWhite,
                                selectedTextColor = InkBlack,
                                shadowOffset = 1.5.dp
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        val netPrefix = if (netCashflow >= 0L) "+" else "-"
                        Text(
                            text = "$netPrefix${formatRupiah(kotlin.math.abs(netCashflow))}",
                            style = MaterialTheme.typography.displaySmall,
                            color = InkBlack
                        )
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
                            text = when (periodIndex) {
                                1 -> "📈 Trend Kuartal"
                                2 -> "📈 Trend Tahunan"
                                else -> "📈 Trend Mingguan"
                            },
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
                        text = "TOTAL SALDO KANTONG SAAT INI",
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
        var dialogYear by remember(showMonthDialog) { mutableIntStateOf(selectedYear) }
        val monthsWithData = remember(transactions, dialogYear) {
            val cal = Calendar.getInstance()
            transactions.mapNotNull { tx ->
                cal.timeInMillis = tx.createdAtMillis
                if (cal.get(Calendar.YEAR) == dialogYear) cal.get(Calendar.MONTH) else null
            }.toSet()
        }
        AlertDialog(
            onDismissRequest = { showMonthDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Text("Pilih Bulan & Tahun", style = MaterialTheme.typography.titleMedium, color = InkBlack)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Pemilih Tahun Real (< Tahun >)
                    JejakRpCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = PrimaryPinkLight,
                        shadowOffset = 2.dp,
                        cornerRadius = 14.dp,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .clickable { dialogYear = (dialogYear - 1).coerceAtLeast(2000) },
                                shape = CircleShape,
                                color = SurfaceWhite,
                                border = BorderStroke(1.5.dp, InkBlack)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.ChevronLeft,
                                        contentDescription = "Tahun sebelumnya",
                                        tint = InkBlack,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Text(
                                text = "Tahun $dialogYear",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkBlack
                            )

                            Surface(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .clickable { dialogYear = (dialogYear + 1).coerceAtMost(2100) },
                                shape = CircleShape,
                                color = SurfaceWhite,
                                border = BorderStroke(1.5.dp, InkBlack)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.ChevronRight,
                                        contentDescription = "Tahun berikutnya",
                                        tint = InkBlack,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Grid 12 Bulan Real (2 kolom x 6 baris)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        indonesianMonths.chunked(2).forEachIndexed { rowIdx, pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEachIndexed { colIdx, monthName ->
                                    val monthIdx = rowIdx * 2 + colIdx
                                    val isSelected = dialogYear == selectedYear && monthIdx == selectedMonthIndex
                                    val hasData = monthIdx in monthsWithData
                                    JejakRpCard(
                                        modifier = Modifier.weight(1f),
                                        containerColor = if (isSelected) PrimaryPinkLight else SurfaceWhite,
                                        shadowOffset = 2.dp,
                                        cornerRadius = 12.dp,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                        onClick = {
                                            selectedYear = dialogYear
                                            selectedMonthIndex = monthIdx
                                            showMonthDialog = false
                                            val updatedLabel = when (periodIndex) {
                                                1 -> "Q${(monthIdx / 3) + 1} $dialogYear"
                                                2 -> "Tahun $dialogYear"
                                                else -> "$monthName $dialogYear"
                                            }
                                            onShowMessage("Laporan diperbarui ke periode $updatedLabel")
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = monthName,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = InkBlack,
                                                maxLines = 1
                                            )
                                            if (hasData) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(7.dp)
                                                        .background(SecondaryTeal, CircleShape)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val cal = Calendar.getInstance()
                    selectedYear = cal.get(Calendar.YEAR)
                    selectedMonthIndex = cal.get(Calendar.MONTH)
                    showMonthDialog = false
                    onShowMessage("Laporan kembali ke bulan ini (${indonesianMonths[selectedMonthIndex]} $selectedYear)")
                }) {
                    Text("Bulan Ini", color = PrimaryPlum)
                }
            },
            dismissButton = {
                TextButton(onClick = { showMonthDialog = false }) { Text("Tutup", color = InkVariant) }
            }
        )
    }

    if (showPdfPreviewDialog) {
        PdfExportDialog(
            dialogTitle = "Export Laporan PDF ($periodLabel) 📄",
            filePrefix = "laporan_keuangan_jejakrp",
            pdfSpec = ReportPdfSpec(
                title = "Laporan Keuangan JejakRp",
                periodLabel = periodLabel,
                totalIncome = totalIncome,
                totalExpense = totalExpense,
                savingRate = savingRate,
                topCategories = topCategories,
                wallets = wallets,
                transactions = filteredTransactions
            ),
            onDismiss = { showPdfPreviewDialog = false },
            onShowMessage = onShowMessage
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
    var selectedBarIndex by remember(points) { mutableStateOf<Int?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom
        ) {
            val hasData = points.any { it.incomeAmount > 0L || it.expenseAmount > 0L }
            Column(
                modifier = Modifier.height(110.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(if (hasData) formatCompactMillions(maxAmount) else "100rb", style = MaterialTheme.typography.labelSmall, color = OutlineMuted)
                Text(if (hasData) formatCompactMillions(maxAmount / 2) else "50rb", style = MaterialTheme.typography.labelSmall, color = OutlineMuted)
                Text("0", style = MaterialTheme.typography.labelSmall, color = OutlineMuted)
            }

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(110.dp)
                    .padding(start = 8.dp)
                    .pointerInput(points) {
                        detectTapGestures { offset ->
                            if (points.isNotEmpty() && size.width > 0) {
                                val groupW = size.width.toFloat() / points.size
                                val tappedIdx = (offset.x / groupW).toInt().coerceIn(0, points.lastIndex)
                                selectedBarIndex = if (selectedBarIndex == tappedIdx) null else tappedIdx
                            }
                        }
                    }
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
                    val isSelected = selectedBarIndex == index
                    if (isSelected) {
                        drawRoundRect(
                            color = PrimaryPinkLight.copy(alpha = 0.45f),
                            topLeft = Offset(groupWidth * index + 4.dp.toPx(), 0f),
                            size = Size(groupWidth - 8.dp.toPx(), size.height),
                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                        )
                    }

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
                        style = Stroke(width = if (isSelected) 2.4.dp.toPx() else 1.8.dp.toPx())
                    )

                    val exTopLeft = Offset(centerX + gap / 2f, size.height - expenseH)
                    val exSize = Size(barWidth, expenseH)
                    drawRoundRect(color = PrimaryPink, topLeft = exTopLeft, size = exSize, cornerRadius = corner)
                    drawRoundRect(
                        color = InkBlack,
                        topLeft = exTopLeft,
                        size = exSize,
                        cornerRadius = corner,
                        style = Stroke(width = if (isSelected) 2.4.dp.toPx() else 1.8.dp.toPx())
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
            points.forEachIndexed { index, point ->
                val isSelected = selectedBarIndex == index
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            selectedBarIndex = if (selectedBarIndex == index) null else index
                        },
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) PrimaryPinkLight else Color.Transparent,
                    border = if (isSelected) BorderStroke(1.dp, InkBlack) else null
                ) {
                    Text(
                        text = point.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = InkBlack,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }

        val activePoint = selectedBarIndex?.let { points.getOrNull(it) }
        if (activePoint != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.5.dp, InkBlack)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(activePoint.label, style = MaterialTheme.typography.labelLarge, color = InkBlack)
                    Text(
                        text = "Masuk ${formatRupiah(activePoint.incomeAmount)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SecondaryTeal
                    )
                    Text(
                        text = "Keluar ${formatRupiah(activePoint.expenseAmount)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ErrorRed
                    )
                }
            }
        } else {
            Text(
                text = "Ketuk batang grafik untuk melihat detail nominal.",
                style = MaterialTheme.typography.bodySmall,
                color = OutlineMuted
            )
        }
    }
}
