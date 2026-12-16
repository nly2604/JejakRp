package com.jejakrp.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PostAdd
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.jejakrp.app.ui.theme.ErrorCoral
import com.jejakrp.app.ui.theme.ErrorRed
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
import com.jejakrp.app.ui.theme.SecondaryTeal
import com.jejakrp.app.ui.theme.SurfaceCream
import com.jejakrp.app.ui.theme.SurfaceLow
import com.jejakrp.app.ui.theme.SurfaceWhite
import com.jejakrp.app.ui.theme.isBoldUiStyle
import com.jejakrp.app.ui.theme.neoBrutalShadow
import com.jejakrp.app.ui.util.DateTimeUtils
import com.jejakrp.app.ui.util.ThousandSeparatorTransformation
import com.jejakrp.app.ui.util.formatRupiah
import com.jejakrp.app.ui.util.formatSignedRupiah
import kotlinx.coroutines.launch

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
    onSaveTransaction: (transaction: Transaction, destinationWalletName: String?, navigateBack: Boolean) -> Unit = { _, _, _ -> },
    onSaveTransactionsBatch: (List<Transaction>) -> Unit = { list ->
        list.forEachIndexed { idx, tx -> onSaveTransaction(tx, null, idx == list.lastIndex) }
    },
    onShowMessage: (String) -> Unit
) {
    val isBold = isBoldUiStyle()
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

    val draftTransactions = remember { mutableStateListOf<Transaction>() }
    var editingDraftId by remember { mutableStateOf<String?>(null) }
    var draftSeq by remember { mutableIntStateOf(0) }
    var showDiscardDraftsDialog by remember { mutableStateOf(false) }

    val localSnackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    fun showLocalMessage(message: String) {
        coroutineScope.launch {
            localSnackbarHostState.currentSnackbarData?.dismiss()
            localSnackbarHostState.showSnackbar(message)
        }
    }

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

    fun resetFormForNextEntry() {
        editingDraftId = null
        amountValue = 0L
        noteText = ""
        val nowMillis = System.currentTimeMillis()
        selectedDateMillis = nowMillis
        dateLabel = DateTimeUtils.formatRelativeDateLabel(nowMillis)
    }

    fun loadDraftIntoForm(draft: Transaction) {
        editingDraftId = draft.id
        selectedType = draft.type
        amountValue = draft.amount
        noteText = draft.note
        selectedDateMillis = draft.createdAtMillis
        dateLabel = DateTimeUtils.formatRelativeDateLabel(draft.createdAtMillis)
        wallets.find { it.name == draft.walletName }?.let { selectedWallet = it }

        val targetCategories = if (draft.type == TransactionType.INCOME) {
            DummyFinanceData.incomeCategories
        } else {
            DummyFinanceData.expenseCategories
        } + customCategories.filter { it.type == draft.type }.map { c ->
            CategoryItem(
                id = c.id,
                name = c.name,
                emoji = c.emoji,
                accentColor = if (draft.type == TransactionType.INCOME) SecondarySkyLight else PrimaryPinkLight
            )
        }
        selectedCategory = targetCategories.find { it.id == draft.categoryId } ?: targetCategories.first()
    }

    fun handleBackAction() {
        if (!isEditMode && draftTransactions.isNotEmpty()) {
            showDiscardDraftsDialog = true
        } else {
            onBackClick()
        }
    }

    BackHandler {
        handleBackAction()
    }

    fun buildTransaction(txId: String? = null): Transaction? {
        if (amountValue <= 0L) {
            showLocalMessage("Masukkan jumlah uang lebih dari Rp 0.")
            return null
        }
        val wallet = selectedWallet
        if (wallet == null) {
            showLocalMessage("Buat atau pilih kantong terlebih dahulu sebelum mencatat transaksi.")
            if (wallets.isEmpty()) {
                showCreateWalletDialog = true
            } else {
                showWalletDialog = true
            }
            return null
        }
        if (editingTransaction != null) {
            val oldWallet = wallets.find { it.name == editingTransaction.walletName }
            if (oldWallet == null && (
                    wallet.name != editingTransaction.walletName ||
                        amountValue != editingTransaction.amount ||
                        selectedType != editingTransaction.type
                    )
            ) {
                showLocalMessage("Kantong asal \"${editingTransaction.walletName}\" sudah dihapus sehingga nominal/kantong tidak dapat diubah.")
                return null
            }
        }
        val walletName = wallet.name
        val titleText = noteText.trim().ifEmpty { selectedCategory.name }
        val txMillis = selectedDateMillis
        return Transaction(
            id = txId ?: editingTransaction?.id ?: "tx-${System.currentTimeMillis()}-${draftSeq++}",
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
        snackbarHost = { SnackbarHost(hostState = localSnackbarHostState) },
        topBar = {
            Box(modifier = Modifier.statusBarsPadding()) {
                JejakRpTopBar(
                    title = screenTitle,
                    showBackButton = true,
                    onBackClick = ::handleBackAction,
                    leadingEmoji = "📝"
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
                                text = if (editingDraftId != null) "Simpan Draft" else "Lagi",
                                onClick = {
                                    val targetDraftId = editingDraftId
                                    val tx = buildTransaction(txId = targetDraftId) ?: return@JejakRpButton
                                    if (targetDraftId != null) {
                                        val idx = draftTransactions.indexOfFirst { it.id == targetDraftId }
                                        if (idx >= 0) {
                                            draftTransactions[idx] = tx
                                        } else {
                                            draftTransactions.add(0, tx)
                                        }
                                        resetFormForNextEntry()
                                        showLocalMessage("Draft diperbarui (${draftTransactions.size} item di antrean).")
                                    } else {
                                        draftTransactions.add(0, tx)
                                        resetFormForNextEntry()
                                        showLocalMessage("Ditambahkan ke draft (${draftTransactions.size} item). Ketuk Simpan untuk menyimpan.")
                                    }
                                },
                                modifier = Modifier.weight(0.95f),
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
                        val saveButtonText = when {
                            isEditMode -> "Simpan Perubahan"
                            draftTransactions.isNotEmpty() && editingDraftId != null ->
                                "Simpan Semua (${draftTransactions.size})"
                            draftTransactions.isNotEmpty() && amountValue > 0L ->
                                "Simpan (${draftTransactions.size + 1})"
                            draftTransactions.isNotEmpty() ->
                                "Simpan Semua (${draftTransactions.size})"
                            isExpense -> "Simpan Pengeluaran"
                            else -> "Simpan Pemasukan"
                        }
                        JejakRpButton(
                            text = saveButtonText,
                            onClick = {
                                if (isEditMode) {
                                    val tx = buildTransaction() ?: return@JejakRpButton
                                    onSaveTransactionsBatch(listOf(tx))
                                } else {
                                    val targetDraftId = editingDraftId
                                    if (targetDraftId != null) {
                                        val updated = buildTransaction(txId = targetDraftId) ?: return@JejakRpButton
                                        val idx = draftTransactions.indexOfFirst { it.id == targetDraftId }
                                        if (idx >= 0) {
                                            draftTransactions[idx] = updated
                                        } else {
                                            draftTransactions.add(0, updated)
                                        }
                                        editingDraftId = null
                                        onSaveTransactionsBatch(draftTransactions.reversed())
                                    } else if (draftTransactions.isNotEmpty() && amountValue == 0L) {
                                        onSaveTransactionsBatch(draftTransactions.reversed())
                                    } else {
                                        val tx = buildTransaction() ?: return@JejakRpButton
                                        onSaveTransactionsBatch(draftTransactions.reversed() + tx)
                                    }
                                }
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
                .consumeWindowInsets(innerPadding)
                .imePadding()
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

            // Daftar Draft Sementara (scrollable, muncul saat sudah klik + Lagi)
            if (!isEditMode && draftTransactions.isNotEmpty()) {
                DraftTransactionsCard(
                    drafts = draftTransactions,
                    editingDraftId = editingDraftId,
                    onEditDraft = ::loadDraftIntoForm,
                    onDeleteDraft = { draft ->
                        draftTransactions.removeAll { it.id == draft.id }
                        if (editingDraftId == draft.id) {
                            resetFormForNextEntry()
                        }
                        showLocalMessage("Draft \"${draft.title}\" dihapus.")
                    },
                    onCancelEdit = ::resetFormForNextEntry
                )
            }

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
                        border = BorderStroke(
                            width = if (isBold) 1.6.dp else 1.dp,
                            color = if (isBold) InkBlack else OutlineVariant
                        )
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
                    border = BorderStroke(
                        width = if (isBold) 2.dp else 1.2.dp,
                        color = if (isBold) InkBlack else PrimaryPlum.copy(alpha = 0.3f)
                    )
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
                            border = BorderStroke(
                                width = if (isBold) 1.6.dp else 1.dp,
                                color = if (isBold) InkBlack else OutlineVariant
                            )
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
                                border = BorderStroke(
                                    width = if (isBold) 1.6.dp else 1.dp,
                                    color = if (isBold) InkBlack else OutlineVariant
                                )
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
                                border = BorderStroke(
                                    width = if (isBold) 1.6.dp else 1.dp,
                                    color = if (isBold) InkBlack else OutlineVariant
                                )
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
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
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
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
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
                                    width = when {
                                        isBold && selectedIcon -> 2.dp
                                        isBold -> 1.5.dp
                                        selectedIcon -> 1.5.dp
                                        else -> 1.dp
                                    },
                                    color = when {
                                        isBold -> InkBlack
                                        selectedIcon -> PrimaryPlum
                                        else -> OutlineVariant
                                    }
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
                                    width = if (colorIndex == idx) 2.2.dp else if (isBold) 1.5.dp else 1.dp,
                                    color = if (isBold) InkBlack else if (colorIndex == idx) PrimaryPlum else OutlineVariant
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
                        showLocalMessage("Nama kantong tidak boleh kosong.")
                    } else if (wallets.any { it.name.equals(cleanName, ignoreCase = true) }) {
                        showLocalMessage("Nama kantong \"$cleanName\" sudah ada.")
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
                        showLocalMessage("Kantong \"$cleanName\" berhasil dibuat.")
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
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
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
                                        width = if (chosen) (if (isBold) 2.dp else 1.5.dp) else if (isBold) 1.5.dp else 1.dp,
                                        color = if (isBold) InkBlack else if (chosen) PrimaryPlum else OutlineVariant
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
                        showLocalMessage("Nama kategori tidak boleh kosong.")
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
                        showLocalMessage("Kategori \"$cleanName\" ditambahkan.")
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

    if (showDiscardDraftsDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDraftsDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Text("Buang Daftar Draft?", style = MaterialTheme.typography.titleMedium, color = InkBlack)
            },
            text = {
                Text(
                    text = "Masih ada ${draftTransactions.size} catatan di daftar draft yang belum disimpan. Keluar tanpa menyimpan?",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkVariant
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showDiscardDraftsDialog = false
                    onBackClick()
                }) {
                    Text("Ya, Keluar", color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDraftsDialog = false }) {
                    Text("Batal", color = InkVariant)
                }
            }
        )
    }
}

@Composable
private fun DraftTransactionsCard(
    drafts: List<Transaction>,
    editingDraftId: String?,
    onEditDraft: (Transaction) -> Unit,
    onDeleteDraft: (Transaction) -> Unit,
    onCancelEdit: () -> Unit
) {
    JejakRpCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = SurfaceWhite,
        borderWidth = 2.dp,
        shadowOffset = 3.dp,
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "📝 Daftar Draft (${drafts.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = InkBlack
                )
                Text(
                    text = if (editingDraftId != null) {
                        "Sedang mengubah salah satu draft di form"
                    } else {
                        "Belum disimpan • Ketuk item untuk ubah"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = InkVariant
                )
            }
            if (editingDraftId != null) {
                JejakRpChip(
                    label = "Batal Edit",
                    selected = true,
                    onClick = onCancelEdit,
                    selectedColor = PastelButter,
                    selectedTextColor = InkBlack,
                    shadowOffset = 1.5.dp,
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = null,
                            tint = InkBlack,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 176.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            drafts.forEach { draft ->
                val isBoldDraft = isBoldUiStyle()
                val isEditingThis = draft.id == editingDraftId
                val isIncome = draft.type == TransactionType.INCOME
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onEditDraft(draft) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isEditingThis) PastelButter.copy(alpha = 0.7f) else SurfaceLow,
                    border = BorderStroke(
                        width = if (isEditingThis) (if (isBoldDraft) 2.2.dp else 1.6.dp) else if (isBoldDraft) 1.6.dp else 1.dp,
                        color = if (isBoldDraft) InkBlack else if (isEditingThis) PrimaryPlum else OutlineVariant.copy(alpha = 0.85f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                modifier = Modifier.size(32.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = if (isIncome) SecondarySkyLight else PrimaryPinkLight,
                                border = BorderStroke(
                                    width = if (isBoldDraft) 1.5.dp else 1.dp,
                                    color = if (isBoldDraft) InkBlack else OutlineVariant.copy(alpha = 0.75f)
                                )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = draft.emoji, fontSize = 15.sp)
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = draft.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = InkBlack,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${draft.categoryName} • ${draft.walletName} • ${draft.dateGroup}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = formatSignedRupiah(draft.amount, isIncome),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isIncome) SecondaryTeal else ErrorRed
                            )
                            IconButton(
                                onClick = { onEditDraft(draft) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Ubah draft",
                                    tint = PrimaryPlum,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            IconButton(
                                onClick = { onDeleteDraft(draft) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Hapus draft",
                                    tint = ErrorRed,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepBadgeHeader(
    number: String,
    title: String,
    badgeColor: Color
) {
    val isBold = isBoldUiStyle()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            modifier = Modifier.size(24.dp),
            shape = CircleShape,
            color = badgeColor,
            border = BorderStroke(
                width = if (isBold) 1.6.dp else 1.dp,
                color = if (isBold) InkBlack else OutlineVariant
            )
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
    val isBold = isBoldUiStyle()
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
                    val shape = RoundedCornerShape(14.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (isBold) Modifier.neoBrutalShadow(
                                    offset = if (isSelected) 3.dp else 2.dp,
                                    cornerRadius = 14.dp
                                )
                                else Modifier
                            ),
                        propagateMinConstraints = true
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp)
                                .clip(shape)
                                .clickable { onSelect(category) },
                            shape = shape,
                            color = if (isSelected) selectedColor else tilePastel,
                            border = BorderStroke(
                                width = when {
                                    isBold && isSelected -> 2.4.dp
                                    isBold -> 1.8.dp
                                    isSelected -> 1.8.dp
                                    else -> 1.dp
                                },
                                color = if (isBold) InkBlack else if (isSelected) PrimaryPlum else OutlineVariant.copy(alpha = 0.8f)
                            )
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                if (isSelected) {
                                    Surface(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(14.dp),
                                        shape = CircleShape,
                                        color = PastelButter,
                                        border = BorderStroke(
                                            width = if (isBold) 1.5.dp else 1.dp,
                                            color = if (isBold) InkBlack else PrimaryPlum
                                        )
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Outlined.Check,
                                                contentDescription = null,
                                                tint = InkBlack,
                                                modifier = Modifier.size(9.dp)
                                            )
                                        }
                                    }
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 4.dp, vertical = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = category.emoji,
                                        fontSize = if (isSelected) 18.sp else 16.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = category.name,
                                        style = MaterialTheme.typography.labelSmall,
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
