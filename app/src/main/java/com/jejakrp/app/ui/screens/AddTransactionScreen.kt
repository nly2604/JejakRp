package com.jejakrp.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PostAdd
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jejakrp.app.data.dummy.DummyFinanceData
import com.jejakrp.app.data.model.AccountWallet
import com.jejakrp.app.data.model.CategoryItem
import com.jejakrp.app.data.model.CustomCategory
import com.jejakrp.app.data.model.Transaction
import com.jejakrp.app.data.model.TransactionType
import com.jejakrp.app.ui.components.JejakRpButton
import com.jejakrp.app.ui.components.JejakRpCard
import com.jejakrp.app.ui.components.JejakRpChip
import com.jejakrp.app.ui.components.JejakRpTextField
import com.jejakrp.app.ui.components.JejakRpTopBar
import com.jejakrp.app.ui.components.SegmentedTabs
import com.jejakrp.app.ui.theme.InkBlack
import com.jejakrp.app.ui.theme.InkVariant
import com.jejakrp.app.ui.theme.OnPrimaryPinkDark
import com.jejakrp.app.ui.theme.OnSecondarySky
import com.jejakrp.app.ui.theme.OnSecondarySkyDark
import com.jejakrp.app.ui.theme.OutlineMuted
import com.jejakrp.app.ui.theme.OutlineVariant
import com.jejakrp.app.ui.theme.PastelButter
import com.jejakrp.app.ui.theme.PastelLavender
import com.jejakrp.app.ui.theme.PastelMint
import com.jejakrp.app.ui.theme.PastelPeach
import com.jejakrp.app.ui.theme.PrimaryPink
import com.jejakrp.app.ui.theme.PrimaryPinkLight
import com.jejakrp.app.ui.theme.PrimaryPlum
import com.jejakrp.app.ui.theme.SecondarySky
import com.jejakrp.app.ui.theme.SecondarySkyLight
import com.jejakrp.app.ui.theme.SurfaceCream
import com.jejakrp.app.ui.theme.SurfaceWhite
import com.jejakrp.app.ui.util.DateTimeUtils
import com.jejakrp.app.ui.util.ThousandSeparatorTransformation
import com.jejakrp.app.ui.util.formatRupiah

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    wallets: List<AccountWallet>,
    customCategories: List<CustomCategory> = emptyList(),
    initialType: TransactionType = TransactionType.EXPENSE,
    editingTransaction: Transaction? = null,
    onBackClick: () -> Unit,
    onAddCustomCategory: (CustomCategory) -> Unit = {},
    onCreateWallet: (AccountWallet) -> Unit = {},
    onSaveTransaction: (transaction: Transaction, destinationWalletName: String?, navigateBack: Boolean) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val isEditMode = editingTransaction != null
    var selectedType by remember { mutableStateOf(editingTransaction?.type ?: initialType) }
    var amountValue by remember {
        mutableLongStateOf(editingTransaction?.amount ?: 0L)
    }
    var selectedWallet by remember {
        mutableStateOf(
            if (isEditMode) {
                wallets.find { it.name == editingTransaction?.walletName }
            } else {
                wallets.firstOrNull()
            }
        )
    }
    var selectedDateMillis by remember {
        mutableLongStateOf(editingTransaction?.createdAtMillis ?: System.currentTimeMillis())
    }
    var dateLabel by remember {
        mutableStateOf(DateTimeUtils.formatRelativeDateLabel(editingTransaction?.createdAtMillis ?: System.currentTimeMillis()))
    }
    var noteText by remember {
        mutableStateOf(
            editingTransaction?.note?.ifBlank { editingTransaction.title } ?: ""
        )
    }
    var sessionBatchCount by remember { mutableIntStateOf(0) }

    var showWalletDialog by remember { mutableStateOf(false) }
    var showCreateWalletDialog by remember { mutableStateOf(wallets.isEmpty() && !isEditMode) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }

    val activeCategories = remember(selectedType, customCategories) {
        val base = if (selectedType == TransactionType.INCOME) {
            DummyFinanceData.incomeCategories
        } else {
            DummyFinanceData.expenseCategories
        }
        val extra = customCategories
            .filter { it.type == selectedType }
            .map { c ->
                CategoryItem(
                    id = c.id,
                    name = c.name,
                    emoji = c.emoji,
                    accentColor = if (selectedType == TransactionType.INCOME) SecondarySkyLight else PrimaryPinkLight
                )
            }
        base + extra
    }

    var selectedCategory by remember {
        val allBase = DummyFinanceData.expenseCategories + DummyFinanceData.incomeCategories
        val allExtra = customCategories.map {
            CategoryItem(it.id, it.name, it.emoji, PrimaryPinkLight)
        }
        val targetCatId = editingTransaction?.categoryId
        mutableStateOf((allBase + allExtra).find { it.id == targetCatId } ?: DummyFinanceData.expenseCategories.first())
    }

    if (activeCategories.none { it.id == selectedCategory.id }) {
        selectedCategory = activeCategories.first()
    }

    val isExpense = selectedType == TransactionType.EXPENSE
    val activeAccentColor = if (isExpense) PrimaryPink else SecondarySky
    val activeAccentLight = if (isExpense) PrimaryPinkLight else SecondarySkyLight
    val activeTextDark = if (isExpense) OnPrimaryPinkDark else OnSecondarySkyDark

    fun buildTransaction(): Transaction? {
        if (amountValue <= 0L) {
            onShowMessage("Masukkan jumlah uang lebih dari Rp 0.")
            return null
        }
        val wallet = selectedWallet
        if (wallet == null) {
            onShowMessage("Buat atau pilih kantong terlebih dahulu sebelum mencatat transaksi.")
            if (wallets.isEmpty()) {
                showCreateWalletDialog = true
            } else {
                showWalletDialog = true
            }
            return null
        }
        if (editingTransaction != null) {
            val oldWallet = wallets.find { it.name == editingTransaction.walletName }
            if (oldWallet == null) {
                if (wallet.name != editingTransaction.walletName ||
                    amountValue != editingTransaction.amount ||
                    selectedType != editingTransaction.type
                ) {
                    onShowMessage("Kantong asal \"${editingTransaction.walletName}\" sudah dihapus sehingga nominal/kantong tidak dapat diubah.")
                    return null
                }
            } else {
                val revertDelta = if (editingTransaction.type == TransactionType.INCOME) {
                    -editingTransaction.amount
                } else {
                    editingTransaction.amount
                }
                val applyDelta = if (selectedType == TransactionType.INCOME) amountValue else -amountValue
                if (wallet.id == oldWallet.id) {
                    if (oldWallet.balance + revertDelta + applyDelta < 0L) {
                        onShowMessage("Saldo kantong \"${oldWallet.name}\" tidak mencukupi untuk perubahan transaksi ini.")
                        return null
                    }
                } else {
                    if (oldWallet.balance + revertDelta < 0L) {
                        onShowMessage("Tidak dapat memindahkan transaksi karena saldo di \"${oldWallet.name}\" sudah terpakai sebagian.")
                        return null
                    }
                    if (wallet.balance + applyDelta < 0L) {
                        onShowMessage("Saldo kantong \"${wallet.name}\" (${formatRupiah(wallet.balance)}) tidak mencukupi.")
                        return null
                    }
                }
            }
        } else if (selectedType == TransactionType.EXPENSE && amountValue > wallet.balance) {
            onShowMessage("Saldo kantong \"${wallet.name}\" (${formatRupiah(wallet.balance)}) tidak mencukupi.")
            return null
        }
        val walletName = wallet.name
        val titleText = noteText.trim().ifEmpty { selectedCategory.name }
        val txMillis = selectedDateMillis
        return Transaction(
            id = editingTransaction?.id ?: "tx-${System.currentTimeMillis()}",
            title = titleText,
            amount = amountValue,
            type = selectedType,
            categoryId = selectedCategory.id,
            categoryName = selectedCategory.name,
            emoji = selectedCategory.emoji,
            walletName = walletName,
            dateGroup = DateTimeUtils.formatRelativeDateLabel(txMillis),
            timeLabel = editingTransaction?.timeLabel ?: DateTimeUtils.formatTimeLabel(txMillis),
            note = noteText.trim(),
            isVerified = false,
            createdAtMillis = txMillis
        )
    }

    val screenTitle = when {
        isEditMode -> "Ubah Transaksi"
        isExpense -> "Catat Pengeluaran"
        else -> "Catat Pemasukan"
    }

    Scaffold(
        containerColor = SurfaceCream,
        topBar = {
            Box(modifier = Modifier.statusBarsPadding()) {
                JejakRpTopBar(
                    title = screenTitle,
                    showBackButton = true,
                    onBackClick = onBackClick
                )
            }
        },
        bottomBar = {
            Surface(
                color = SurfaceWhite,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.navigationBarsPadding()) {
                    HorizontalDivider(thickness = 2.5.dp, color = InkBlack)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!isEditMode) {
                            JejakRpButton(
                                text = "+ Lagi",
                                onClick = {
                                    val tx = buildTransaction() ?: return@JejakRpButton
                                    onSaveTransaction(tx, null, false)
                                    sessionBatchCount += 1
                                    amountValue = 0L
                                    noteText = ""
                                    onShowMessage("Tersimpan ($sessionBatchCount)! Silakan catat transaksi berikutnya.")
                                },
                                modifier = Modifier.weight(0.85f),
                                containerColor = PastelButter,
                                contentColor = InkBlack,
                                shadowOffset = 3.dp,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.PostAdd,
                                        contentDescription = null,
                                        tint = InkBlack,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            )
                        }
                        JejakRpButton(
                            text = if (isEditMode) "Simpan Perubahan" else if (isExpense) "Simpan Pengeluaran" else "Simpan Pemasukan",
                            onClick = {
                                val tx = buildTransaction() ?: return@JejakRpButton
                                onSaveTransaction(tx, null, true)
                            },
                            modifier = Modifier.weight(1.4f),
                            containerColor = activeAccentColor,
                            contentColor = InkBlack,
                            shadowOffset = 4.dp,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Save,
                                    contentDescription = null,
                                    tint = InkBlack,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Langkah 1: Pilih Uang Keluar atau Uang Masuk
            val types = listOf(TransactionType.EXPENSE, TransactionType.INCOME)
            SegmentedTabs(
                options = listOf("💸 Uang Keluar", "💰 Uang Masuk"),
                selectedIndex = types.indexOf(selectedType),
                onSelect = {
                    selectedType = types[it]
                },
                selectedContainerColor = activeAccentColor,
                selectedContentColor = activeTextDark,
                shadowOffset = 3.dp
            )

            // Langkah 2: Jumlah Uang
            JejakRpCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = SurfaceWhite,
                borderWidth = 2.5.dp,
                shadowOffset = 4.dp,
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StepBadgeHeader(
                        number = "1",
                        title = "Jumlah Uang",
                        badgeColor = activeAccentColor
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = activeAccentLight,
                        border = BorderStroke(1.dp, OutlineVariant)
                    ) {
                        Text(
                            text = if (isExpense) "💸 Pengeluaran" else "✨ Pemasukan",
                            style = MaterialTheme.typography.labelSmall,
                            color = activeTextDark,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Input angka langsung saat diketuk
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = activeAccentLight.copy(alpha = 0.45f),
                    border = BorderStroke(1.2.dp, PrimaryPlum.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = activeAccentColor,
                            border = BorderStroke(1.dp, OutlineVariant)
                        ) {
                            Text(
                                text = "Rp",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkBlack,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        val digitsString = if (amountValue == 0L) "" else amountValue.toString()
                        Box(modifier = Modifier.weight(1f)) {
                            if (digitsString.isEmpty()) {
                                Text(
                                    text = "0",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = OutlineMuted
                                )
                            }
                            BasicTextField(
                                value = digitsString,
                                onValueChange = { input ->
                                    val cleanDigits = input.filter { it.isDigit() }.take(11)
                                    amountValue = cleanDigits.toLongOrNull() ?: 0L
                                },
                                textStyle = MaterialTheme.typography.displaySmall.copy(color = InkBlack),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                visualTransformation = ThousandSeparatorTransformation,
                                cursorBrush = SolidColor(PrimaryPlum),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Langkah 3: Keterangan / Untuk Apa
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                StepBadgeHeader(
                    number = "2",
                    title = "Keterangan",
                    badgeColor = PastelButter
                )

                JejakRpTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    placeholder = if (isExpense) "Contoh: Makan siang, Kopi, Bensin" else "Contoh: Gaji, Uang saku, Bonus",
                    shadowOffset = 3.dp,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = null,
                            tint = OutlineMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }

            // Langkah 4: Pilih Kategori
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StepBadgeHeader(
                        number = "3",
                        title = "Pilih Kategori",
                        badgeColor = PastelMint
                    )
                    JejakRpChip(
                        label = "Kategori",
                        onClick = { showAddCategoryDialog = true },
                        unselectedColor = PastelButter,
                        unselectedTextColor = InkBlack,
                        shadowOffset = 1.5.dp,
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = null,
                                tint = InkBlack,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    )
                }
                CategoryGrid(
                    categories = activeCategories,
                    selectedCategory = selectedCategory,
                    selectedColor = activeAccentColor,
                    onSelect = { selectedCategory = it }
                )
            }

            // Langkah 5: Tanggal & Kantong (Ringkas sejajar)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StepBadgeHeader(
                    number = "4",
                    title = "Tanggal & Kantong",
                    badgeColor = PastelLavender
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    JejakRpCard(
                        modifier = Modifier.weight(1f),
                        containerColor = SurfaceWhite,
                        shadowOffset = 3.dp,
                        cornerRadius = 14.dp,
                        contentPadding = PaddingValues(12.dp),
                        onClick = { showDatePicker = true }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(34.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = PastelButter,
                                border = BorderStroke(1.dp, OutlineVariant)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.CalendarToday,
                                        contentDescription = null,
                                        tint = InkBlack,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Column {
                                Text("Tanggal", style = MaterialTheme.typography.labelSmall, color = OutlineMuted)
                                Text(
                                    text = dateLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InkBlack,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    JejakRpCard(
                        modifier = Modifier.weight(1f),
                        containerColor = SurfaceWhite,
                        shadowOffset = 3.dp,
                        cornerRadius = 14.dp,
                        contentPadding = PaddingValues(12.dp),
                        onClick = {
                            if (wallets.isEmpty()) {
                                showCreateWalletDialog = true
                            } else {
                                showWalletDialog = true
                            }
                        }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(34.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = PastelMint,
                                border = BorderStroke(1.dp, OutlineVariant)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.AccountBalanceWallet,
                                        contentDescription = null,
                                        tint = InkBlack,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Column {
                                Text("Kantong", style = MaterialTheme.typography.labelSmall, color = OutlineMuted)
                                Text(
                                    text = selectedWallet?.name ?: "Buat Kantong Dulu",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selectedWallet == null) PrimaryPlum else InkBlack,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showWalletDialog) {
        AlertDialog(
            onDismissRequest = { showWalletDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Text("Pilih Kantong", style = MaterialTheme.typography.titleMedium, color = InkBlack)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (wallets.isEmpty()) {
                        Text(
                            text = "Belum ada kantong tersimpan. Buat kantong terlebih dahulu sebelum mencatat saldo atau transaksi.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkVariant
                        )
                    } else {
                        wallets.forEach { wallet ->
                            val isSelected = wallet.id == selectedWallet?.id
                            JejakRpCard(
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = if (isSelected) PrimaryPinkLight else SurfaceWhite,
                                shadowOffset = 2.dp,
                                cornerRadius = 12.dp,
                                contentPadding = PaddingValues(12.dp),
                                onClick = {
                                    selectedWallet = wallet
                                    showWalletDialog = false
                                }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(wallet.name, style = MaterialTheme.typography.titleSmall, color = InkBlack)
                                    Text(formatRupiah(wallet.balance), style = MaterialTheme.typography.bodySmall, color = InkVariant)
                                }
                            }
                        }
                    }
                    JejakRpCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = PastelButter,
                        shadowOffset = 2.dp,
                        cornerRadius = 12.dp,
                        contentPadding = PaddingValues(12.dp),
                        onClick = {
                            showWalletDialog = false
                            showCreateWalletDialog = true
                        }
                    ) {
                        Text(
                            text = "+ Buat Kantong Baru",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkBlack
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showWalletDialog = false }) {
                    Text("Tutup", color = PrimaryPlum)
                }
            }
        )
    }

    if (showCreateWalletDialog) {
        var nameInput by remember { mutableStateOf("") }
        var badgeInput by remember { mutableStateOf("💳") }
        var colorIndex by remember { mutableIntStateOf(0) }
        val selectedTheme = DummyFinanceData.walletColorOptions[colorIndex]

        AlertDialog(
            onDismissRequest = { showCreateWalletDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Text(
                    text = if (wallets.isEmpty()) "Buat Kantong Terlebih Dahulu" else "Buat Kantong Baru",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkBlack
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (wallets.isEmpty()) {
                            "Belum ada kantong tersimpan. Buat kantong pertamamu dulu agar saldo transaksi langsung tercatat ke kantong."
                        } else {
                            "Saldo kantong baru dimulai dari Rp 0 dan akan terisi dari transaksi yang kamu catat."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = InkVariant
                    )
                    JejakRpTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        placeholder = "Nama Kantong (mis. Dompet Harian, BCA)"
                    )
                    Text("Pilih Ikon Kantong:", style = MaterialTheme.typography.labelSmall, color = InkVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DummyFinanceData.walletIconPresets.forEach { emoji ->
                            val selectedIcon = badgeInput == emoji
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { badgeInput = emoji },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selectedIcon) PrimaryPinkLight else SurfaceCream,
                                border = BorderStroke(
                                    width = if (selectedIcon) 1.5.dp else 1.dp,
                                    color = if (selectedIcon) PrimaryPlum else OutlineVariant
                                )
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 5.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(emoji, fontSize = 15.sp)
                                }
                            }
                        }
                    }
                    Text("Pilih Tema Warna:", style = MaterialTheme.typography.labelSmall, color = InkVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DummyFinanceData.walletColorOptions.forEachIndexed { idx, option ->
                            Surface(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .clickable { colorIndex = idx },
                                shape = CircleShape,
                                color = option.second,
                                border = BorderStroke(
                                    width = if (colorIndex == idx) 2.dp else 1.dp,
                                    color = if (colorIndex == idx) PrimaryPlum else OutlineVariant
                                )
                            ) {}
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val cleanName = nameInput.trim()
                    if (cleanName.isEmpty()) {
                        onShowMessage("Nama kantong tidak boleh kosong.")
                    } else if (wallets.any { it.name.equals(cleanName, ignoreCase = true) }) {
                        onShowMessage("Nama kantong \"$cleanName\" sudah ada.")
                    } else {
                        val newWallet = AccountWallet(
                            id = "wallet-${System.currentTimeMillis()}",
                            badgeText = badgeInput.ifBlank { "💳" },
                            name = cleanName,
                            typeLabel = "Kantong",
                            balance = 0L,
                            containerColor = selectedTheme.second,
                            subtitleColor = selectedTheme.third,
                            hasWaveDecoration = colorIndex == 0
                        )
                        onCreateWallet(newWallet)
                        selectedWallet = newWallet
                        showCreateWalletDialog = false
                        onShowMessage("Kantong \"$cleanName\" berhasil dibuat.")
                    }
                }) {
                    Text("Buat Kantong", color = PrimaryPlum)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateWalletDialog = false }) {
                    Text("Batal", color = InkVariant)
                }
            }
        )
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val millis = datePickerState.selectedDateMillis
                    if (millis != null) {
                        val combined = DateTimeUtils.combineDateWithTime(millis)
                        selectedDateMillis = combined
                        dateLabel = DateTimeUtils.formatRelativeDateLabel(combined)
                    }
                    showDatePicker = false
                }) {
                    Text("Pilih", color = PrimaryPlum)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal", color = InkVariant)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showAddCategoryDialog) {
        val emojiChoices = listOf("☕", "🍕", "🛍️", "🚕", "💊", "📚", "🎁", "💼", "🪙", "🏠", "🐾", "🎵")
        var catName by remember { mutableStateOf("") }
        var catEmoji by remember { mutableStateOf(emojiChoices.first()) }
        AlertDialog(
            onDismissRequest = { showAddCategoryDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Text(
                    text = if (isExpense) "Tambah Kategori Pengeluaran" else "Tambah Kategori Pemasukan",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkBlack
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    JejakRpTextField(
                        value = catName,
                        onValueChange = { catName = it },
                        placeholder = "Nama kategori (mis. Kopi, Kesehatan)"
                    )
                    Text("Pilih ikon:", style = MaterialTheme.typography.labelSmall, color = InkVariant)
                    emojiChoices.chunked(6).forEach { rowEmojis ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowEmojis.forEach { emoji ->
                                val chosen = emoji == catEmoji
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { catEmoji = emoji },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (chosen) activeAccentColor else SurfaceCream,
                                    border = BorderStroke(
                                        width = if (chosen) 1.5.dp else 1.dp,
                                        color = if (chosen) PrimaryPlum else OutlineVariant
                                    )
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(emoji, fontSize = 18.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val cleanName = catName.trim()
                    if (cleanName.isEmpty()) {
                        onShowMessage("Nama kategori tidak boleh kosong.")
                    } else {
                        val created = CustomCategory(
                            id = "cat-${System.currentTimeMillis()}",
                            name = cleanName,
                            emoji = catEmoji,
                            type = selectedType
                        )
                        onAddCustomCategory(created)
                        selectedCategory = CategoryItem(
                            id = created.id,
                            name = created.name,
                            emoji = created.emoji,
                            accentColor = activeAccentLight
                        )
                        showAddCategoryDialog = false
                        onShowMessage("Kategori \"$cleanName\" ditambahkan.")
                    }
                }) {
                    Text("Simpan", color = PrimaryPlum)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCategoryDialog = false }) {
                    Text("Batal", color = InkVariant)
                }
            }
        )
    }
}

@Composable
private fun StepBadgeHeader(
    number: String,
    title: String,
    badgeColor: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            modifier = Modifier.size(24.dp),
            shape = CircleShape,
            color = badgeColor,
            border = BorderStroke(1.dp, OutlineVariant)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = number,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkBlack
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = InkBlack
        )
    }
}

@Composable
private fun CategoryGrid(
    categories: List<CategoryItem>,
    selectedCategory: CategoryItem,
    selectedColor: Color,
    onSelect: (CategoryItem) -> Unit
) {
    val pastelTiles = remember {
        listOf(
            PrimaryPinkLight,
            PastelButter,
            PastelMint,
            SecondarySkyLight,
            PastelLavender,
            PastelPeach
        )
    }
    val rows = categories.chunked(4)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEachIndexed { rowIndex, rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEachIndexed { colIndex, category ->
                    val isSelected = category.id == selectedCategory.id
                    val globalIndex = rowIndex * 4 + colIndex
                    val tilePastel = pastelTiles[globalIndex % pastelTiles.size]
                    val shape = RoundedCornerShape(18.dp)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(shape)
                            .clickable { onSelect(category) },
                        shape = shape,
                        color = if (isSelected) selectedColor else tilePastel,
                        border = BorderStroke(
                            width = if (isSelected) 1.8.dp else 1.dp,
                            color = if (isSelected) PrimaryPlum else OutlineVariant.copy(alpha = 0.8f)
                        )
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            if (isSelected) {
                                Surface(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(5.dp)
                                        .size(16.dp),
                                    shape = CircleShape,
                                    color = PastelButter,
                                    border = BorderStroke(1.dp, PrimaryPlum)
                                ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Outlined.Check,
                                                contentDescription = null,
                                                tint = InkBlack,
                                                modifier = Modifier.size(10.dp)
                                            )
                                        }
                                    }
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = category.emoji,
                                        fontSize = if (isSelected) 26.sp else 23.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = category.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = InkBlack,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                        }
                    }
                }
                repeat(4 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
