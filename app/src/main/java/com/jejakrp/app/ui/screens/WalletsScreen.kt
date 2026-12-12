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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import com.jejakrp.app.ui.theme.PrimaryPinkLight
import com.jejakrp.app.ui.theme.PrimaryPlum
import com.jejakrp.app.ui.theme.SecondarySkyLight
import com.jejakrp.app.ui.theme.SurfaceCream
import com.jejakrp.app.ui.theme.SurfaceWhite
import com.jejakrp.app.ui.util.ThousandSeparatorTransformation
import com.jejakrp.app.ui.util.formatRupiah

@Composable
fun WalletsScreen(
    wallets: List<AccountWallet>,
    initialSelectedWalletId: String? = null,
    onBackClick: () -> Unit,
    onSaveWallet: (AccountWallet) -> Unit,
    onDeleteWallet: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var editingWallet by remember {
        mutableStateOf(wallets.find { it.id == initialSelectedWalletId })
    }
    var showEditorDialog by remember { mutableStateOf(initialSelectedWalletId != null) }
    var deletingWallet by remember { mutableStateOf<AccountWallet?>(null) }

    val totalBalance = wallets.sumOf { it.balance }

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
            item {
                JejakRpCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = SecondarySkyLight,
                    shadowOffset = 4.dp,
                    cornerRadius = 20.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Text(
                        text = "TOTAL SALDO KANTONG",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatRupiah(totalBalance),
                        style = MaterialTheme.typography.displaySmall,
                        color = InkBlack
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "💡 Ketuk kantong untuk mengubah nama, warna kartu, atau saldo awal.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkVariant
                    )
                }
            }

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
                            text = "Buat pos uang harian atau tabungan pribadimu.",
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
                                shape = RoundedCornerShape(10.dp),
                                color = SurfaceWhite,
                                border = BorderStroke(1.5.dp, InkBlack)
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
                                    color = wallet.subtitleColor
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        editingWallet = wallet
                                        showEditorDialog = true
                                    },
                                shape = RoundedCornerShape(8.dp),
                                color = SurfaceWhite,
                                border = BorderStroke(1.5.dp, InkBlack)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = "Edit Dompet",
                                        tint = InkBlack,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Surface(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        deletingWallet = wallet
                                    },
                                shape = RoundedCornerShape(8.dp),
                                color = ErrorCoral,
                                border = BorderStroke(1.5.dp, InkBlack)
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
        val current = editingWallet
        var nameInput by remember(current) { mutableStateOf(current?.name ?: "") }
        var typeInput by remember(current) { mutableStateOf(current?.typeLabel ?: "Harian") }
        var badgeInput by remember(current) { mutableStateOf(current?.badgeText ?: "💳") }
        var balanceInput by remember(current) { mutableStateOf((current?.balance ?: 0L).toString()) }
        var colorIndex by remember(current) {
            mutableIntStateOf(
                DummyFinanceData.walletColorOptions.indexOfFirst { it.second == current?.containerColor }
                    .takeIf { it >= 0 } ?: 0
            )
        }
        val selectedTheme = DummyFinanceData.walletColorOptions[colorIndex]

        AlertDialog(
            onDismissRequest = { showEditorDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Text(
                    text = if (current == null) "Tambah Kantong Baru" else "Edit Kantong",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkBlack
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Live Preview Kartu Kantong miring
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
                            Text(typeInput.ifBlank { "Kantong" }, style = MaterialTheme.typography.labelSmall)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = nameInput.ifBlank { "Nama Kantong" },
                            style = MaterialTheme.typography.bodySmall,
                            color = selectedTheme.third
                        )
                        Text(
                            text = formatRupiah(balanceInput.toLongOrNull() ?: 0L),
                            style = MaterialTheme.typography.titleMedium,
                            color = InkBlack
                        )
                    }

                    JejakRpTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        placeholder = "Nama Kantong (mis. Uang Harian)"
                    )
                    JejakRpTextField(
                        value = typeInput,
                        onValueChange = { typeInput = it },
                        placeholder = "Jenis (mis. Harian, Tabungan, Tunai)"
                    )
                    JejakRpTextField(
                        value = balanceInput,
                        onValueChange = { txt -> balanceInput = txt.filter { it.isDigit() }.take(11) },
                        placeholder = "Saldo Awal (Rp)",
                        visualTransformation = ThousandSeparatorTransformation,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    Text("Pilih Ikon Kantong:", style = MaterialTheme.typography.labelSmall, color = InkVariant)
                    val iconPresets = listOf("💳", "💵", "🏦", "📱", "🐷", "🛍️", "🏠", "✨")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        iconPresets.forEach { emoji ->
                            val selectedIcon = badgeInput == emoji
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { badgeInput = emoji },
                                shape = RoundedCornerShape(8.dp),
                                color = if (selectedIcon) PrimaryPinkLight else SurfaceCream,
                                border = BorderStroke(if (selectedIcon) 2.dp else 1.dp, InkBlack)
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
                                border = BorderStroke(if (colorIndex == idx) 2.5.dp else 1.dp, InkBlack)
                            ) {}
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val bal = balanceInput.toLongOrNull() ?: 0L
                    if (nameInput.isBlank()) {
                        onShowMessage("Nama kantong tidak boleh kosong.")
                    } else {
                        onSaveWallet(
                            AccountWallet(
                                id = current?.id ?: "wallet-${System.currentTimeMillis()}",
                                badgeText = badgeInput.ifBlank { "💳" },
                                name = nameInput.trim(),
                                typeLabel = typeInput.ifBlank { "Kantong" },
                                balance = bal,
                                containerColor = selectedTheme.second,
                                subtitleColor = selectedTheme.third,
                                hasWaveDecoration = current?.hasWaveDecoration ?: (colorIndex == 0)
                            )
                        )
                        showEditorDialog = false
                        onShowMessage("Data kantong berhasil disimpan.")
                    }
                }) {
                    Text("Simpan", color = PrimaryPlum)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditorDialog = false }) {
                    Text("Batal", color = InkVariant)
                }
            }
        )
    }

    deletingWallet?.let { wallet ->
        AlertDialog(
            onDismissRequest = { deletingWallet = null },
            containerColor = SurfaceWhite,
            title = {
                Text("Hapus Kantong?", style = MaterialTheme.typography.titleMedium, color = InkBlack)
            },
            text = {
                Text(
                    text = "Kantong \"${wallet.name}\" (saldo ${formatRupiah(wallet.balance)}) akan dihapus dari daftar. Riwayat transaksi lama tidak ikut terhapus.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkVariant
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteWallet(wallet.id)
                    onShowMessage("${wallet.name} dihapus.")
                    deletingWallet = null
                }) {
                    Text("Hapus", color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingWallet = null }) {
                    Text("Batal", color = InkVariant)
                }
            }
        )
    }
}
