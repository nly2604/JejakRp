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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Notifications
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jejakrp.app.data.model.AccountWallet
import com.jejakrp.app.data.model.Transaction
import com.jejakrp.app.data.model.TransactionType
import com.jejakrp.app.ui.components.JejakRpCard
import com.jejakrp.app.ui.components.JejakRpChip
import com.jejakrp.app.ui.components.JejakRpOutlinedButton
import com.jejakrp.app.ui.components.JejakRpTextField
import com.jejakrp.app.ui.components.TransactionRow
import com.jejakrp.app.ui.theme.ErrorCoral
import com.jejakrp.app.ui.theme.ErrorRed
import com.jejakrp.app.ui.theme.InkBlack
import com.jejakrp.app.ui.theme.InkVariant
import com.jejakrp.app.ui.theme.OnPrimaryPinkDark
import com.jejakrp.app.ui.theme.OnSecondarySkyDark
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
import com.jejakrp.app.ui.util.formatRupiah
import com.jejakrp.app.ui.util.formatSignedRupiah

@Composable
fun HomeScreen(
    userName: String,
    hasUnreadNotifications: Boolean,
    totalBalance: Long,
    dailyBudgetLimit: Long,
    wallets: List<AccountWallet>,
    transactions: List<Transaction>,
    onExpenseClick: () -> Unit,
    onIncomeClick: () -> Unit,
    onTargetsClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onManageWalletsClick: (String?) -> Unit,
    onUpdateDailyBudget: (Long) -> Unit,
    onViewAllTransactions: () -> Unit,
    onViewReport: () -> Unit
) {
    var balanceVisible by remember { mutableStateOf(true) }
    var showBudgetDialog by remember { mutableStateOf(false) }

    val todayIncome = remember(transactions) {
        transactions
            .filter { it.type == TransactionType.INCOME && it.dateGroup.startsWith("Hari Ini") }
            .sumOf { it.amount }
    }
    val todayExpense = remember(transactions) {
        transactions
            .filter { it.type == TransactionType.EXPENSE && it.dateGroup.startsWith("Hari Ini") }
            .sumOf { it.amount }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header Sapaan & Notifikasi
        item {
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
                                .size(46.dp)
                                .offset(x = 2.dp, y = 2.dp)
                                .background(InkBlack, CircleShape)
                        )
                        Surface(
                            modifier = Modifier.size(46.dp),
                            shape = CircleShape,
                            color = PrimaryPinkLight,
                            border = BorderStroke(1.5.dp, InkBlack)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = "👩🏽", fontSize = 22.sp)
                            }
                        }
                    }

                    Text(
                        text = "Hai, $userName! 👋",
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkBlack
                    )
                }

                Box(modifier = Modifier.padding(end = 2.dp, bottom = 2.dp)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .offset(x = 2.dp, y = 2.dp)
                            .background(InkBlack, CircleShape)
                    )
                    Surface(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onNotificationsClick),
                        shape = CircleShape,
                        color = SurfaceWhite,
                        border = BorderStroke(1.5.dp, InkBlack)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "Notifikasi",
                                tint = InkBlack,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    if (hasUnreadNotifications) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 6.dp, end = 6.dp)
                                .size(8.dp)
                                .background(ErrorRed, CircleShape)
                        )
                    }
                }
            }
        }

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
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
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

                    JejakRpChip(
                        label = if (transactions.isEmpty()) "Baru" else "${transactions.size} Catatan",
                        selected = true,
                        selectedColor = PrimaryPinkLight,
                        selectedTextColor = OnPrimaryPinkDark,
                        shadowOffset = 2.dp
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (balanceVisible) formatRupiah(totalBalance) else "Rp ••••••••",
                    style = MaterialTheme.typography.displaySmall,
                    color = InkBlack
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HomeHeroMiniPill(
                        text = "💸 Keluar",
                        bgColor = SurfaceWhite,
                        textColor = InkBlack,
                        onClick = onExpenseClick,
                        modifier = Modifier.weight(1f)
                    )
                    HomeHeroMiniPill(
                        text = "💰 Masuk",
                        bgColor = SurfaceWhite,
                        textColor = InkBlack,
                        onClick = onIncomeClick,
                        modifier = Modifier.weight(1f)
                    )
                    HomeHeroMiniPill(
                        text = "🎯 Target",
                        bgColor = SecondarySkyLight,
                        textColor = OnSecondarySkyDark,
                        onClick = onTargetsClick,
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
                        modifier = Modifier.clickable { onManageWalletsClick(null) }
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
                            onClick = { onManageWalletsClick(wallet.id) }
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
                            onClick = { onManageWalletsClick(null) }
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
                                    border = BorderStroke(1.5.dp, InkBlack)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.Add,
                                            contentDescription = "Tambah Kantong",
                                            tint = InkBlack,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Tambah Pos",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InkBlack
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
                                border = BorderStroke(1.dp, InkBlack)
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
                                border = BorderStroke(1.dp, InkBlack)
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
                            border = BorderStroke(1.dp, InkBlack)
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

        // Widget Mini JejakRp AI Insight (Sky Blue Pastel)
        item {
            JejakRpCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = SecondarySkyLight,
                shadowOffset = 3.dp,
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(modifier = Modifier.padding(end = 2.dp, bottom = 2.dp)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .offset(x = 2.dp, y = 2.dp)
                                .background(InkBlack, RoundedCornerShape(12.dp))
                        )
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = PrimaryPinkLight,
                            border = BorderStroke(1.5.dp, InkBlack)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = "🪙", fontSize = 18.sp)
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = InkBlack
                            ) {
                                Text(
                                    text = "⚡ Ringkasan Harian",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SurfaceWhite,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Offline",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSecondarySkyDark,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = if (transactions.isEmpty()) {
                                "\"Belum ada catatan. Yuk mulai catat! ✨\""
                            } else {
                                "\"${transactions.size} transaksi harian tercatat rapi ☕✨\""
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = OnSecondarySkyDark
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        JejakRpChip(
                            label = "Cek Laporan →",
                            onClick = onViewReport,
                            unselectedColor = SurfaceWhite,
                            unselectedTextColor = InkBlack,
                            shadowOffset = 1.5.dp
                        )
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
                    label = "${transactions.take(3).size} Item",
                    selected = true,
                    selectedColor = SurfaceHigh,
                    selectedTextColor = InkBlack,
                    shadowOffset = 1.5.dp
                )
            }
        }

        if (transactions.isEmpty()) {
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
            items(transactions.take(3), key = { it.id }) { transaction ->
                TransactionRow(
                    transaction = transaction,
                    compactMode = true,
                    onClick = onViewAllTransactions
                )
            }
        }

        item {
            JejakRpOutlinedButton(
                text = "Semua Transaksi",
                onClick = onViewAllTransactions,
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = null,
                        tint = InkBlack,
                        modifier = Modifier.size(16.dp)
                    )
                }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showBudgetDialog) {
        var budgetInput by remember(dailyBudgetLimit) {
            mutableStateOf(if (dailyBudgetLimit > 0L) dailyBudgetLimit.toString() else "100000")
        }
        AlertDialog(
            onDismissRequest = { showBudgetDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Text("Batas Pengeluaran Harian", style = MaterialTheme.typography.titleMedium, color = InkBlack)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Atur batas maksimal pengeluaran per hari (0 untuk nonaktifkan):",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkVariant
                    )
                    JejakRpTextField(
                        value = budgetInput,
                        onValueChange = { txt -> budgetInput = txt.filter { it.isDigit() } },
                        placeholder = "Contoh: 100000",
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
}

@Composable
private fun HomeHeroMiniPill(
    text: String,
    bgColor: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(50)
    Box(modifier = modifier.padding(end = 2.dp, bottom = 2.dp)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 2.dp, y = 2.dp)
                .background(InkBlack, shape)
        )
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .clickable(onClick = onClick),
            shape = shape,
            color = bgColor,
            border = BorderStroke(1.5.dp, InkBlack)
        ) {
            Box(
                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelMedium,
                    color = textColor,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun WalletCarouselCard(
    wallet: AccountWallet,
    balanceVisible: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(178.dp)
            .height(118.dp)
            .padding(end = 3.dp, bottom = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 3.dp, y = 3.dp)
                .background(InkBlack, RoundedCornerShape(18.dp))
        )
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(18.dp),
            color = wallet.containerColor,
            border = BorderStroke(2.dp, InkBlack)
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
                            shape = RoundedCornerShape(8.dp),
                            color = SurfaceWhite,
                            border = BorderStroke(1.5.dp, InkBlack)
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
                            border = BorderStroke(1.dp, InkBlack)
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
                            color = wallet.subtitleColor
                        )
                        Text(
                            text = if (balanceVisible) formatRupiah(wallet.balance) else "Rp ••••••",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkBlack
                        )
                    }
                }
            }
        }
    }
}
