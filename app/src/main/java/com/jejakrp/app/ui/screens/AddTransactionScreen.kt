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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CameraAlt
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jejakrp.app.data.dummy.DummyFinanceData
import com.jejakrp.app.data.model.AccountWallet
import com.jejakrp.app.data.model.CategoryItem
import com.jejakrp.app.data.model.ReceiptScanResult
import com.jejakrp.app.data.model.Transaction
import com.jejakrp.app.data.model.TransactionType
import com.jejakrp.app.ui.components.JejakRpButton
import com.jejakrp.app.ui.components.JejakRpCard
import com.jejakrp.app.ui.components.JejakRpChip
import com.jejakrp.app.ui.components.JejakRpTextField
import com.jejakrp.app.ui.components.JejakRpTopBar
import com.jejakrp.app.ui.components.SegmentedTabs
import com.jejakrp.app.ui.theme.ErrorCoral
import com.jejakrp.app.ui.theme.ErrorRed
import com.jejakrp.app.ui.theme.InkBlack
import com.jejakrp.app.ui.theme.InkVariant
import com.jejakrp.app.ui.theme.OnPrimaryPinkDark
import com.jejakrp.app.ui.theme.OnSecondarySky
import com.jejakrp.app.ui.theme.OnSecondarySkyDark
import com.jejakrp.app.ui.theme.OutlineMuted
import com.jejakrp.app.ui.theme.PastelButter
import com.jejakrp.app.ui.theme.PastelLavender
import com.jejakrp.app.ui.theme.PastelMint
import com.jejakrp.app.ui.theme.PastelPeach
import com.jejakrp.app.ui.theme.PrimaryPink
import com.jejakrp.app.ui.theme.PrimaryPinkLight
import com.jejakrp.app.ui.theme.PrimaryPlum
import com.jejakrp.app.ui.theme.SecondarySky
import com.jejakrp.app.ui.theme.SecondarySkyLight
import com.jejakrp.app.ui.theme.SecondaryTeal
import com.jejakrp.app.ui.theme.SurfaceCream
import com.jejakrp.app.ui.theme.SurfaceWhite
import com.jejakrp.app.ui.util.formatRupiah
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    wallets: List<AccountWallet>,
    initialScanMode: Boolean = false,
    initialType: TransactionType = TransactionType.EXPENSE,
    editingTransaction: Transaction? = null,
    scannedResult: ReceiptScanResult? = null,
    onBackClick: () -> Unit,
    onProfileClick: () -> Unit,
    onOpenCameraScan: () -> Unit,
    onSaveTransaction: (transaction: Transaction, destinationWalletName: String?, navigateBack: Boolean) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val isEditMode = editingTransaction != null
    var showReceiptSection by remember {
        mutableStateOf(initialScanMode || scannedResult != null || editingTransaction?.hasReceipt == true)
    }
    var selectedType by remember { mutableStateOf(editingTransaction?.type ?: initialType) }
    var amountValue by remember {
        mutableLongStateOf(editingTransaction?.amount ?: scannedResult?.detectedTotal ?: 0L)
    }
    var selectedWallet by remember {
        mutableStateOf(
            wallets.find { it.name == editingTransaction?.walletName } ?: wallets.firstOrNull()
        )
    }
    var selectedCategory by remember {
        val all = DummyFinanceData.expenseCategories + DummyFinanceData.incomeCategories
        val targetCatId = editingTransaction?.categoryId ?: scannedResult?.items?.firstOrNull()?.categoryId
        mutableStateOf(all.find { it.id == targetCatId } ?: DummyFinanceData.expenseCategories.first())
    }
    var dateLabel by remember { mutableStateOf(editingTransaction?.dateGroup ?: "Hari Ini") }
    var selectedDateMillis by remember {
        mutableLongStateOf(editingTransaction?.createdAtMillis ?: System.currentTimeMillis())
    }
    var noteText by remember {
        mutableStateOf(
            editingTransaction?.note?.ifBlank { editingTransaction.title }
                ?: scannedResult?.let { res ->
                    res.items.firstOrNull()?.name ?: res.merchantName
                }
                ?: ""
        )
    }

    LaunchedEffect(scannedResult) {
        if (scannedResult != null && editingTransaction == null) {
            showReceiptSection = true
            selectedType = TransactionType.EXPENSE
            if (scannedResult.detectedTotal > 0L) {
                amountValue = scannedResult.detectedTotal
            }
            noteText = scannedResult.items.firstOrNull()?.name ?: scannedResult.merchantName
            val catId = scannedResult.items.firstOrNull()?.categoryId
            DummyFinanceData.expenseCategories.find { it.id == catId }?.let {
                selectedCategory = it
            }
        }
    }

    var showWalletDialog by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val activeCategories = remember(selectedType) {
        if (selectedType == TransactionType.INCOME) {
            DummyFinanceData.incomeCategories
        } else {
            DummyFinanceData.expenseCategories
        }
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
        val walletName = selectedWallet?.name ?: "Dompet Harian"
        val titleText = noteText.trim().ifEmpty { selectedCategory.name }
        return Transaction(
            id = editingTransaction?.id ?: "tx-${System.currentTimeMillis()}",
            title = titleText,
            amount = amountValue,
            type = selectedType,
            categoryId = selectedCategory.id,
            categoryName = selectedCategory.name,
            emoji = selectedCategory.emoji,
            walletName = walletName,
            dateGroup = dateLabel,
            timeLabel = editingTransaction?.timeLabel ?: "Baru saja",
            note = noteText.trim(),
            isVerified = false,
            hasReceipt = (showReceiptSection && scannedResult != null) || (editingTransaction?.hasReceipt == true),
            receiptImagePath = if (showReceiptSection) {
                scannedResult?.imageUriString ?: editingTransaction?.receiptImagePath
            } else {
                editingTransaction?.receiptImagePath
            },
            createdAtMillis = selectedDateMillis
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
                    onBackClick = onBackClick,
                    onProfileClick = onProfileClick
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
                                    amountValue = 0L
                                    noteText = ""
                                    onShowMessage("Tersimpan! Silakan catat transaksi berikutnya.")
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
            val types = TransactionType.entries
            SegmentedTabs(
                options = listOf("💸 Uang Keluar", "💰 Uang Masuk"),
                selectedIndex = types.indexOf(selectedType),
                onSelect = {
                    selectedType = types[it]
                    if (selectedType == TransactionType.INCOME) {
                        showReceiptSection = false
                    }
                },
                selectedContainerColor = activeAccentColor,
                selectedContentColor = activeTextDark,
                shadowOffset = 3.dp
            )

            // Langkah 2: Jumlah Uang (Langsung ketik atau klik nominal cepat)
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
                        border = BorderStroke(1.5.dp, InkBlack)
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
                    shape = RoundedCornerShape(14.dp),
                    color = activeAccentLight.copy(alpha = 0.55f),
                    border = BorderStroke(2.dp, InkBlack)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = activeAccentColor,
                            border = BorderStroke(1.5.dp, InkBlack)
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

                Spacer(modifier = Modifier.height(10.dp))

                // Pilihan cepat nominal warna-warni pastel
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val presets = listOf(
                        Triple(10_000L, "+10rb", PastelButter),
                        Triple(25_000L, "+25rb", PastelMint),
                        Triple(50_000L, "+50rb", SecondarySkyLight),
                        Triple(100_000L, "+100rb", PrimaryPinkLight)
                    )
                    presets.forEach { (value, label, chipColor) ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .clickable { amountValue += value },
                            shape = RoundedCornerShape(50),
                            color = chipColor,
                            border = BorderStroke(1.5.dp, InkBlack)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkBlack
                                )
                            }
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { amountValue = 0L },
                        shape = RoundedCornerShape(50),
                        color = ErrorCoral,
                        border = BorderStroke(1.5.dp, InkBlack)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Reset",
                                style = MaterialTheme.typography.labelSmall,
                                color = ErrorRed
                            )
                        }
                    }
                }
            }

            // Langkah 3: Keterangan / Untuk Apa
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StepBadgeHeader(
                        number = "2",
                        title = "Keterangan",
                        badgeColor = PastelButter
                    )
                    if (isExpense) {
                        JejakRpChip(
                            label = if (showReceiptSection) "Tutup Scan" else "📷 Scan Struk",
                            onClick = {
                                if (scannedResult == null && !showReceiptSection) {
                                    onOpenCameraScan()
                                } else {
                                    showReceiptSection = !showReceiptSection
                                }
                            },
                            unselectedColor = if (showReceiptSection) ErrorCoral else PastelLavender,
                            unselectedTextColor = InkBlack,
                            shadowOffset = 1.5.dp
                        )
                    }
                }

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

            // Kartu hasil scan struk (hanya tampil bila pengguna memakai Scan Struk)
            if (showReceiptSection && isExpense) {
                JejakRpCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = PrimaryPinkLight,
                    shadowOffset = 3.dp,
                    cornerRadius = 16.dp,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🧾 Hasil Scan Struk",
                            style = MaterialTheme.typography.titleSmall,
                            color = OnPrimaryPinkDark
                        )
                        JejakRpChip(
                            label = "Foto Ulang",
                            onClick = onOpenCameraScan,
                            unselectedColor = SurfaceWhite,
                            shadowOffset = 1.5.dp,
                            leadingContent = {
                                Icon(
                                    imageVector = Icons.Outlined.CameraAlt,
                                    contentDescription = null,
                                    tint = InkBlack,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val receiptItems = scannedResult?.items.orEmpty()
                    val receiptTotal = scannedResult?.detectedTotal ?: receiptItems.sumOf { it.amount }
                    val receiptMerchant = scannedResult?.merchantName ?: ""

                    if (receiptItems.isEmpty() && receiptTotal == 0L) {
                        JejakRpCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = SurfaceWhite,
                            shadowOffset = 2.dp,
                            contentPadding = PaddingValues(10.dp),
                            onClick = onOpenCameraScan
                        ) {
                            Text(
                                text = "Ketuk Foto Ulang untuk memindai struk belanja.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkVariant
                            )
                        }
                    } else {
                        JejakRpCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = SurfaceWhite,
                            shadowOffset = 2.dp,
                            cornerRadius = 12.dp,
                            contentPadding = PaddingValues(10.dp),
                            onClick = {
                                amountValue = receiptTotal
                                noteText = receiptItems.firstOrNull()?.name ?: receiptMerchant
                                onShowMessage("Total struk diterapkan: ${formatRupiah(receiptTotal)}")
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "✅ Total: ${formatRupiah(receiptTotal)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SecondaryTeal
                                    )
                                    Text(
                                        text = "${receiptItems.size} barang • $receiptMerchant",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OutlineMuted
                                    )
                                }
                                Surface(
                                    modifier = Modifier.size(22.dp),
                                    shape = CircleShape,
                                    color = SecondarySky,
                                    border = BorderStroke(1.5.dp, InkBlack)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.Check,
                                            contentDescription = null,
                                            tint = OnSecondarySky,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }

                            if (receiptItems.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                HorizontalDivider(thickness = 1.dp, color = InkBlack.copy(alpha = 0.15f))
                                Spacer(modifier = Modifier.height(6.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    receiptItems.forEach { item ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable {
                                                    amountValue = item.amount
                                                    noteText = item.name
                                                    DummyFinanceData.expenseCategories
                                                        .find { it.id == item.categoryId }
                                                        ?.let { selectedCategory = it }
                                                    onShowMessage("Dipilih: ${item.name}")
                                                }
                                                .padding(vertical = 2.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${item.emoji} ${item.name}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = InkBlack,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = formatRupiah(item.amount),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ErrorRed
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Langkah 4: Pilih Kategori
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StepBadgeHeader(
                    number = "3",
                    title = "Pilih Kategori",
                    badgeColor = PastelMint
                )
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
                                border = BorderStroke(1.5.dp, InkBlack)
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
                        onClick = { showWalletDialog = true }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(34.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = PastelMint,
                                border = BorderStroke(1.5.dp, InkBlack)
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
                                    text = selectedWallet?.name ?: "Dompet Harian",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InkBlack,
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
                            text = "Belum ada kantong tersimpan. Transaksi dicatat ke Dompet Harian.",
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
                }
            },
            confirmButton = {
                TextButton(onClick = { showWalletDialog = false }) {
                    Text("Tutup", color = PrimaryPlum)
                }
            }
        )
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val millis = datePickerState.selectedDateMillis
                    if (millis != null) {
                        val formatter = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID"))
                        dateLabel = formatter.format(Date(millis))
                        selectedDateMillis = millis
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
}

private object ThousandSeparatorTransformation : VisualTransformation {
    private val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))

    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        if (digits.isEmpty()) {
            return TransformedText(AnnotatedString(""), OffsetMapping.Identity)
        }
        val number = digits.toLongOrNull() ?: return TransformedText(text, OffsetMapping.Identity)
        val formatted = formatter.format(number)

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val safeOffset = offset.coerceIn(0, digits.length)
                if (safeOffset == 0) return 0
                var digitCount = 0
                for (i in formatted.indices) {
                    if (formatted[i].isDigit()) {
                        digitCount++
                        if (digitCount == safeOffset) return i + 1
                    }
                }
                return formatted.length
            }

            override fun transformedToOriginal(offset: Int): Int {
                val safeOffset = offset.coerceIn(0, formatted.length)
                var digitCount = 0
                for (i in 0 until safeOffset) {
                    if (formatted[i].isDigit()) digitCount++
                }
                return digitCount.coerceIn(0, digits.length)
            }
        }
        return TransformedText(AnnotatedString(formatted), offsetMapping)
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
            border = BorderStroke(1.5.dp, InkBlack)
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
                    val shape = RoundedCornerShape(16.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .padding(end = 3.dp, bottom = 3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .offset(x = 3.dp, y = 3.dp)
                                .background(InkBlack, shape)
                        )
                        Surface(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(shape)
                                .clickable { onSelect(category) },
                            shape = shape,
                            color = if (isSelected) selectedColor else tilePastel,
                            border = BorderStroke(if (isSelected) 2.5.dp else 2.dp, InkBlack)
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
                                        border = BorderStroke(1.2.dp, InkBlack)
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
                }
                repeat(4 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
