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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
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
import androidx.compose.runtime.mutableLongStateOf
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
import com.jejakrp.app.ui.components.JejakRpButton
import com.jejakrp.app.ui.components.JejakRpCard
import com.jejakrp.app.ui.components.JejakRpChip
import com.jejakrp.app.ui.components.JejakRpTextField
import com.jejakrp.app.ui.components.JejakRpTopBar
import com.jejakrp.app.ui.theme.ErrorRed
import com.jejakrp.app.ui.theme.InkBlack
import com.jejakrp.app.ui.theme.InkVariant
import com.jejakrp.app.ui.theme.OnPrimaryPinkDark
import com.jejakrp.app.ui.theme.PrimaryPink
import com.jejakrp.app.ui.theme.PrimaryPinkLight
import com.jejakrp.app.ui.theme.PrimaryPlum
import com.jejakrp.app.ui.theme.SecondarySky
import com.jejakrp.app.ui.theme.SecondaryTeal
import com.jejakrp.app.ui.theme.SurfaceContainer
import com.jejakrp.app.ui.theme.SurfaceCream
import com.jejakrp.app.ui.theme.SurfaceWhite
import com.jejakrp.app.ui.util.DateTimeUtils
import com.jejakrp.app.ui.util.ThousandSeparatorTransformation
import com.jejakrp.app.ui.util.formatRupiah
import java.util.Calendar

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
    onDeleteTarget: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var depositTarget by remember { mutableStateOf<SavingsTarget?>(null) }
    var editingTarget by remember { mutableStateOf<SavingsTarget?>(null) }
    var deletingTarget by remember { mutableStateOf<SavingsTarget?>(null) }
    var showNewTargetDialog by remember { mutableStateOf(false) }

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
                val percent = (progress * 100).toInt()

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
                            Box(modifier = Modifier.padding(end = 2.dp, bottom = 2.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .offset(x = 2.dp, y = 2.dp)
                                        .background(InkBlack, CircleShape)
                                )
                                Surface(
                                    modifier = Modifier.size(42.dp),
                                    shape = CircleShape,
                                    color = target.accentColor,
                                    border = BorderStroke(1.5.dp, InkBlack)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(text = target.emoji, fontSize = 19.sp)
                                    }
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
                            JejakRpChip(
                                label = "+ Nabung",
                                selected = true,
                                onClick = { depositTarget = target },
                                selectedColor = PrimaryPinkLight,
                                selectedTextColor = OnPrimaryPinkDark,
                                shadowOffset = 2.dp
                            )
                            IconButton(
                                onClick = { editingTarget = target },
                                modifier = Modifier.size(32.dp)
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
                                modifier = Modifier.size(32.dp)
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
                        border = BorderStroke(1.5.dp, InkBlack)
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
                }
            }

            item {
                JejakRpButton(
                    text = "Tambah Target Tabungan",
                    onClick = { showNewTargetDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = PrimaryPlum,
                    contentColor = SurfaceWhite,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            tint = SurfaceWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    // Dialog Tambah Setoran
    depositTarget?.let { target ->
        var amountInput by remember { mutableStateOf("250000") }
        var selectedSourceWallet by remember { mutableStateOf<AccountWallet?>(null) }
        AlertDialog(
            onDismissRequest = { depositTarget = null },
            containerColor = SurfaceWhite,
            title = {
                Text("Nabung ke ${target.title}", style = MaterialTheme.typography.titleMedium, color = InkBlack)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Masukkan nominal setoran tambahan:",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkVariant
                    )
                    JejakRpTextField(
                        value = amountInput,
                        onValueChange = { txt -> amountInput = txt.filter { it.isDigit() }.take(11) },
                        placeholder = "Contoh: 250.000",
                        visualTransformation = ThousandSeparatorTransformation,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    if (wallets.isNotEmpty()) {
                        Text(
                            text = "Sumber Dana (Opsional):",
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
                                    text = "Catat progres saja (tidak memotong kantong)",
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
                    if (value > 0L) {
                        onAddContribution(target.id, value, selectedSourceWallet?.name)
                        onShowMessage("Berhasil menabung ${formatRupiah(value)} ke ${target.title}!")
                        depositTarget = null
                    } else {
                        onShowMessage("Nominal harus lebih dari 0.")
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
        val defaultDeadlineMillis = remember {
            Calendar.getInstance().apply { add(Calendar.MONTH, 6) }.timeInMillis
        }
        var titleInput by remember { mutableStateOf("") }
        var goalInput by remember { mutableStateOf("5000000") }
        var selectedEmoji by remember { mutableStateOf(targetEmojiOptions.first()) }
        var deadlineMillis by remember { mutableLongStateOf(defaultDeadlineMillis) }
        var showCreateDatePicker by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showNewTargetDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Text("Target Tabungan Baru 🎯", style = MaterialTheme.typography.titleMedium, color = InkBlack)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    JejakRpTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        placeholder = "Nama target (mis. Liburan Bali)"
                    )
                    JejakRpTextField(
                        value = goalInput,
                        onValueChange = { txt -> goalInput = txt.filter { it.isDigit() }.take(11) },
                        placeholder = "Nominal target (Rp)",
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
                                Text(DateTimeUtils.formatDateShort(deadlineMillis), style = MaterialTheme.typography.labelLarge, color = InkBlack)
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
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { selectedEmoji = emoji },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (chosen) PrimaryPinkLight else SurfaceCream,
                                    border = BorderStroke(if (chosen) 2.dp else 1.dp, InkBlack)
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
                    if (titleInput.isBlank() || goalVal <= 0L) {
                        onShowMessage("Isi nama target dan nominal yang valid.")
                    } else {
                        onCreateTarget(
                            SavingsTarget(
                                id = "tg-${System.currentTimeMillis()}",
                                title = titleInput.trim(),
                                emoji = selectedEmoji,
                                currentAmount = 0L,
                                targetAmount = goalVal,
                                deadlineLabel = DateTimeUtils.formatDateShort(deadlineMillis),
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
                        datePickerState.selectedDateMillis?.let { deadlineMillis = it }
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

        AlertDialog(
            onDismissRequest = { editingTarget = null },
            containerColor = SurfaceWhite,
            title = {
                Text("Ubah Target Tabungan ✏️", style = MaterialTheme.typography.titleMedium, color = InkBlack)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    JejakRpTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        placeholder = "Nama target"
                    )
                    JejakRpTextField(
                        value = goalInput,
                        onValueChange = { txt -> goalInput = txt.filter { it.isDigit() }.take(11) },
                        placeholder = "Nominal target (Rp)",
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
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { selectedEmoji = emoji },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (chosen) PrimaryPinkLight else SurfaceCream,
                                    border = BorderStroke(if (chosen) 2.dp else 1.dp, InkBlack)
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
                    if (titleInput.isBlank() || goalVal <= 0L) {
                        onShowMessage("Isi nama target dan nominal yang valid.")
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
                            deadlineInput = DateTimeUtils.formatDateShort(it)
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
    }

    // Dialog Hapus Target
    deletingTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingTarget = null },
            containerColor = SurfaceWhite,
            title = {
                Text("Hapus Target?", style = MaterialTheme.typography.titleMedium, color = InkBlack)
            },
            text = {
                Text(
                    text = "Target \"${target.title}\" akan dihapus dari daftar impianmu.",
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
