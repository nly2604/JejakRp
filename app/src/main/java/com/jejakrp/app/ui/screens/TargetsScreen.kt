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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jejakrp.app.data.model.AccountWallet
import com.jejakrp.app.data.model.SavingsTarget
import com.jejakrp.app.data.model.calculateRefundableByWallet
import com.jejakrp.app.ui.components.JejakRpButton
import com.jejakrp.app.ui.components.JejakRpCard
import com.jejakrp.app.ui.components.JejakRpChip
import com.jejakrp.app.ui.components.JejakRpTextField
import com.jejakrp.app.ui.components.JejakRpTopBar
import com.jejakrp.app.ui.theme.ErrorCoral
import com.jejakrp.app.ui.theme.ErrorRed
import com.jejakrp.app.ui.theme.InkBlack
import com.jejakrp.app.ui.theme.InkVariant
import com.jejakrp.app.ui.theme.OnErrorCoral
import com.jejakrp.app.ui.theme.OnPrimaryPinkDark
import com.jejakrp.app.ui.theme.OutlineMuted
import com.jejakrp.app.ui.theme.OutlineVariant
import com.jejakrp.app.ui.theme.PastelButter
import com.jejakrp.app.ui.theme.PrimaryPink
import com.jejakrp.app.ui.theme.PrimaryPinkLight
import com.jejakrp.app.ui.theme.PrimaryPlum
import com.jejakrp.app.ui.theme.SecondarySky
import com.jejakrp.app.ui.theme.SecondarySkyLight
import com.jejakrp.app.ui.theme.SecondaryTeal
import com.jejakrp.app.ui.theme.SurfaceContainer
import com.jejakrp.app.ui.theme.SurfaceCream
import com.jejakrp.app.ui.theme.SurfaceLow
import com.jejakrp.app.ui.theme.SurfaceWhite
import com.jejakrp.app.ui.theme.isBoldUiStyle
import com.jejakrp.app.ui.util.DateTimeUtils
import com.jejakrp.app.ui.util.ThousandSeparatorTransformation
import com.jejakrp.app.ui.util.formatRupiah
import kotlin.math.roundToInt

private val targetEmojiOptions = listOf("🎯", "📱", "✈️", "🏍️", "🏠", "🎓", "💍", "🚨", "💻", "✨")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TargetsScreen(
    targets: List<SavingsTarget>,
    wallets: List<AccountWallet> = emptyList(),
    onBackClick: () -> Unit,
    onAddContribution: (targetId: String, amount: Long, sourceWalletName: String?) -> Unit,
    onCreateTarget: (SavingsTarget) -> Unit,
    onEditTarget: (SavingsTarget) -> Unit,
    onWithdrawFromTarget: (targetId: String, amount: Long, destinationWalletName: String?, note: String) -> Unit = { _, _, _, _ -> },
    onDeleteTarget: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val isBold = isBoldUiStyle()
    var depositTarget by remember { mutableStateOf<SavingsTarget?>(null) }
    var editingTarget by remember { mutableStateOf<SavingsTarget?>(null) }
    var deletingTarget by remember { mutableStateOf<SavingsTarget?>(null) }
    var showNewTargetDialog by remember { mutableStateOf(false) }
    var expandedHistoryTargetIds by remember { mutableStateOf(setOf<String>()) }

    val totalSaved = targets.sumOf { it.currentAmount }
    val totalGoal = targets.sumOf { it.targetAmount }

    Scaffold(
        containerColor = SurfaceCream,
        topBar = {
            Box(modifier = Modifier.statusBarsPadding()) {
                JejakRpTopBar(
                    title = "Target Tabungan",
                    showBackButton = true,
                    onBackClick = onBackClick
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                JejakRpCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = PrimaryPink,
                    shadowOffset = 4.dp,
                    cornerRadius = 20.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Text(
                        text = "TOTAL TABUNGAN TARGET",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnPrimaryPinkDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatRupiah(totalSaved),
                        style = MaterialTheme.typography.displaySmall,
                        color = InkBlack
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Dari total impian ${formatRupiah(totalGoal)} (${targets.size} target aktif)",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnPrimaryPinkDark
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🎯 Daftar Impianmu",
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkBlack
                    )
                    JejakRpChip(
                        label = "+ Target Baru",
                        selected = true,
                        onClick = { showNewTargetDialog = true },
                        selectedColor = SecondarySky,
                        selectedTextColor = InkBlack,
                        shadowOffset = 2.dp
                    )
                }
            }

            if (targets.isEmpty()) {
                item {
                    JejakRpCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = SurfaceWhite,
                        shadowOffset = 3.dp,
                        contentPadding = PaddingValues(18.dp),
                        onClick = { showNewTargetDialog = true }
                    ) {
                        Text(
                            text = "Belum ada target tabungan",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkBlack
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Buat target tabungan pertamamu sekarang.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkVariant
                        )
                    }
                }
            }

            items(targets, key = { it.id }) { target ->
                val progress = if (target.targetAmount > 0) {
                    (target.currentAmount.toFloat() / target.targetAmount).coerceIn(0f, 1f)
                } else 0f
                val percent = (progress * 100f).roundToInt()

                JejakRpCard(
                    modifier = Modifier.fillMaxWidth(),
                    shadowOffset = 3.5.dp,
                    contentPadding = PaddingValues(16.dp)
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
                                color = target.accentColor,
                                border = BorderStroke(
                                    width = if (isBold) 2.dp else 1.dp,
                                    color = if (isBold) InkBlack else OutlineVariant
                                )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = target.emoji, fontSize = 19.sp)
                                }
                            }
                            Column {
                                Text(
                                    text = target.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkBlack
                                )
                                Text(
                                    text = "Target: ${target.deadlineLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkVariant
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { editingTarget = target },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Ubah target",
                                    tint = InkBlack,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = { deletingTarget = target },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Hapus target",
                                    tint = ErrorRed,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatRupiah(target.currentAmount),
                            style = MaterialTheme.typography.titleSmall,
                            color = SecondaryTeal
                        )
                        Text(
                            text = "$percent% dari ${formatRupiah(target.targetAmount)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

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
                                    .fillMaxWidth(progress)
                                    .fillMaxHeight()
                                    .background(target.accentColor, RoundedCornerShape(50))
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (target.currentAmount >= target.targetAmount) {
                        JejakRpChip(
                            label = "🎉 Target Tercapai!",
                            selected = true,
                            selectedColor = SecondarySkyLight,
                            selectedTextColor = InkBlack,
                            shadowOffset = 2.dp
                        )
                    } else {
                        JejakRpButton(
                            text = "Nabung Sekarang",
                            onClick = { depositTarget = target },
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = PrimaryPinkLight,
                            contentColor = OnPrimaryPinkDark,
                            shadowOffset = 2.5.dp,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = null,
                                    tint = OnPrimaryPinkDark,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val sortedContributions = remember(target.contributions) {
                        target.contributions.sortedByDescending { it.createdAtMillis }
                    }
                    val isHistoryExpanded = expandedHistoryTargetIds.contains(target.id)
                    val visibleContributions = if (isHistoryExpanded) {
                        sortedContributions
                    } else {
                        sortedContributions.take(3)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = null,
                                tint = InkVariant,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Riwayat Nabung (${sortedContributions.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkBlack
                            )
                        }
                        if (sortedContributions.size > 3) {
                            Text(
                                text = if (isHistoryExpanded) "Tutup" else "Lihat semua (${sortedContributions.size})",
                                style = MaterialTheme.typography.labelSmall,
                                color = PrimaryPlum,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable {
                                        expandedHistoryTargetIds = if (isHistoryExpanded) {
                                            expandedHistoryTargetIds - target.id
                                        } else {
                                            expandedHistoryTargetIds + target.id
                                        }
                                    }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    if (sortedContributions.isEmpty()) {
                        Text(
                            text = if (target.currentAmount > 0L) {
                                "Setoran sebelumnya belum memiliki catatan tanggal & jam."
                            } else {
                                "Belum ada riwayat nabung."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = OutlineMuted
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            visibleContributions.forEach { entry ->
                                val dateStr = DateTimeUtils.formatDateShort(entry.createdAtMillis)
                                val timeStr = DateTimeUtils.formatTimeLabel(entry.createdAtMillis)
                                val sourceStr = if (entry.isWithdrawal) {
                                    val destLabel = if (!entry.sourceWalletName.isNullOrBlank()) {
                                        "Ke ${entry.sourceWalletName} • Ambil Tabungan"
                                    } else {
                                        "Ambil uang tabungan"
                                    }
                                    if (entry.note.isNotBlank()) "$destLabel (${entry.note})" else destLabel
                                } else {
                                    if (!entry.sourceWalletName.isNullOrBlank()) {
                                        "Dari ${entry.sourceWalletName} • Pemindahan Saldo"
                                    } else {
                                        "Catat saja (tanpa kantong)"
                                    }
                                }
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    color = SurfaceLow,
                                    border = BorderStroke(
                                        width = if (isBold) 1.5.dp else 1.dp,
                                        color = if (isBold) InkBlack else InkBlack.copy(alpha = 0.2f)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = "$dateStr • $timeStr",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = InkBlack
                                            )
                                            Text(
                                                text = sourceStr,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = InkVariant
                                            )
                                        }
                                        Text(
                                            text = if (entry.isWithdrawal) "-${formatRupiah(entry.amount)}" else "+${formatRupiah(entry.amount)}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (entry.isWithdrawal) ErrorRed else SecondaryTeal
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    // Dialog Tambah Setoran
    depositTarget?.let { target ->
        val remainingNeeded = (target.targetAmount - target.currentAmount).coerceAtLeast(0L)
        var amountInput by remember(target.id) { mutableStateOf("") }
        var selectedSourceWallet by remember(target.id) { mutableStateOf<AccountWallet?>(null) }
        AlertDialog(
            onDismissRequest = { depositTarget = null },
            containerColor = SurfaceWhite,
            title = {
                Text("Nabung ke ${target.title}", style = MaterialTheme.typography.titleMedium, color = InkBlack)
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Sisa kebutuhan target: ${formatRupiah(remainingNeeded)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkVariant
                    )
                    JejakRpTextField(
                        value = amountInput,
                        onValueChange = { txt -> amountInput = txt.filter { it.isDigit() }.take(11) },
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
                    if (wallets.isNotEmpty()) {
                        Text(
                            text = "Sumber Dana (Opsional — memotong saldo & tercatat di riwayat):",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkVariant
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            JejakRpCard(
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = if (selectedSourceWallet == null) PrimaryPinkLight else SurfaceWhite,
                                shadowOffset = 1.5.dp,
                                cornerRadius = 10.dp,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                onClick = { selectedSourceWallet = null }
                            ) {
                                Text(
                                    text = "Nabung terpisah (tidak potong saldo kantong)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkBlack
                                )
                            }
                            wallets.forEach { wallet ->
                                val isSelected = selectedSourceWallet?.id == wallet.id
                                JejakRpCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    containerColor = if (isSelected) PrimaryPinkLight else SurfaceWhite,
                                    shadowOffset = 1.5.dp,
                                    cornerRadius = 10.dp,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    onClick = { selectedSourceWallet = wallet }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(wallet.name, style = MaterialTheme.typography.labelSmall, color = InkBlack)
                                        Text(formatRupiah(wallet.balance), style = MaterialTheme.typography.labelSmall, color = InkVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val value = amountInput.toLongOrNull() ?: 0L
                    val sourceWallet = selectedSourceWallet
                    when {
                        value <= 0L -> onShowMessage("Nominal harus lebih dari 0.")
                        value > remainingNeeded -> {
                            onShowMessage("Nominal melebihi sisa kebutuhan target (${formatRupiah(remainingNeeded)}).")
                        }
                        sourceWallet != null && value > sourceWallet.balance -> {
                            onShowMessage("Saldo kantong \"${sourceWallet.name}\" (${formatRupiah(sourceWallet.balance)}) tidak mencukupi.")
                        }
                        else -> {
                            onAddContribution(target.id, value, sourceWallet?.name)
                            onShowMessage("Berhasil menabung ${formatRupiah(value)} ke ${target.title}!")
                            depositTarget = null
                        }
                    }
                }) {
                    Text("Simpan", color = PrimaryPlum)
                }
            },
            dismissButton = {
                TextButton(onClick = { depositTarget = null }) {
                    Text("Batal", color = InkVariant)
                }
            }
        )
    }

    // Dialog Buat Target Baru
    if (showNewTargetDialog) {
        var titleInput by remember { mutableStateOf("") }
        var goalInput by remember { mutableStateOf("") }
        var selectedEmoji by remember { mutableStateOf(targetEmojiOptions.first()) }
        var deadlineMillis by remember { mutableStateOf<Long?>(null) }
        var showCreateDatePicker by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showNewTargetDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Text("Target Tabungan Baru 🎯", style = MaterialTheme.typography.titleMedium, color = InkBlack)
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    JejakRpTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        placeholder = "Nama target (mis. Liburan Bali)"
                    )
                    JejakRpTextField(
                        value = goalInput,
                        onValueChange = { txt -> goalInput = txt.filter { it.isDigit() }.take(11) },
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
                    JejakRpCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = SurfaceCream,
                        shadowOffset = 2.dp,
                        cornerRadius = 12.dp,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        onClick = { showCreateDatePicker = true }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Batas Waktu Target", style = MaterialTheme.typography.labelSmall, color = InkVariant)
                                Text(
                                    text = deadlineMillis?.let { DateTimeUtils.formatDateShort(it) } ?: "Pilih batas waktu",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (deadlineMillis == null) OutlineMuted else InkBlack
                                )
                            }
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = "Pilih tanggal",
                                tint = InkBlack,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text("Pilih Ikon:", style = MaterialTheme.typography.labelSmall, color = InkVariant)
                    targetEmojiOptions.chunked(5).forEach { rowEmojis ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowEmojis.forEach { emoji ->
                                val chosen = emoji == selectedEmoji
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { selectedEmoji = emoji },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (chosen) PrimaryPinkLight else SurfaceCream,
                                    border = BorderStroke(
                                        width = if (chosen) (if (isBold) 2.dp else 1.5.dp) else if (isBold) 1.5.dp else 1.dp,
                                        color = if (isBold) InkBlack else if (chosen) PrimaryPlum else OutlineVariant
                                    )
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 5.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(emoji, fontSize = 16.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val goalVal = goalInput.toLongOrNull() ?: 0L
                    val chosenDeadline = deadlineMillis
                    if (titleInput.isBlank() || goalVal <= 0L) {
                        onShowMessage("Isi nama target dan nominal yang valid.")
                    } else if (chosenDeadline == null) {
                        onShowMessage("Pilih batas waktu target terlebih dahulu.")
                    } else {
                        onCreateTarget(
                            SavingsTarget(
                                id = "tg-${System.currentTimeMillis()}",
                                title = titleInput.trim(),
                                emoji = selectedEmoji,
                                currentAmount = 0L,
                                targetAmount = goalVal,
                                deadlineLabel = DateTimeUtils.formatDateShort(chosenDeadline),
                                accentColor = SecondarySky
                            )
                        )
                        showNewTargetDialog = false
                        onShowMessage("Target baru ditambahkan!")
                    }
                }) {
                    Text("Buat Target", color = PrimaryPlum)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewTargetDialog = false }) {
                    Text("Batal", color = InkVariant)
                }
            }
        )

        if (showCreateDatePicker) {
            val datePickerState = rememberDatePickerState(initialSelectedDateMillis = deadlineMillis)
            DatePickerDialog(
                onDismissRequest = { showCreateDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let {
                            deadlineMillis = DateTimeUtils.combineDateWithTime(it)
                        }
                        showCreateDatePicker = false
                    }) {
                        Text("Pilih", color = PrimaryPlum)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCreateDatePicker = false }) {
                        Text("Batal", color = InkVariant)
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
    }

    // Dialog Edit Target
    editingTarget?.let { target ->
        var titleInput by remember(target.id) { mutableStateOf(target.title) }
        var goalInput by remember(target.id) { mutableStateOf(target.targetAmount.toString()) }
        var selectedEmoji by remember(target.id) { mutableStateOf(target.emoji) }
        var deadlineInput by remember(target.id) { mutableStateOf(target.deadlineLabel) }
        var showEditDatePicker by remember(target.id) { mutableStateOf(false) }
        var showWithdrawDialog by remember(target.id) { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { editingTarget = null },
            containerColor = SurfaceWhite,
            title = {
                Text("Ubah Target Tabungan ✏️", style = MaterialTheme.typography.titleMedium, color = InkBlack)
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    JejakRpTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        placeholder = "Nama target"
                    )
                    JejakRpTextField(
                        value = goalInput,
                        onValueChange = { txt -> goalInput = txt.filter { it.isDigit() }.take(11) },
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
                    JejakRpCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = SurfaceCream,
                        shadowOffset = 2.dp,
                        cornerRadius = 12.dp,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        onClick = { showEditDatePicker = true }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Batas Waktu Target", style = MaterialTheme.typography.labelSmall, color = InkVariant)
                                Text(deadlineInput, style = MaterialTheme.typography.labelLarge, color = InkBlack)
                            }
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = "Pilih tanggal",
                                tint = InkBlack,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text("Pilih Ikon:", style = MaterialTheme.typography.labelSmall, color = InkVariant)
                    targetEmojiOptions.chunked(5).forEach { rowEmojis ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowEmojis.forEach { emoji ->
                                val chosen = emoji == selectedEmoji
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { selectedEmoji = emoji },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (chosen) PrimaryPinkLight else SurfaceCream,
                                    border = BorderStroke(
                                        width = if (chosen) (if (isBold) 2.dp else 1.5.dp) else if (isBold) 1.5.dp else 1.dp,
                                        color = if (isBold) InkBlack else if (chosen) PrimaryPlum else OutlineVariant
                                    )
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 5.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(emoji, fontSize = 16.sp)
                                    }
                                }
                            }
                        }
                    }

                    JejakRpCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = if (target.currentAmount > 0L) ErrorCoral else SurfaceCream,
                        shadowOffset = 2.dp,
                        cornerRadius = 12.dp,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        onClick = {
                            if (target.currentAmount <= 0L) {
                                onShowMessage("Belum ada dana tabungan yang bisa diambil.")
                            } else {
                                showWithdrawDialog = true
                            }
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "💸 Ambil Uang Tabungan",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (target.currentAmount > 0L) OnErrorCoral else InkVariant
                            )
                            Text(
                                text = formatRupiah(target.currentAmount),
                                style = MaterialTheme.typography.labelSmall,
                                color = InkVariant
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val goalVal = goalInput.toLongOrNull() ?: 0L
                    if (titleInput.isBlank() || goalVal <= 0L) {
                        onShowMessage("Isi nama target dan nominal yang valid.")
                    } else if (goalVal < target.currentAmount) {
                        onShowMessage("Nominal target tidak boleh kurang dari dana terkumpul (${formatRupiah(target.currentAmount)}).")
                    } else {
                        onEditTarget(
                            target.copy(
                                title = titleInput.trim(),
                                emoji = selectedEmoji,
                                targetAmount = goalVal,
                                deadlineLabel = deadlineInput.ifBlank { target.deadlineLabel }
                            )
                        )
                        editingTarget = null
                        onShowMessage("Target tabungan diperbarui!")
                    }
                }) {
                    Text("Simpan", color = PrimaryPlum)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingTarget = null }) {
                    Text("Batal", color = InkVariant)
                }
            }
        )

        if (showEditDatePicker) {
            val datePickerState = rememberDatePickerState()
            DatePickerDialog(
                onDismissRequest = { showEditDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let {
                            deadlineInput = DateTimeUtils.formatDateShort(DateTimeUtils.combineDateWithTime(it))
                        }
                        showEditDatePicker = false
                    }) {
                        Text("Pilih", color = PrimaryPlum)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditDatePicker = false }) {
                        Text("Batal", color = InkVariant)
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }

        if (showWithdrawDialog) {
            var withdrawAmountInput by remember(target.id) { mutableStateOf("") }
            var withdrawNoteInput by remember(target.id) { mutableStateOf("") }
            var selectedDestinationWallet by remember(target.id) { mutableStateOf<AccountWallet?>(null) }

            AlertDialog(
                onDismissRequest = { showWithdrawDialog = false },
                containerColor = SurfaceWhite,
                title = {
                    Text(
                        text = "Ambil Uang Tabungan 💸",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkBlack
                    )
                },
                text = {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Dana tersimpan: ${formatRupiah(target.currentAmount)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkVariant,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { withdrawAmountInput = target.currentAmount.toString() },
                                shape = RoundedCornerShape(50),
                                color = PastelButter,
                                border = BorderStroke(
                                    width = if (isBold) 1.5.dp else 1.dp,
                                    color = if (isBold) InkBlack else OutlineVariant
                                )
                            ) {
                                Text(
                                    text = "Semua",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkBlack,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        JejakRpTextField(
                            value = withdrawAmountInput,
                            onValueChange = { txt -> withdrawAmountInput = txt.filter { it.isDigit() }.take(11) },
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

                        JejakRpTextField(
                            value = withdrawNoteInput,
                            onValueChange = { withdrawNoteInput = it },
                            placeholder = "Keperluan (opsional, mis. Keperluan mendadak)"
                        )

                        if (wallets.isNotEmpty()) {
                            Text(
                                text = "Tujuan Dana (Opsional):",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkVariant
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                JejakRpCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    containerColor = if (selectedDestinationWallet == null) PrimaryPinkLight else SurfaceWhite,
                                    shadowOffset = 1.5.dp,
                                    cornerRadius = 10.dp,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    onClick = { selectedDestinationWallet = null }
                                ) {
                                    Text(
                                        text = "Langsung terpakai (tidak masuk ke kantong)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkBlack
                                    )
                                }
                                wallets.forEach { wallet ->
                                    val isSelected = selectedDestinationWallet?.id == wallet.id
                                    JejakRpCard(
                                        modifier = Modifier.fillMaxWidth(),
                                        containerColor = if (isSelected) PrimaryPinkLight else SurfaceWhite,
                                        shadowOffset = 1.5.dp,
                                        cornerRadius = 10.dp,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                        onClick = { selectedDestinationWallet = wallet }
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Masukkan ke ${wallet.name}", style = MaterialTheme.typography.labelSmall, color = InkBlack)
                                            Text(formatRupiah(wallet.balance), style = MaterialTheme.typography.labelSmall, color = InkVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val value = withdrawAmountInput.toLongOrNull() ?: 0L
                        when {
                            value <= 0L -> onShowMessage("Nominal harus lebih dari Rp 0.")
                            value > target.currentAmount -> {
                                onShowMessage("Nominal melebihi dana tersimpan (${formatRupiah(target.currentAmount)}).")
                            }
                            else -> {
                                val destName = selectedDestinationWallet?.name
                                onWithdrawFromTarget(target.id, value, destName, withdrawNoteInput)
                                onShowMessage(
                                    if (!destName.isNullOrBlank()) {
                                        "Berhasil mengambil ${formatRupiah(value)} dari ${target.title} ke $destName."
                                    } else {
                                        "Berhasil mengambil ${formatRupiah(value)} dari ${target.title}."
                                    }
                                )
                                showWithdrawDialog = false
                                editingTarget = null
                            }
                        }
                    }) {
                        Text("Ambil Dana", color = ErrorRed)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showWithdrawDialog = false }) {
                        Text("Batal", color = InkVariant)
                    }
                }
            )
        }
    }

    // Dialog Hapus Target
    deletingTarget?.let { target ->
        val refundableFromWallets = calculateRefundableByWallet(
            target = target,
            existingWalletNames = wallets.map { it.name }.toSet()
        ).values.sum()
        AlertDialog(
            onDismissRequest = { deletingTarget = null },
            containerColor = SurfaceWhite,
            title = {
                Text("Hapus Target?", style = MaterialTheme.typography.titleMedium, color = InkBlack)
            },
            text = {
                Text(
                    text = if (refundableFromWallets > 0L) {
                        "Target \"${target.title}\" akan dihapus dan dana dari kantong sebesar ${formatRupiah(refundableFromWallets)} akan dikembalikan ke kantong asal."
                    } else {
                        "Target \"${target.title}\" akan dihapus dari daftar impianmu."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = InkVariant
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteTarget(target.id)
                    deletingTarget = null
                }) {
                    Text("Hapus", color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingTarget = null }) {
                    Text("Batal", color = InkVariant)
                }
            }
        )
    }
}
