package com.jejakrp.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jejakrp.app.data.model.AccountWallet
import com.jejakrp.app.data.model.SavingsTarget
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
import com.jejakrp.app.ui.theme.OnPrimaryPinkDark
import com.jejakrp.app.ui.theme.OutlineVariant
import com.jejakrp.app.ui.theme.PastelButter
import com.jejakrp.app.ui.theme.PastelMint
import com.jejakrp.app.ui.theme.PrimaryPink
import com.jejakrp.app.ui.theme.PrimaryPinkLight
import com.jejakrp.app.ui.theme.PrimaryPlum
import com.jejakrp.app.ui.theme.SecondarySky
import com.jejakrp.app.ui.theme.SecondarySkyLight
import com.jejakrp.app.ui.theme.SecondaryTeal
import com.jejakrp.app.ui.theme.SurfaceContainer
import com.jejakrp.app.ui.theme.SurfaceHigh
import com.jejakrp.app.ui.theme.SurfaceLow
import com.jejakrp.app.ui.theme.SurfaceWhite
import com.jejakrp.app.ui.theme.isBoldUiStyle
import com.jejakrp.app.ui.theme.neoBrutalShadow
import com.jejakrp.app.ui.util.DateTimeUtils
import com.jejakrp.app.ui.util.ThousandSeparatorTransformation
import com.jejakrp.app.ui.util.formatRupiah
import com.jejakrp.app.ui.util.formatSignedRupiah
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    totalBalance: Long,
    dailyBudgetLimit: Long,
    wallets: List<AccountWallet>,
    transactions: List<Transaction>,
    targets: List<SavingsTarget>,
    onExpenseClick: () -> Unit,
    onTargetsClick: () -> Unit,
    onManageWalletsClick: () -> Unit,
    onSaveWallet: (AccountWallet) -> Unit,
    onTransferBetweenWallets: (sourceWalletId: String, destinationWalletId: String, amount: Long) -> Boolean,
    onShowMessage: (String) -> Unit,
    onUpdateDailyBudget: (Long) -> Unit
) {
    val isBold = isBoldUiStyle()
    var balanceVisible by remember { mutableStateOf(true) }
    var showBudgetDialog by remember { mutableStateOf(false) }
    var editingWallet by remember { mutableStateOf<AccountWallet?>(null) }

    val todayIncome = remember(transactions) {
        transactions
            .filter { it.type == TransactionType.INCOME && DateTimeUtils.isToday(it.createdAtMillis) }
            .sumOf { it.amount }
    }
    val todayExpense = remember(transactions) {
        transactions
            .filter { it.type == TransactionType.EXPENSE && DateTimeUtils.isToday(it.createdAtMillis) }
            .sumOf { it.amount }
    }
    val recentTransactions = remember(transactions) {
        transactions.sortedByDescending { it.createdAtMillis }.take(3)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Hero Card: Total Saldo (fokus catat masuk & keluar)
        item {
            JejakRpCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = PrimaryPink,
                shadowOffset = 4.dp,
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total Saldo",
                        style = MaterialTheme.typography.labelLarge,
                        color = OnPrimaryPinkDark
                    )
                    IconButton(
                        onClick = { balanceVisible = !balanceVisible },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = if (balanceVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                            contentDescription = "Sembunyikan Saldo",
                            tint = OnPrimaryPinkDark,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (balanceVisible) formatRupiah(totalBalance) else "Rp ••••••••",
                    style = MaterialTheme.typography.displaySmall,
                    color = if (balanceVisible && totalBalance < 0L) ErrorRed else InkBlack
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HomeStatBox(
                        value = "${wallets.size}",
                        label = "Kantong",
                        modifier = Modifier.weight(1f)
                    )
                    HomeStatBox(
                        value = "${transactions.size}",
                        label = "Transaksi",
                        modifier = Modifier.weight(1f)
                    )
                    HomeStatBox(
                        value = "${targets.size}",
                        label = "Target",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Horizontal Carousel: Kantong Keuangan Pribadi (tanpa koneksi bank)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "💼 Kantong Keuangan",
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkBlack
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onManageWalletsClick() }
                    ) {
                        Text(
                            text = "Kelola",
                            style = MaterialTheme.typography.labelMedium,
                            color = PrimaryPlum
                        )
                        Icon(
                            imageVector = Icons.Outlined.ChevronRight,
                            contentDescription = null,
                            tint = PrimaryPlum,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(wallets, key = { it.id }) { wallet ->
                        WalletCarouselCard(
                            wallet = wallet,
                            balanceVisible = balanceVisible,
                            onClick = { editingWallet = wallet }
                        )
                    }
                    item {
                        JejakRpCard(
                            modifier = Modifier
                                .width(130.dp)
                                .height(118.dp),
                            containerColor = SurfaceLow,
                            shadowOffset = 2.dp,
                            contentPadding = PaddingValues(12.dp),
                            onClick = { onManageWalletsClick() }
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Surface(
                                    modifier = Modifier.size(36.dp),
                                    shape = CircleShape,
                                    color = SurfaceWhite,
                                    border = BorderStroke(1.dp, OutlineVariant)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.Add,
                                            contentDescription = "Tambah Kantong",
                                            tint = PrimaryPlum,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Tambah Kantong",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InkBlack,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Arus Kas & Kontrol Batas Harian
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "📊 Kontrol Harian",
                    style = MaterialTheme.typography.headlineSmall,
                    color = InkBlack
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    JejakRpCard(
                        modifier = Modifier.weight(1f),
                        containerColor = SurfaceWhite,
                        shadowOffset = 3.dp,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Masuk",
                                style = MaterialTheme.typography.labelMedium,
                                color = SecondaryTeal
                            )
                            Surface(
                                modifier = Modifier.size(28.dp),
                                shape = CircleShape,
                                color = SecondarySkyLight,
                                border = BorderStroke(
                                    width = if (isBold) 1.8.dp else 1.dp,
                                    color = if (isBold) InkBlack else OutlineVariant.copy(alpha = 0.7f)
                                )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = "💰", fontSize = 13.sp)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = formatSignedRupiah(todayIncome, isIncome = true),
                            style = MaterialTheme.typography.titleMedium,
                            color = SecondaryTeal,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    JejakRpCard(
                        modifier = Modifier.weight(1f),
                        containerColor = SurfaceWhite,
                        shadowOffset = 3.dp,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Keluar",
                                style = MaterialTheme.typography.labelMedium,
                                color = ErrorRed
                            )
                            Surface(
                                modifier = Modifier.size(28.dp),
                                shape = CircleShape,
                                color = ErrorCoral,
                                border = BorderStroke(
                                    width = if (isBold) 1.8.dp else 1.dp,
                                    color = if (isBold) InkBlack else OutlineVariant.copy(alpha = 0.7f)
                                )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = "💸", fontSize = 13.sp)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = formatSignedRupiah(todayExpense, isIncome = false),
                            style = MaterialTheme.typography.titleMedium,
                            color = ErrorRed,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                // Kartu Batas Pengeluaran Harian
                val budgetProgress = if (dailyBudgetLimit > 0L) {
                    (todayExpense.toFloat() / dailyBudgetLimit).coerceIn(0f, 1f)
                } else 0f
                val overBudget = dailyBudgetLimit > 0L && todayExpense > dailyBudgetLimit

                JejakRpCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = SurfaceWhite,
                    shadowOffset = 3.dp,
                    contentPadding = PaddingValues(14.dp),
                    onClick = { showBudgetDialog = true }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Batas Pengeluaran Harian",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkBlack
                            )
                            Text(
                                text = if (dailyBudgetLimit > 0L) {
                                    "${formatRupiah(todayExpense)} / ${formatRupiah(dailyBudgetLimit)}"
                                } else {
                                    "Belum diatur • Ketuk untuk atur"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (overBudget) ErrorRed else InkVariant
                            )
                        }
                        JejakRpChip(
                            label = if (dailyBudgetLimit > 0L) "Atur" else "+ Batas",
                            selected = true,
                            onClick = { showBudgetDialog = true },
                            selectedColor = PrimaryPinkLight,
                            selectedTextColor = OnPrimaryPinkDark,
                            shadowOffset = 1.5.dp
                        )
                    }
                    if (dailyBudgetLimit > 0L) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp),
                            shape = RoundedCornerShape(50),
                            color = SurfaceContainer,
                            border = BorderStroke(
                                width = if (isBold) 1.6.dp else 1.dp,
                                color = if (isBold) InkBlack else OutlineVariant.copy(alpha = 0.75f)
                            )
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(budgetProgress)
                                        .fillMaxHeight()
                                        .background(if (overBudget) ErrorRed else SecondarySky, RoundedCornerShape(50))
                                )
                            }
                        }
                    }
                }
            }
        }

        // Target Tabungan (Highlight Progres Impian)
        item {
            val totalSaved = targets.sumOf { it.currentAmount }
            val totalGoal = targets.sumOf { it.targetAmount }
            val overallProgress = if (totalGoal > 0L) {
                (totalSaved.toFloat() / totalGoal).coerceIn(0f, 1f)
            } else 0f
            val overallPercent = (overallProgress * 100f).roundToInt()

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🎯 Target Tabungan",
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkBlack
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable(onClick = onTargetsClick)
                    ) {
                        Text(
                            text = if (targets.isEmpty()) "Buat Target" else "Kelola",
                            style = MaterialTheme.typography.labelMedium,
                            color = PrimaryPlum
                        )
                        Icon(
                            imageVector = Icons.Outlined.ChevronRight,
                            contentDescription = "Buka Target Tabungan",
                            tint = PrimaryPlum,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                JejakRpCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = PastelMint,
                    shadowOffset = 4.dp,
                    cornerRadius = 20.dp,
                    contentPadding = PaddingValues(16.dp),
                    onClick = onTargetsClick
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                modifier = Modifier.size(42.dp),
                                shape = CircleShape,
                                color = PastelButter,
                                border = BorderStroke(
                                    width = if (isBold) 2.dp else 1.dp,
                                    color = if (isBold) InkBlack else OutlineVariant
                                )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = "🎯", fontSize = 20.sp)
                                }
                            }
                            Column {
                                Text(
                                    text = "TERKUMPUL DI TARGET",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkVariant
                                )
                                Text(
                                    text = formatRupiah(totalSaved),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = InkBlack
                                )
                            }
                        }

                        JejakRpChip(
                            label = if (targets.isEmpty()) "+ Buat" else "${targets.size} Target",
                            selected = true,
                            onClick = onTargetsClick,
                            selectedColor = SurfaceWhite,
                            selectedTextColor = InkBlack,
                            shadowOffset = 2.dp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (targets.isEmpty()) {
                        Text(
                            text = "Belum ada target impian. Ketuk di sini untuk mulai menabung ke impian pertamamu.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkVariant
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Progres keseluruhan",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkVariant
                            )
                            Text(
                                text = "$overallPercent% dari ${formatRupiah(totalGoal)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkBlack
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp),
                            shape = RoundedCornerShape(50),
                            color = SurfaceWhite,
                            border = BorderStroke(
                                width = if (isBold) 1.6.dp else 1.dp,
                                color = if (isBold) InkBlack else OutlineVariant.copy(alpha = 0.85f)
                            )
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(overallProgress)
                                        .fillMaxHeight()
                                        .background(SecondaryTeal, RoundedCornerShape(50))
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            targets.take(2).forEach { target ->
                                val itemProgress = if (target.targetAmount > 0L) {
                                    (target.currentAmount.toFloat() / target.targetAmount).coerceIn(0f, 1f)
                                } else 0f
                                val itemPercent = (itemProgress * 100f).roundToInt()

                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(
                                            if (isBold) Modifier.neoBrutalShadow(offset = 2.dp, cornerRadius = 14.dp)
                                            else Modifier
                                        ),
                                    shape = RoundedCornerShape(14.dp),
                                    color = SurfaceWhite,
                                    border = BorderStroke(
                                        width = if (isBold) 1.8.dp else 1.dp,
                                        color = if (isBold) InkBlack else OutlineVariant.copy(alpha = 0.8f)
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${target.emoji} ${target.title}",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = InkBlack,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "$itemPercent%",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = SecondaryTeal
                                            )
                                        }
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp),
                                            shape = RoundedCornerShape(50),
                                            color = SurfaceContainer,
                                            border = BorderStroke(
                                                width = if (isBold) 1.4.dp else 1.dp,
                                                color = if (isBold) InkBlack else OutlineVariant.copy(alpha = 0.7f)
                                            )
                                        ) {
                                            Box(modifier = Modifier.fillMaxWidth()) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth(itemProgress)
                                                        .fillMaxHeight()
                                                        .background(target.accentColor, RoundedCornerShape(50))
                                                )
                                            }
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = formatRupiah(target.currentAmount),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = InkBlack
                                            )
                                            Text(
                                                text = "Target ${formatRupiah(target.targetAmount)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = InkVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (targets.size > 2) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "+${targets.size - 2} target lainnya • Ketuk untuk lihat semua & nabung",
                                style = MaterialTheme.typography.labelSmall,
                                color = PrimaryPlum
                            )
                        }
                    }
                }
            }
        }

        // Transaksi Terbaru
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🕒 Transaksi Terbaru",
                    style = MaterialTheme.typography.headlineSmall,
                    color = InkBlack
                )
                JejakRpChip(
                    label = "${recentTransactions.size} Transaksi",
                    selected = true,
                    selectedColor = SurfaceHigh,
                    selectedTextColor = InkBlack,
                    shadowOffset = 1.5.dp
                )
            }
        }

        if (recentTransactions.isEmpty()) {
            item {
                JejakRpCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = SurfaceWhite,
                    shadowOffset = 3.dp,
                    contentPadding = PaddingValues(18.dp),
                    onClick = onExpenseClick
                ) {
                    Text(
                        text = "Belum ada transaksi",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkBlack
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Ketuk + di bawah untuk mencatat pemasukan atau pengeluaran.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkVariant
                    )
                }
            }
        } else {
            items(recentTransactions, key = { it.id }) { transaction ->
                TransactionRow(
                    transaction = transaction,
                    compactMode = true
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showBudgetDialog) {
        var budgetInput by remember(dailyBudgetLimit) {
            mutableStateOf(if (dailyBudgetLimit > 0L) dailyBudgetLimit.toString() else "")
        }
        AlertDialog(
            onDismissRequest = { showBudgetDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Text("Batas Pengeluaran Harian", style = MaterialTheme.typography.titleMedium, color = InkBlack)
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Atur batas maksimal pengeluaran per hari (0 untuk nonaktifkan):",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkVariant
                    )
                    JejakRpTextField(
                        value = budgetInput,
                        onValueChange = { txt -> budgetInput = txt.filter { it.isDigit() }.take(11) },
                        placeholder = "0",
                        leadingIcon = {
                            Text(
                                text = "Rp",
                                style = MaterialTheme.typography.titleSmall,
                                color = InkBlack
                            )
                        },
                        visualTransformation = ThousandSeparatorTransformation,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val value = budgetInput.toLongOrNull() ?: 0L
                    onUpdateDailyBudget(value)
                    showBudgetDialog = false
                }) {
                    Text("Simpan", color = PrimaryPlum)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBudgetDialog = false }) {
                    Text("Batal", color = InkVariant)
                }
            }
        )
    }

    editingWallet?.let { wallet ->
        WalletEditorDialog(
            editingWallet = wallet,
            existingWallets = wallets,
            onDismiss = { editingWallet = null },
            onSaveWallet = onSaveWallet,
            onTransferBetweenWallets = onTransferBetweenWallets,
            onShowMessage = onShowMessage
        )
    }
}

@Composable
private fun WalletCarouselCard(
    wallet: AccountWallet,
    balanceVisible: Boolean,
    onClick: () -> Unit
) {
    val isBold = isBoldUiStyle()
    Box(
        modifier = Modifier
            .width(176.dp)
            .height(116.dp)
            .then(
                if (isBold) Modifier.neoBrutalShadow(offset = 3.dp, cornerRadius = 20.dp)
                else Modifier
            ),
        propagateMinConstraints = true
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(20.dp))
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(20.dp),
            color = wallet.containerColor,
            border = BorderStroke(
                width = if (isBold) 2.2.dp else 1.2.dp,
                color = if (isBold) InkBlack else OutlineVariant.copy(alpha = 0.8f)
            )
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (wallet.hasWaveDecoration) {
                    Canvas(
                        modifier = Modifier
                            .size(90.dp)
                            .align(Alignment.BottomEnd)
                    ) {
                        val path = Path().apply {
                            moveTo(0f, size.height * 0.55f)
                            quadraticTo(size.width * 0.3f, size.height * 0.2f, size.width * 0.6f, size.height * 0.55f)
                            quadraticTo(size.width * 0.85f, size.height * 0.8f, size.width, size.height * 0.45f)
                            lineTo(size.width, size.height)
                            lineTo(0f, size.height)
                            close()
                        }
                        drawPath(path, color = wallet.subtitleColor.copy(alpha = 0.2f))
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SurfaceWhite,
                            border = BorderStroke(
                                width = if (isBold) 1.5.dp else 1.dp,
                                color = if (isBold) InkBlack else OutlineVariant.copy(alpha = 0.75f)
                            )
                        ) {
                            Text(
                                text = wallet.badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = InkBlack,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = SurfaceWhite.copy(alpha = 0.88f),
                            border = BorderStroke(
                                width = if (isBold) 1.5.dp else 1.dp,
                                color = if (isBold) InkBlack else OutlineVariant.copy(alpha = 0.75f)
                            )
                        ) {
                            Text(
                                text = wallet.typeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = InkBlack,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Column {
                        Text(
                            text = wallet.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = wallet.subtitleColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (balanceVisible) formatRupiah(wallet.balance) else "Rp ••••••",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (balanceVisible && wallet.balance < 0L) ErrorRed else InkBlack,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeStatBox(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val isBold = isBoldUiStyle()
    Surface(
        modifier = modifier.then(
            if (isBold) Modifier.neoBrutalShadow(offset = 2.dp, cornerRadius = 14.dp)
            else Modifier
        ),
        shape = RoundedCornerShape(14.dp),
        color = SurfaceWhite,
        border = BorderStroke(
            width = if (isBold) 1.8.dp else 1.dp,
            color = if (isBold) InkBlack else OutlineVariant.copy(alpha = 0.8f)
        )
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MaterialTheme.typography.titleMedium, color = InkBlack)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = InkVariant)
        }
    }
}
