package com.jejakrp.app.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.jejakrp.app.ui.theme.InkBlack
import com.jejakrp.app.ui.theme.InkVariant
import com.jejakrp.app.ui.theme.PrimaryPink
import com.jejakrp.app.ui.theme.PrimaryPlum
import com.jejakrp.app.ui.theme.SecondarySky
import com.jejakrp.app.ui.theme.SurfaceLow
import com.jejakrp.app.ui.theme.SurfaceWhite
import com.jejakrp.app.ui.util.ReportPdfGenerator
import com.jejakrp.app.ui.util.ReportPdfSpec
import com.jejakrp.app.ui.util.formatRupiah
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.abs

@Composable
fun PdfExportDialog(
    dialogTitle: String,
    filePrefix: String,
    pdfSpec: ReportPdfSpec,
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isProcessing by remember { mutableStateOf(false) }
    var pendingPdfBytes by remember { mutableStateOf<ByteArray?>(null) }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val bytes = pendingPdfBytes
        pendingPdfBytes = null
        if (uri != null && bytes != null) {
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    ReportPdfGenerator.writePdfToUri(context, uri, bytes)
                }
                result.onSuccess {
                    onShowMessage("File PDF berhasil disimpan.")
                    onDismiss()
                }.onFailure { err ->
                    onShowMessage("Gagal menyimpan PDF: ${err.localizedMessage ?: "Error"}")
                }
            }
        }
    }

    val netCashflow = pdfSpec.totalIncome - pdfSpec.totalExpense
    val netPrefix = if (netCashflow >= 0L) "+" else "-"
    val fileName = remember(filePrefix, pdfSpec.periodLabel) {
        ReportPdfGenerator.buildPdfFileName(filePrefix, pdfSpec.periodLabel)
    }

    AlertDialog(
        onDismissRequest = { if (!isProcessing) onDismiss() },
        containerColor = SurfaceWhite,
        title = {
            Text(dialogTitle, style = MaterialTheme.typography.titleMedium, color = InkBlack)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                JejakRpCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = SurfaceLow,
                    shadowOffset = 2.dp,
                    cornerRadius = 12.dp,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Periode: ${pdfSpec.periodLabel}", style = MaterialTheme.typography.labelLarge, color = InkBlack)
                        Text("Transaksi: ${pdfSpec.transactions.size} catatan", style = MaterialTheme.typography.bodySmall, color = InkVariant)
                        Text("Pemasukan: ${formatRupiah(pdfSpec.totalIncome)}", style = MaterialTheme.typography.bodySmall, color = InkVariant)
                        Text("Pengeluaran: ${formatRupiah(pdfSpec.totalExpense)}", style = MaterialTheme.typography.bodySmall, color = InkVariant)
                        Text(
                            "Selisih Bersih: $netPrefix${formatRupiah(abs(netCashflow))}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkVariant
                        )
                        pdfSpec.savingRate?.let { rate ->
                            Text(
                                "Persentase Tersimpan: ${String.format(Locale.US, "%.1f", rate)}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkVariant
                            )
                        }
                        Text("Format: Dokumen PDF (.pdf)", style = MaterialTheme.typography.labelSmall, color = PrimaryPlum)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    JejakRpButton(
                        text = if (isProcessing) "Proses..." else "Simpan PDF",
                        onClick = {
                            if (isProcessing) return@JejakRpButton
                            isProcessing = true
                            scope.launch {
                                try {
                                    val bytes = withContext(Dispatchers.IO) {
                                        ReportPdfGenerator.generatePdfBytes(pdfSpec)
                                    }
                                    val qResult = withContext(Dispatchers.IO) {
                                        ReportPdfGenerator.savePdfToDownloadsQPlus(context, fileName, bytes)
                                    }
                                    when {
                                        qResult == null -> {
                                            pendingPdfBytes = bytes
                                            createDocumentLauncher.launch(fileName)
                                        }
                                        qResult.isSuccess -> {
                                            onShowMessage("PDF disimpan di ${qResult.getOrThrow()}")
                                            onDismiss()
                                        }
                                        else -> {
                                            pendingPdfBytes = bytes
                                            createDocumentLauncher.launch(fileName)
                                        }
                                    }
                                } catch (t: Throwable) {
                                    onShowMessage("Gagal membuat PDF: ${t.localizedMessage ?: "Error"}")
                                } finally {
                                    isProcessing = false
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        containerColor = SecondarySky,
                        contentColor = InkBlack,
                        shadowOffset = 2.5.dp,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Download,
                                contentDescription = null,
                                tint = InkBlack,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )

                    JejakRpButton(
                        text = if (isProcessing) "Proses..." else "Bagikan",
                        onClick = {
                            if (isProcessing) return@JejakRpButton
                            isProcessing = true
                            scope.launch {
                                try {
                                    val uriResult = withContext(Dispatchers.IO) {
                                        val bytes = ReportPdfGenerator.generatePdfBytes(pdfSpec)
                                        ReportPdfGenerator.prepareSharePdfUri(context, fileName, bytes)
                                    }
                                    uriResult.onSuccess { uri ->
                                        ReportPdfGenerator.launchSharePdfIntent(
                                            context = context,
                                            uri = uri,
                                            fileName = fileName,
                                            subject = "${pdfSpec.title} - ${pdfSpec.periodLabel}"
                                        ).onFailure { err ->
                                            onShowMessage("Tidak ada aplikasi untuk membagikan PDF: ${err.localizedMessage ?: "Error"}")
                                        }
                                        onDismiss()
                                    }.onFailure { err ->
                                        onShowMessage("Gagal menyiapkan file PDF: ${err.localizedMessage ?: "Error"}")
                                    }
                                } catch (t: Throwable) {
                                    onShowMessage("Gagal membuat PDF: ${t.localizedMessage ?: "Error"}")
                                } finally {
                                    isProcessing = false
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        containerColor = PrimaryPink,
                        contentColor = InkBlack,
                        shadowOffset = 2.5.dp,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = null,
                                tint = InkBlack,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { if (!isProcessing) onDismiss() }) {
                Text("Tutup", color = InkVariant)
            }
        }
    )
}
