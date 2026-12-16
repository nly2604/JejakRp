package com.jejakrp.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import com.jejakrp.app.ui.theme.isBoldUiStyle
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
    unassignedBalance: Long = 0L,
    onShowMessage: (String) -> Unit
) {
    val isBold = isBoldUiStyle()
    val initialCalendar = remember { Calendar.getInstance() }
    var periodIndex by remember { mutableIntStateOf(0) }
    var viewTabIndex by remember { mutableIntStateOf(0) }
    var selectedYear by remember { mutableIntStateOf(initialCalendar.get(Calendar.YEAR)) }
    var selectedMonthIndex by remember { mutableIntStateOf(initialCalendar.get(Calendar.MONTH)) }
    var showPeriodDialog by remember { mutableStateOf(false) }
    var showPdfPreviewDialog by remember { mutableStateOf(false) }

    val isYearlyMode = periodIndex == 1
    val periodLabel = if (isYearlyMode) {
        "Tahun $selectedYear"
    } else {
        "${indonesianMonths[selectedMonthIndex]} $selectedYear"
    }

    val filteredTransactions = remember(transactions, isYearlyMode, selectedYear, selectedMonthIndex) {
        val cal = Calendar.getInstance()
        transactions.filter { tx ->
            cal.timeInMillis = tx.createdAtMillis
            val txYear = cal.get(Calendar.YEAR)
            val txMonth = cal.get(Calendar.MONTH)
            if (isYearlyMode) {
                txYear == selectedYear
            } else {
                txYear == selectedYear && txMonth == selectedMonthIndex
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
    val savingRate = if (totalIncome > 0L && netCashflow > 0L) ((netCashflow.toDouble() / totalIncome) * 100) else 0.0

    val previousPeriodTransactions = remember(transactions, isYearlyMode, selectedYear, selectedMonthIndex) {
        val cal = Calendar.getInstance()
        val (prevYear, prevMonth) = if (isYearlyMode) {
            (selectedYear - 1) to 0
        } else if (selectedMonthIndex == 0) {
            (selectedYear - 1) to 11
        } else {
            selectedYear to (selectedMonthIndex - 1)
        }
        transactions.filter { tx ->
            cal.timeInMillis = tx.createdAtMillis
            val txYear = cal.get(Calendar.YEAR)
            val txMonth = cal.get(Calendar.MONTH)
            if (isYearlyMode) {
                txYear == prevYear
            } else {
                txYear == prevYear && txMonth == prevMonth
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
                "$sign$pct% dari lalu"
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
                "$sign$pct% dari lalu"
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
                .map { (name, list) -> name to list }
                .sortedByDescending { (_, list) -> list.sumOf { it.amount } }
                .take(5)
                .mapIndexed { idx, (name, list) ->
                    val sum = list.sumOf { it.amount }
                    val pct = if (totalExpense > 0L) ((sum * 100.0) / totalExpense).roundToInt().coerceIn(1, 100) else 0
                    com.jejakrp.app.data.model.TopCategorySpend(
                        name = name,
                        emoji = list.first().emoji,
                        amount = sum,
                        percentage = pct,
                        barColor = palette[idx % palette.size]
                    )
                }
        }
    }

    val dynamicTrends = remember(filteredTransactions, isYearlyMode) {
        val cal = Calendar.getInstance()
        if (isYearlyMode) {
            (0..11).map { monthIdx ->
                val monthTxs = filteredTransactions.filter { tx ->
                    cal.timeInMillis = tx.createdAtMillis
                    cal.get(Calendar.MONTH) == monthIdx
                }
                WeeklyTrendPoint(
                    label = indonesianShortMonths[monthIdx],
                    incomeAmount = monthTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
                    expenseAmount = monthTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
                )
            }
        } else {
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
                    label = "Mgg ${weekIdx + 1}",
                    incomeAmount = weekTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
                    expenseAmount = weekTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
                )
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
                        onClick = { showPeriodDialog = true },
                        selectedColor = PrimaryPinkLight,
                        selectedTextColor = OnPrimaryPinkDark,
                        shadowOffset = 2.dp
                    )
                }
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

        // Timeframe Segmented Control (hanya tampil pada tab Ringkasan)
        if (viewTabIndex == 0) {
            item {
                SegmentedTabs(
                    options = listOf("Bulanan", "Tahunan"),
                    selectedIndex = periodIndex,
                    onSelect = { periodIndex = it },
                    selectedContainerColor = InkBlack,
                    selectedContentColor = SurfaceWhite,
                    shadowOffset = 2.5.dp
                )
            }
        }

        if (viewTabIndex == 0) {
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
                            text = if (isYearlyMode) {
                                "📈 Grafik Tahun $selectedYear"
                            } else {
                                "📈 Grafik Mingguan"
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

            // 3 Kartu Ringkasan: Pemasukan, Pengeluaran, Selisih Bersih
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        shadowOffset = 2.5.dp,
                        cornerRadius = 15.dp,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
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
                                label = when {
                                    netCashflow < 0L -> "Minus ⚠️"
                                    totalIncome == 0L -> "Tersimpan: 0%"
                                    else -> "Tersimpan: ${String.format(Locale.US, "%.1f", savingRate)}% 🚀"
                                },
                                selected = true,
                                selectedColor = if (netCashflow < 0L) ErrorCoral else SurfaceWhite,
                                selectedTextColor = if (netCashflow < 0L) OnErrorCoral else InkBlack,
                                shadowOffset = 1.5.dp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        val netPrefix = if (netCashflow >= 0L) "+" else "-"
                        Text(
                            text = "$netPrefix${formatRupiah(kotlin.math.abs(netCashflow))}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = InkBlack
                        )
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
                            text = "🍕 5 Pengeluaran Terbesar",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkBlack
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ErrorCoral,
                            border = BorderStroke(
                                width = if (isBold) 1.5.dp else 1.dp,
                                color = if (isBold) InkBlack else ErrorRed.copy(alpha = 0.35f)
                            )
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

                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(14.dp),
                                    shape = RoundedCornerShape(50),
                                    color = SurfaceContainer,
                                    border = BorderStroke(
                                        width = if (isBold) 1.6.dp else 1.dp,
                                        color = if (isBold) InkBlack else OutlineVariant.copy(alpha = 0.8f)
                                    )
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

            item {
                JejakRpOutlinedButton(
                    text = "Simpan / Bagikan PDF 📄",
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
            val positiveAssets = wallets.sumOf { it.balance.coerceAtLeast(0L) } + unassignedBalance.coerceAtLeast(0L)

            if (unassignedBalance != 0L) {
                item {
                    val share = if (positiveAssets > 0L && unassignedBalance > 0L) {
                        (unassignedBalance.toFloat() / positiveAssets).coerceIn(0f, 1f)
                    } else 0f
                    val percent = (share * 100).roundToInt()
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
                                Text("Dompet Harian (Saldo Lama)", style = MaterialTheme.typography.titleSmall, color = InkBlack)
                                Text(
                                    text = if (unassignedBalance < 0L) {
                                        "Transaksi sebelum pembuatan kantong • Minus"
                                    } else {
                                        "Transaksi sebelum pembuatan kantong • $percent%"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkVariant
                                )
                            }
                            Text(
                                text = formatRupiah(unassignedBalance),
                                style = MaterialTheme.typography.titleMedium,
                                color = if (unassignedBalance < 0L) ErrorRed else InkBlack
                            )
                        }
                    }
                }
            }

            items(wallets, key = { it.id }) { wallet ->
                val share = if (positiveAssets > 0L && wallet.balance > 0L) {
                    (wallet.balance.toFloat() / positiveAssets).coerceIn(0f, 1f)
                } else 0f
                val percent = (share * 100).roundToInt()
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
                            Text(
                                text = if (wallet.balance < 0L) "${wallet.typeLabel} • Minus" else "${wallet.typeLabel} • $percent%",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (wallet.balance < 0L) ErrorRed else InkVariant
                            )
                        }
                        Text(
                            text = formatRupiah(wallet.balance),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (wallet.balance < 0L) ErrorRed else InkBlack
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp),
                        shape = RoundedCornerShape(50),
                        color = SurfaceContainer,
                        border = BorderStroke(
                            width = if (isBold) 1.6.dp else 1.dp,
                            color = if (isBold) InkBlack else OutlineVariant.copy(alpha = 0.8f)
                        )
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

    if (showPeriodDialog) {
        if (isYearlyMode) {
            var startYear by remember(showPeriodDialog, selectedYear) {
                mutableIntStateOf((selectedYear - 2).coerceIn(2000, 2095))
            }
            val yearsWithData = remember(transactions) {
                val cal = Calendar.getInstance()
                transactions.map { tx ->
                    cal.timeInMillis = tx.createdAtMillis
                    cal.get(Calendar.YEAR)
                }.toSet()
            }
            val yearChoices = remember(startYear) {
                (startYear until (startYear + 6).coerceAtMost(2101)).toList()
            }

            AlertDialog(
                onDismissRequest = { showPeriodDialog = false },
                containerColor = SurfaceWhite,
                title = {
                    Text("Pilih Tahun", style = MaterialTheme.typography.titleMedium, color = InkBlack)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                                        .clickable { startYear = (startYear - 6).coerceAtLeast(2000) },
                                    shape = CircleShape,
                                    color = SurfaceWhite,
                                    border = BorderStroke(1.dp, OutlineVariant)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.ChevronLeft,
                                            contentDescription = "Rentang tahun sebelumnya",
                                            tint = PrimaryPlum,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = "${yearChoices.first()} – ${yearChoices.last()}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkBlack
                                )

                                Surface(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .clickable { startYear = (startYear + 6).coerceAtMost(2095) },
                                    shape = CircleShape,
                                    color = SurfaceWhite,
                                    border = BorderStroke(1.dp, OutlineVariant)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.ChevronRight,
                                            contentDescription = "Rentang tahun berikutnya",
                                            tint = PrimaryPlum,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            yearChoices.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    pair.forEach { yearOption ->
                                        val isSelected = yearOption == selectedYear
                                        val hasData = yearOption in yearsWithData
                                        JejakRpCard(
                                            modifier = Modifier.weight(1f),
                                            containerColor = if (isSelected) PrimaryPinkLight else SurfaceWhite,
                                            shadowOffset = 2.dp,
                                            cornerRadius = 12.dp,
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                            onClick = {
                                                selectedYear = yearOption
                                                showPeriodDialog = false
                                                onShowMessage("Laporan diperbarui ke Tahun $yearOption")
                                            }
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Tahun $yearOption",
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
                                    if (pair.size < 2) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
                        selectedYear = currentYear
                        showPeriodDialog = false
                        onShowMessage("Laporan kembali ke Tahun $currentYear")
                    }) {
                        Text("Tahun Ini", color = PrimaryPlum)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showPeriodDialog = false }) { Text("Tutup", color = InkVariant) }
                }
            )
        } else {
            var dialogYear by remember(showPeriodDialog) { mutableIntStateOf(selectedYear) }
            val monthsWithData = remember(transactions, dialogYear) {
                val cal = Calendar.getInstance()
                transactions.mapNotNull { tx ->
                    cal.timeInMillis = tx.createdAtMillis
                    if (cal.get(Calendar.YEAR) == dialogYear) cal.get(Calendar.MONTH) else null
                }.toSet()
            }
            AlertDialog(
                onDismissRequest = { showPeriodDialog = false },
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
                                    border = BorderStroke(1.dp, OutlineVariant)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.ChevronLeft,
                                            contentDescription = "Tahun sebelumnya",
                                            tint = PrimaryPlum,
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
                                    border = BorderStroke(1.dp, OutlineVariant)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.ChevronRight,
                                            contentDescription = "Tahun berikutnya",
                                            tint = PrimaryPlum,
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
                                                showPeriodDialog = false
                                                onShowMessage("Laporan diperbarui ke periode $monthName $dialogYear")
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
                        showPeriodDialog = false
                        onShowMessage("Laporan kembali ke bulan ini (${indonesianMonths[selectedMonthIndex]} $selectedYear)")
                    }) {
                        Text("Bulan Ini", color = PrimaryPlum)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showPeriodDialog = false }) { Text("Tutup", color = InkVariant) }
                }
            )
        }
    }

    if (showPdfPreviewDialog) {
        PdfExportDialog(
            dialogTitle = "Simpan Laporan PDF ($periodLabel) 📄",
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
    val isBold = isBoldUiStyle()
    JejakRpCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = containerColor,
        shadowOffset = 2.5.dp,
        cornerRadius = 15.dp,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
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
                Surface(
                    modifier = Modifier.size(36.dp),
                    shape = RoundedCornerShape(11.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(
                        width = if (isBold) 1.6.dp else 1.dp,
                        color = if (isBold) InkBlack else OutlineVariant
                    )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = emoji, fontSize = 17.sp)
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
                        style = MaterialTheme.typography.titleMedium,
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
    val isBold = isBoldUiStyle()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Surface(
            modifier = Modifier.size(11.dp),
            shape = CircleShape,
            color = color,
            border = BorderStroke(
                width = if (isBold) 1.5.dp else 1.dp,
                color = if (isBold) InkBlack else OutlineVariant
            )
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
    val isBold = isBoldUiStyle()
    val maxAmount = remember(points) {
        points.maxOfOrNull { maxOf(it.incomeAmount, it.expenseAmount) }?.coerceAtLeast(1L) ?: 1L
    }
    var selectedBarIndex by remember(points) { mutableStateOf<Int?>(null) }
    val isScrollable = points.size > 4
    val groupSlotWidth = 46.dp
    val scrollState = rememberScrollState()

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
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

            Spacer(modifier = Modifier.width(8.dp))

            val chartBodyModifier = if (isScrollable) {
                Modifier
                    .weight(1f)
                    .horizontalScroll(scrollState)
            } else {
                Modifier.weight(1f)
            }
            val innerWidthModifier = if (isScrollable) {
                Modifier.width(groupSlotWidth * points.size)
            } else {
                Modifier.fillMaxWidth()
            }

            Column(
                modifier = chartBodyModifier,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Canvas(
                    modifier = innerWidthModifier
                        .height(110.dp)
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
                    val barWidth = (groupWidth * 0.26f).coerceIn(8.dp.toPx(), 18.dp.toPx())
                    val gap = if (isScrollable) 4.dp.toPx() else 5.dp.toPx()
                    val usableHeight = size.height - 6.dp.toPx()

                    points.forEachIndexed { index, point ->
                        val centerX = groupWidth * index + groupWidth / 2f
                        val isSelected = selectedBarIndex == index
                        if (isSelected) {
                            drawRoundRect(
                                color = PrimaryPinkLight.copy(alpha = 0.45f),
                                topLeft = Offset(groupWidth * index + 3.dp.toPx(), 0f),
                                size = Size(groupWidth - 6.dp.toPx(), size.height),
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

                Row(modifier = innerWidthModifier) {
                    points.forEachIndexed { index, point ->
                        val isSelected = selectedBarIndex == index
                        Box(
                            modifier = if (isScrollable) {
                                Modifier.width(groupSlotWidth)
                            } else {
                                Modifier.weight(1f)
                            },
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        selectedBarIndex = if (selectedBarIndex == index) null else index
                                    },
                                shape = RoundedCornerShape(50),
                                color = if (isSelected) PrimaryPinkLight else Color.Transparent,
                                border = if (isSelected) {
                                    BorderStroke(
                                        width = if (isBold) 1.5.dp else 1.dp,
                                        color = if (isBold) InkBlack else PrimaryPlum.copy(alpha = 0.5f)
                                    )
                                } else null
                            ) {
                                Text(
                                    text = point.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkBlack,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        val activePoint = selectedBarIndex?.let { points.getOrNull(it) }
        if (activePoint != null) {
            val monthIndex = indonesianShortMonths.indexOf(activePoint.label)
            val detailLabel = if (monthIndex >= 0) indonesianMonths[monthIndex] else activePoint.label
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = SurfaceWhite,
                border = BorderStroke(
                    width = if (isBold) 1.8.dp else 1.dp,
                    color = if (isBold) InkBlack else OutlineVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(detailLabel, style = MaterialTheme.typography.labelLarge, color = InkBlack)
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
                text = if (isScrollable) {
                    "Geser grafik ke samping & ketuk batang untuk detail per bulan."
                } else {
                    "Ketuk batang grafik untuk melihat detail nominal."
                },
                style = MaterialTheme.typography.bodySmall,
                color = OutlineMuted
            )
        }
    }
}
