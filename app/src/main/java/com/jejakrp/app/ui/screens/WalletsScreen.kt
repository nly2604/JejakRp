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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jejakrp.app.data.dummy.DummyFinanceData
import com.jejakrp.app.data.model.AccountWallet
import com.jejakrp.app.ui.components.JejakRpButton
import com.jejakrp.app.ui.components.JejakRpCard
import com.jejakrp.app.ui.components.JejakRpTextField
import com.jejakrp.app.ui.components.JejakRpTopBar
import com.jejakrp.app.ui.theme.ErrorCoral
import com.jejakrp.app.ui.theme.ErrorRed
import com.jejakrp.app.ui.theme.InkBlack
import com.jejakrp.app.ui.theme.InkVariant
import com.jejakrp.app.ui.theme.OnErrorCoral
import com.jejakrp.app.ui.theme.OutlineVariant
import com.jejakrp.app.ui.theme.PastelButter
import com.jejakrp.app.ui.theme.PrimaryPinkLight
import com.jejakrp.app.ui.theme.PrimaryPlum
import com.jejakrp.app.ui.theme.SurfaceCream
import com.jejakrp.app.ui.theme.SurfaceWhite
import com.jejakrp.app.ui.theme.isBoldUiStyle
import com.jejakrp.app.ui.util.ThousandSeparatorTransformation
import com.jejakrp.app.ui.util.formatRupiah

@Composable
fun WalletsScreen(
    wallets: List<AccountWallet>,
    initialSelectedWalletId: String? = null,
    onBackClick: () -> Unit,
    onSaveWallet: (AccountWallet) -> Unit,
    onTransferBetweenWallets: ((sourceWalletId: String, destinationWalletId: String, amount: Long) -> Boolean)? = null,
    onDeleteWallet: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val isBold = isBoldUiStyle()
    var editingWallet by remember {
        mutableStateOf(wallets.find { it.id == initialSelectedWalletId })
    }
    var showEditorDialog by remember { mutableStateOf(initialSelectedWalletId != null) }
    var deletingWallet by remember { mutableStateOf<AccountWallet?>(null) }

    Scaffold(
        containerColor = SurfaceCream,
        topBar = {
            Box(modifier = Modifier.statusBarsPadding()) {
                JejakRpTopBar(
                    title = "Kantong Keuangan",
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

            if (wallets.isEmpty()) {
                item {
                    JejakRpCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = SurfaceWhite,
                        shadowOffset = 3.dp,
                        contentPadding = PaddingValues(18.dp),
                        onClick = {
                            editingWallet = null
                            showEditorDialog = true
                        }
                    ) {
                        Text(
                            text = "Belum ada kantong keuangan",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkBlack
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Buat kantong uang harian atau tabungan pribadimu.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkVariant
                        )
                    }
                }
            }

            items(wallets, key = { it.id }) { wallet ->
                JejakRpCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = wallet.containerColor,
                    shadowOffset = 3.5.dp,
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(14.dp),
                    onClick = {
                        editingWallet = wallet
                        showEditorDialog = true
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceWhite,
                                border = BorderStroke(
                                    width = if (isBold) 1.6.dp else 1.dp,
                                    color = if (isBold) InkBlack else OutlineVariant.copy(alpha = 0.8f)
                                )
                            ) {
                                Text(
                                    text = wallet.badgeText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InkBlack,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = wallet.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkBlack
                                )
                                Text(
                                    text = "${wallet.typeLabel} • ${formatRupiah(wallet.balance)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (wallet.balance < 0L) ErrorRed else wallet.subtitleColor
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        editingWallet = wallet
                                        showEditorDialog = true
                                    },
                                shape = RoundedCornerShape(10.dp),
                                color = SurfaceWhite,
                                border = BorderStroke(
                                    width = if (isBold) 1.6.dp else 1.dp,
                                    color = if (isBold) InkBlack else OutlineVariant
                                )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = "Edit Dompet",
                                        tint = PrimaryPlum,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Surface(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        deletingWallet = wallet
                                    },
                                shape = RoundedCornerShape(10.dp),
                                color = ErrorCoral,
                                border = BorderStroke(
                                    width = if (isBold) 1.6.dp else 1.dp,
                                    color = if (isBold) InkBlack else ErrorRed.copy(alpha = 0.35f)
                                )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Delete,
                                        contentDescription = "Hapus Dompet",
                                        tint = OnErrorCoral,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                JejakRpButton(
                    text = "Tambah Kantong Baru",
                    onClick = {
                        editingWallet = null
                        showEditorDialog = true
                    },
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

    if (showEditorDialog) {
        WalletEditorDialog(
            editingWallet = editingWallet,
            existingWallets = wallets,
            onDismiss = { showEditorDialog = false },
            onSaveWallet = onSaveWallet,
            onTransferBetweenWallets = onTransferBetweenWallets,
            onShowMessage = onShowMessage
        )
    }

    deletingWallet?.let { wallet ->
        val hasNonZeroBalance = wallet.balance != 0L
        AlertDialog(
            onDismissRequest = { deletingWallet = null },
            containerColor = SurfaceWhite,
            title = {
                Text(
                    text = when {
                        wallet.balance < 0L -> "Saldo Kantong Minus"
                        hasNonZeroBalance -> "Kantong Masih Bersaldo"
                        else -> "Hapus Kantong?"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = InkBlack
                )
            },
            text = {
                Text(
                    text = when {
                        wallet.balance < 0L ->
                            "Kantong \"${wallet.name}\" memiliki saldo minus ${formatRupiah(wallet.balance)}. Catat pemasukan agar saldo kembali menjadi Rp 0 terlebih dahulu sebelum menghapus."
                        hasNonZeroBalance ->
                            "Kantong \"${wallet.name}\" masih memiliki saldo ${formatRupiah(wallet.balance)}. Kosongkan saldo atau catat pengeluaran dari kantong ini terlebih dahulu sebelum menghapus."
                        else ->
                            "Kantong \"${wallet.name}\" (saldo Rp 0) akan dihapus dari daftar. Riwayat transaksi lama tidak ikut terhapus."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = InkVariant
                )
            },
            confirmButton = {
                if (!hasNonZeroBalance) {
                    TextButton(onClick = {
                        onDeleteWallet(wallet.id)
                        onShowMessage("${wallet.name} dihapus.")
                        deletingWallet = null
                    }) {
                        Text("Hapus", color = ErrorRed)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingWallet = null }) {
                    Text(if (hasNonZeroBalance) "Tutup" else "Batal", color = if (hasNonZeroBalance) PrimaryPlum else InkVariant)
                }
            }
        )
    }
}

@Composable
fun WalletEditorDialog(
    editingWallet: AccountWallet?,
    existingWallets: List<AccountWallet>,
    onDismiss: () -> Unit,
    onSaveWallet: (AccountWallet) -> Unit,
    onTransferBetweenWallets: ((sourceWalletId: String, destinationWalletId: String, amount: Long) -> Boolean)? = null,
    onShowMessage: (String) -> Unit
) {
    val isBold = isBoldUiStyle()
    var nameInput by remember(editingWallet) { mutableStateOf(editingWallet?.name ?: "") }
    var badgeInput by remember(editingWallet) { mutableStateOf(editingWallet?.badgeText ?: "💳") }
    var colorIndex by remember(editingWallet) {
        mutableIntStateOf(
            DummyFinanceData.walletColorOptions.indexOfFirst { it.second == editingWallet?.containerColor }
                .takeIf { it >= 0 } ?: 0
        )
    }
    var showTransferDialog by remember(editingWallet) { mutableStateOf(false) }
    val otherWallets = remember(existingWallets, editingWallet) {
        if (editingWallet == null) emptyList() else existingWallets.filter { it.id != editingWallet.id }
    }
    val selectedTheme = DummyFinanceData.walletColorOptions[colorIndex]

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        title = {
            Text(
                text = if (editingWallet == null) "Tambah Kantong Baru" else "Edit Kantong",
                style = MaterialTheme.typography.titleMedium,
                color = InkBlack
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                JejakRpCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .rotate(-1.5f),
                    containerColor = selectedTheme.second,
                    shadowOffset = 3.dp,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(badgeInput.ifBlank { "💳" }, style = MaterialTheme.typography.titleSmall)
                        Text(editingWallet?.typeLabel ?: "Kantong", style = MaterialTheme.typography.labelSmall)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = nameInput.ifBlank { "Nama Kantong" },
                        style = MaterialTheme.typography.bodySmall,
                        color = selectedTheme.third
                    )
                    val editBalance = editingWallet?.balance ?: 0L
                    Text(
                        text = formatRupiah(editBalance),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (editBalance < 0L) ErrorRed else InkBlack
                    )
                }

                JejakRpTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    placeholder = "Nama Kantong (mis. Uang Harian)"
                )
                if (editingWallet == null) {
                    Text(
                        text = "Saldo awal dimulai dari Rp 0. Tambahkan saldo lewat Catat Pemasukan.",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkVariant
                    )
                }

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
                                width = if (selectedIcon) (if (isBold) 2.dp else 1.5.dp) else if (isBold) 1.5.dp else 1.dp,
                                color = if (isBold) InkBlack else if (selectedIcon) PrimaryPlum else OutlineVariant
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

                if (editingWallet != null && otherWallets.isNotEmpty() && onTransferBetweenWallets != null) {
                    JejakRpCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = if (editingWallet.balance > 0L) PastelButter else SurfaceCream,
                        shadowOffset = 2.dp,
                        cornerRadius = 12.dp,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        onClick = {
                            if (editingWallet.balance <= 0L) {
                                onShowMessage("Saldo kantong \"${editingWallet.name}\" (${formatRupiah(editingWallet.balance)}) tidak mencukupi untuk dipindahkan.")
                            } else {
                                showTransferDialog = true
                            }
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🔄 Pindah Saldo ke Kantong Lain",
                                style = MaterialTheme.typography.labelLarge,
                                color = InkBlack
                            )
                            Text(
                                text = "Atur",
                                style = MaterialTheme.typography.labelSmall,
                                color = PrimaryPlum
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val cleanName = nameInput.trim()
                val bal = editingWallet?.balance ?: 0L
                if (cleanName.isBlank()) {
                    onShowMessage("Nama kantong tidak boleh kosong.")
                } else if (existingWallets.any { it.id != editingWallet?.id && it.name.equals(cleanName, ignoreCase = true) }) {
                    onShowMessage("Nama kantong \"$cleanName\" sudah ada.")
                } else {
                    onSaveWallet(
                        AccountWallet(
                            id = editingWallet?.id ?: "wallet-${System.currentTimeMillis()}",
                            badgeText = badgeInput.ifBlank { "💳" },
                            name = cleanName,
                            typeLabel = editingWallet?.typeLabel?.ifBlank { "Kantong" } ?: "Kantong",
                            balance = bal,
                            containerColor = selectedTheme.second,
                            subtitleColor = selectedTheme.third,
                            hasWaveDecoration = editingWallet?.hasWaveDecoration ?: (colorIndex == 0)
                        )
                    )
                    onDismiss()
                    onShowMessage("Data kantong berhasil disimpan.")
                }
            }) {
                Text("Simpan", color = PrimaryPlum)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = InkVariant)
            }
        }
    )

    if (showTransferDialog && editingWallet != null && onTransferBetweenWallets != null) {
        var amountInput by remember(editingWallet.id) { mutableStateOf("") }
        var selectedDest by remember(editingWallet.id, otherWallets) {
            mutableStateOf(otherWallets.firstOrNull())
        }

        AlertDialog(
            onDismissRequest = { showTransferDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Text(
                    text = "Pindah Saldo Kantong 🔄",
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
                            text = "Dari ${editingWallet.name}: ${formatRupiah(editingWallet.balance)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { amountInput = editingWallet.balance.toString() },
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

                    Text(
                        text = "Pilih Kantong Tujuan:",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkVariant
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        otherWallets.forEach { dest ->
                            val isSelected = selectedDest?.id == dest.id
                            JejakRpCard(
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = if (isSelected) PrimaryPinkLight else SurfaceWhite,
                                shadowOffset = 1.5.dp,
                                cornerRadius = 10.dp,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                onClick = { selectedDest = dest }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${dest.badgeText} ${dest.name}", style = MaterialTheme.typography.labelSmall, color = InkBlack)
                                    Text(formatRupiah(dest.balance), style = MaterialTheme.typography.labelSmall, color = InkVariant)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val value = amountInput.toLongOrNull() ?: 0L
                    val dest = selectedDest
                    when {
                        value <= 0L -> onShowMessage("Nominal harus lebih dari Rp 0.")
                        value > editingWallet.balance -> {
                            onShowMessage("Saldo kantong \"${editingWallet.name}\" (${formatRupiah(editingWallet.balance)}) tidak mencukupi.")
                        }
                        dest == null -> onShowMessage("Pilih kantong tujuan terlebih dahulu.")
                        else -> {
                            val ok = onTransferBetweenWallets(editingWallet.id, dest.id, value)
                            if (ok) {
                                showTransferDialog = false
                                onDismiss()
                            }
                        }
                    }
                }) {
                    Text("Pindahkan", color = PrimaryPlum)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTransferDialog = false }) {
                    Text("Batal", color = InkVariant)
                }
            }
        )
    }
}
