package com.jejakrp.app.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.input.KeyboardType
import com.jejakrp.app.ui.components.JejakRpTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jejakrp.app.data.dummy.DummyFinanceData
import com.jejakrp.app.data.model.ReceiptScanResult
import com.jejakrp.app.data.model.ScannedReceiptItem
import com.jejakrp.app.data.model.Transaction
import com.jejakrp.app.data.model.TransactionType
import com.jejakrp.app.data.ocr.OfflineReceiptScanner
import com.jejakrp.app.ui.components.JejakRpButton
import com.jejakrp.app.ui.components.JejakRpCard
import com.jejakrp.app.ui.components.JejakRpChip
import com.jejakrp.app.ui.components.JejakRpOutlinedButton
import com.jejakrp.app.ui.theme.ErrorRed
import com.jejakrp.app.ui.theme.InkBlack
import com.jejakrp.app.ui.theme.InkVariant
import com.jejakrp.app.ui.theme.OnPrimaryPinkDark
import com.jejakrp.app.ui.theme.OnSecondarySky
import com.jejakrp.app.ui.theme.PrimaryPink
import com.jejakrp.app.ui.theme.PrimaryPinkLight
import com.jejakrp.app.ui.theme.PrimaryPlum
import com.jejakrp.app.ui.theme.SecondarySky
import com.jejakrp.app.ui.theme.SecondarySkyLight
import com.jejakrp.app.ui.theme.SecondaryTeal
import com.jejakrp.app.ui.theme.SurfaceLow
import com.jejakrp.app.ui.theme.SurfaceWhite
import com.jejakrp.app.ui.util.formatRupiah
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ScanReceiptScreen(
    defaultWalletName: String,
    scanResult: ReceiptScanResult?,
    onScanResultUpdated: (ReceiptScanResult) -> Unit,
    onOpenCameraScan: () -> Unit,
    onSaveScannedItems: (List<Transaction>) -> Unit,
    onOpenManualAdd: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val activeResult = scanResult ?: remember {
        ReceiptScanResult(
            merchantName = "Belum ada struk",
            detectedTotal = 0L,
            items = emptyList(),
            rawText = "",
            isFromRealOcr = false
        )
    }

    val editableItems = remember(activeResult) {
        mutableStateListOf<ScannedReceiptItem>().apply { addAll(activeResult.items) }
    }

    var isProcessingGallery by remember { mutableStateOf(false) }
    var showRawTextDialog by remember { mutableStateOf(false) }
    var showSampleDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<ScannedReceiptItem?>(null) }

    val previewBitmap by produceState<Bitmap?>(initialValue = null, activeResult.imageUriString) {
        value = withContext(Dispatchers.IO) {
            val uriStr = activeResult.imageUriString ?: return@withContext null
            try {
                context.contentResolver.openInputStream(Uri.parse(uriStr))?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            isProcessingGallery = true
            coroutineScope.launch {
                try {
                    val result = withContext(Dispatchers.IO) {
                        OfflineReceiptScanner.scanFromUri(context, uri)
                    }
                    isProcessingGallery = false
                    if (result.rawText.isBlank()) {
                        onShowMessage("Teks tidak terbaca. Coba foto yang lebih jelas.")
                    } else {
                        onScanResultUpdated(result)
                        onShowMessage("Struk ${result.merchantName} berhasil dibaca offline!")
                    }
                } catch (e: Exception) {
                    isProcessingGallery = false
                    onShowMessage("Gagal membaca struk: ${e.localizedMessage ?: "Error"}")
                }
            }
        }
    }

    val itemsSum = editableItems.sumOf { it.amount }
    val displayTotal = if (activeResult.detectedTotal > 0L) activeResult.detectedTotal else itemsSum

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Scan Struk 🧾",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkBlack
                )
                JejakRpChip(
                    label = if (activeResult.isFromRealOcr) "OCR Offline ✓" else "Contoh",
                    selected = true,
                    selectedColor = if (activeResult.isFromRealOcr) SecondarySkyLight else PrimaryPinkLight,
                    selectedTextColor = InkBlack,
                    shadowOffset = 1.5.dp
                )
            }
        }

        // Kartu Kamera & Galeri Offline
        item {
            JejakRpCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = PrimaryPinkLight,
                shadowOffset = 4.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (previewBitmap != null) {
                        Image(
                            bitmap = previewBitmap!!.asImageBitmap(),
                            contentDescription = "Foto Struk",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    } else {
                        Surface(
                            modifier = Modifier.size(52.dp),
                            shape = CircleShape,
                            color = PrimaryPink,
                            border = BorderStroke(2.dp, InkBlack)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.CameraAlt,
                                    contentDescription = "Kamera Struk",
                                    tint = InkBlack,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = activeResult.merchantName,
                        style = MaterialTheme.typography.titleMedium,
                        color = OnPrimaryPinkDark
                    )

                    if (isProcessingGallery) {
                        CircularProgressIndicator(color = PrimaryPlum, modifier = Modifier.size(28.dp))
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            JejakRpButton(
                                text = "Kamera",
                                onClick = onOpenCameraScan,
                                modifier = Modifier.weight(1f),
                                containerColor = PrimaryPlum,
                                contentColor = SurfaceWhite,
                                shadowOffset = 2.5.dp,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.CameraAlt,
                                        contentDescription = null,
                                        tint = SurfaceWhite,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                            JejakRpOutlinedButton(
                                text = "Galeri",
                                onClick = {
                                    galleryLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                shadowOffset = 2.5.dp,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.PhotoLibrary,
                                        contentDescription = null,
                                        tint = InkBlack,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            JejakRpChip(
                                label = "Teks OCR",
                                onClick = { showRawTextDialog = true },
                                unselectedColor = SurfaceWhite,
                                shadowOffset = 1.5.dp
                            )
                            JejakRpChip(
                                label = "Contoh Struk",
                                onClick = { showSampleDialog = true },
                                unselectedColor = SurfaceWhite,
                                shadowOffset = 1.5.dp
                            )
                        }
                    }
                }
            }
        }

        // Banner Total
        item {
            JejakRpCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = SecondarySkyLight,
                shadowOffset = 3.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(text = "✅", fontSize = 18.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Total: ${formatRupiah(displayTotal)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = SecondaryTeal
                        )
                        Text(
                            text = "${editableItems.size} item • ${activeResult.merchantName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkVariant
                        )
                    }
                    Surface(
                        modifier = Modifier.size(24.dp),
                        shape = CircleShape,
                        color = SecondarySky,
                        border = BorderStroke(1.5.dp, InkBlack)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = null,
                                tint = OnSecondarySky,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        if (editableItems.isEmpty()) {
            item {
                JejakRpCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = SurfaceLow,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Text(
                        text = if (scanResult == null) {
                            "Belum ada struk dipindai. Ketuk Kamera atau Galeri di atas."
                        } else {
                            "Belum ada item harga terdeteksi. Coba foto ulang struk atau pakai Manual."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = InkVariant
                    )
                }
            }
        } else {
            items(editableItems, key = { it.id }) { item ->
                JejakRpCard(
                    modifier = Modifier.fillMaxWidth(),
                    shadowOffset = 3.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    onClick = { editingItem = item }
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
                                modifier = Modifier.size(38.dp),
                                shape = CircleShape,
                                color = PrimaryPinkLight,
                                border = BorderStroke(1.5.dp, InkBlack)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = item.emoji, fontSize = 17.sp)
                                }
                            }
                            Column {
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkBlack
                                )
                                Text(
                                    text = item.categoryName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkVariant
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = formatRupiah(item.amount),
                                style = MaterialTheme.typography.titleSmall,
                                color = ErrorRed
                            )
                            IconButton(
                                onClick = { editableItems.remove(item) },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Hapus item",
                                    tint = InkVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                JejakRpOutlinedButton(
                    text = "Manual",
                    onClick = onOpenManualAdd,
                    modifier = Modifier.weight(0.95f),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = null,
                            tint = InkBlack,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
                JejakRpButton(
                    text = "Simpan (${editableItems.size}) 💾",
                    onClick = {
                        if (editableItems.isEmpty()) {
                            onShowMessage("Tidak ada item untuk disimpan.")
                            return@JejakRpButton
                        }
                        val generated = editableItems.mapIndexed { idx, item ->
                            Transaction(
                                id = "scan-${System.currentTimeMillis()}-$idx",
                                title = item.name,
                                amount = item.amount,
                                type = TransactionType.EXPENSE,
                                categoryId = item.categoryId,
                                categoryName = item.categoryName,
                                emoji = item.emoji,
                                walletName = defaultWalletName,
                                dateGroup = "Hari Ini",
                                timeLabel = "Baru saja",
                                note = "Struk ${activeResult.merchantName}",
                                hasReceipt = true,
                                receiptImagePath = activeResult.imageUriString
                            )
                        }
                        onSaveScannedItems(generated)
                    },
                    modifier = Modifier.weight(1.25f),
                    containerColor = PrimaryPlum,
                    contentColor = SurfaceWhite,
                    shadowOffset = 4.dp
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showRawTextDialog) {
        AlertDialog(
            onDismissRequest = { showRawTextDialog = false },
            containerColor = SurfaceWhite,
            title = { Text("Hasil Teks OCR", style = MaterialTheme.typography.titleMedium, color = InkBlack) },
            text = {
                Text(
                    text = activeResult.rawText.ifBlank { "(Teks kosong)" },
                    style = MaterialTheme.typography.bodySmall,
                    color = InkVariant
                )
            },
            confirmButton = {
                TextButton(onClick = { showRawTextDialog = false }) { Text("Tutup", color = PrimaryPlum) }
            }
        )
    }

    if (showSampleDialog) {
        AlertDialog(
            onDismissRequest = { showSampleDialog = false },
            containerColor = SurfaceWhite,
            title = { Text("Pilih Contoh Struk", style = MaterialTheme.typography.titleMedium, color = InkBlack) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DummyFinanceData.sampleReceipts.forEach { template ->
                        val total = template.items.sumOf { it.amount }
                        JejakRpCard(
                            modifier = Modifier.fillMaxWidth(),
                            shadowOffset = 2.dp,
                            contentPadding = PaddingValues(12.dp),
                            onClick = {
                                onScanResultUpdated(
                                    ReceiptScanResult(
                                        merchantName = template.merchantName,
                                        detectedTotal = total,
                                        items = template.items,
                                        rawText = template.items.joinToString("\n") { "${it.name}  ${formatRupiah(it.amount)}" },
                                        isFromRealOcr = false
                                    )
                                )
                                showSampleDialog = false
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(template.merchantName, style = MaterialTheme.typography.titleSmall, color = InkBlack)
                                Text(formatRupiah(total), style = MaterialTheme.typography.labelLarge, color = SecondaryTeal)
                            }
                            Text("${template.items.size} item", style = MaterialTheme.typography.bodySmall, color = InkVariant)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSampleDialog = false }) { Text("Tutup", color = PrimaryPlum) }
            }
        )
    }

    editingItem?.let { current ->
        var nameInput by remember(current) { mutableStateOf(current.name) }
        var priceInput by remember(current) { mutableStateOf(current.amount.toString()) }
        AlertDialog(
            onDismissRequest = { editingItem = null },
            containerColor = SurfaceWhite,
            title = { Text("Ubah Item Struk", style = MaterialTheme.typography.titleMedium, color = InkBlack) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    JejakRpTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        placeholder = "Nama barang"
                    )
                    JejakRpTextField(
                        value = priceInput,
                        onValueChange = { txt -> priceInput = txt.filter { it.isDigit() } },
                        placeholder = "Harga (Rp)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val idx = editableItems.indexOfFirst { it.id == current.id }
                    val priceVal = priceInput.toLongOrNull() ?: current.amount
                    if (idx >= 0 && nameInput.isNotBlank()) {
                        editableItems[idx] = current.copy(name = nameInput.trim(), amount = priceVal)
                    }
                    editingItem = null
                }) {
                    Text("Simpan", color = PrimaryPlum)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingItem = null }) { Text("Batal", color = InkVariant) }
            }
        )
    }
}
