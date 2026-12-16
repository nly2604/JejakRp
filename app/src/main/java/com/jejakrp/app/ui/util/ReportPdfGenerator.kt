package com.jejakrp.app.ui.util

import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.jejakrp.app.data.model.AccountWallet
import com.jejakrp.app.data.model.TopCategorySpend
import com.jejakrp.app.data.model.Transaction
import com.jejakrp.app.data.model.TransactionType
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

data class ReportPdfSpec(
    val title: String,
    val periodLabel: String,
    val totalIncome: Long,
    val totalExpense: Long,
    val savingRate: Double? = null,
    val topCategories: List<TopCategorySpend> = emptyList(),
    val wallets: List<AccountWallet> = emptyList(),
    val transactions: List<Transaction> = emptyList()
)

object ReportPdfGenerator {
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_X = 40f
    private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN_X * 2)
    private const val TOP_Y = 44f
    private const val BOTTOM_Y = PAGE_HEIGHT - 46f

    private val idLocale = Locale.forLanguageTag("id-ID")

    fun buildPdfFileName(prefix: String, periodLabel: String): String {
        val safePeriod = periodLabel
            .lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .ifBlank { "laporan" }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        return "${prefix}_${safePeriod}_$stamp.pdf"
    }

    /**
     * Menghasilkan dokumen PDF A4 asli dalam bentuk ByteArray menggunakan PdfDocument Android.
     */
    fun generatePdfBytes(spec: ReportPdfSpec): ByteArray {
        val document = PdfDocument()
        val printedAt = SimpleDateFormat("dd MMM yyyy, HH:mm", idLocale).format(Date())
        val txDateFormatter = SimpleDateFormat("dd/MM/yy", idLocale)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1D192B")
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#5B5368")
            textSize = 10.5f
            typeface = Typeface.DEFAULT
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1D192B")
            textSize = 12.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1D192B")
            textSize = 10f
            typeface = Typeface.DEFAULT
        }
        val bodyBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1D192B")
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#6D657A")
            textSize = 9f
            typeface = Typeface.DEFAULT
        }
        val incomePaint = Paint(bodyBoldPaint).apply {
            color = Color.parseColor("#0D7A5F")
        }
        val expensePaint = Paint(bodyBoldPaint).apply {
            color = Color.parseColor("#B92D3B")
        }
        val headerBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FBE0EC")
            style = Paint.Style.FILL
        }
        val boxBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F8F6F2")
            style = Paint.Style.FILL
        }
        val rowAltPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F4F8FB")
            style = Paint.Style.FILL
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1D192B")
            style = Paint.Style.STROKE
            strokeWidth = 1.2f
        }
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D5CFDC")
            strokeWidth = 0.8f
        }

        var pageNumber = 1
        var currentPage = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
        var canvas = currentPage.canvas
        var y = TOP_Y

        fun drawFooter(targetCanvas: Canvas, pageNum: Int) {
            targetCanvas.drawLine(MARGIN_X, BOTTOM_Y + 12f, PAGE_WIDTH - MARGIN_X, BOTTOM_Y + 12f, dividerPaint)
            targetCanvas.drawText("Dibuat oleh JejakRp • $printedAt", MARGIN_X, BOTTOM_Y + 26f, mutedPaint)
            val pageLabel = "Halaman $pageNum"
            val width = mutedPaint.measureText(pageLabel)
            targetCanvas.drawText(pageLabel, PAGE_WIDTH - MARGIN_X - width, BOTTOM_Y + 26f, mutedPaint)
        }

        fun ensureSpace(neededHeight: Float, repeatTableHeader: (() -> Unit)? = null) {
            if (y + neededHeight <= BOTTOM_Y) return
            drawFooter(canvas, pageNumber)
            document.finishPage(currentPage)
            pageNumber++
            currentPage = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
            canvas = currentPage.canvas
            y = TOP_Y
            repeatTableHeader?.invoke()
        }

        fun drawTextRight(text: String, rightX: Float, baselineY: Float, paint: Paint) {
            val w = paint.measureText(text)
            canvas.drawText(text, rightX - w, baselineY, paint)
        }

        fun ellipsize(text: String, maxWidth: Float, paint: Paint): String {
            val clean = text.trim().ifEmpty { "-" }
            if (paint.measureText(clean) <= maxWidth) return clean
            var end = clean.length
            while (end > 1 && paint.measureText(clean.substring(0, end) + "...") > maxWidth) {
                end--
            }
            return clean.substring(0, end) + "..."
        }

        try {
            // Header Banner
            val headerRect = RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + 66f)
            canvas.drawRoundRect(headerRect, 10f, 10f, headerBgPaint)
            canvas.drawRoundRect(headerRect, 10f, 10f, borderPaint)
            canvas.drawText(spec.title, MARGIN_X + 16f, y + 27f, titlePaint)
            canvas.drawText("Periode: ${spec.periodLabel}", MARGIN_X + 16f, y + 46f, subtitlePaint)
            drawTextRight("Dicetak: $printedAt", PAGE_WIDTH - MARGIN_X - 16f, y + 46f, mutedPaint)
            y += 84f

            // Ringkasan Keuangan
            val netCashflow = spec.totalIncome - spec.totalExpense
            val netPrefix = if (netCashflow >= 0L) "+" else "-"
            val summaryHeight = if (spec.savingRate != null) 106f else 88f
            val summaryRect = RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + summaryHeight)
            canvas.drawRoundRect(summaryRect, 8f, 8f, boxBgPaint)
            canvas.drawRoundRect(summaryRect, 8f, 8f, borderPaint)

            var sy = y + 22f
            canvas.drawText("RINGKASAN KEUANGAN", MARGIN_X + 14f, sy, sectionPaint)
            sy += 20f
            canvas.drawText("Total Pemasukan", MARGIN_X + 14f, sy, bodyPaint)
            drawTextRight("+${formatRupiah(spec.totalIncome)}", PAGE_WIDTH - MARGIN_X - 14f, sy, incomePaint)
            sy += 17f
            canvas.drawText("Total Pengeluaran", MARGIN_X + 14f, sy, bodyPaint)
            drawTextRight("-${formatRupiah(spec.totalExpense)}", PAGE_WIDTH - MARGIN_X - 14f, sy, expensePaint)
            sy += 17f
            canvas.drawText("Selisih Bersih (${spec.transactions.size} transaksi)", MARGIN_X + 14f, sy, bodyBoldPaint)
            drawTextRight(
                "$netPrefix${formatRupiah(abs(netCashflow))}",
                PAGE_WIDTH - MARGIN_X - 14f,
                sy,
                if (netCashflow >= 0L) incomePaint else expensePaint
            )
            if (spec.savingRate != null) {
                sy += 17f
                canvas.drawText("Persentase Tersimpan", MARGIN_X + 14f, sy, bodyPaint)
                drawTextRight(
                    "${String.format(Locale.US, "%.1f", spec.savingRate)}%",
                    PAGE_WIDTH - MARGIN_X - 14f,
                    sy,
                    bodyBoldPaint
                )
            }
            y += summaryHeight + 18f

            // Top Pengeluaran (jika ada)
            if (spec.topCategories.isNotEmpty()) {
                ensureSpace(36f + spec.topCategories.size * 18f)
                canvas.drawText("PENGELUARAN TERBESAR PER KATEGORI", MARGIN_X, y, sectionPaint)
                y += 10f
                canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, borderPaint)
                y += 16f
                spec.topCategories.forEach { cat ->
                    ensureSpace(20f)
                    canvas.drawText(ellipsize(cat.name, 260f, bodyPaint), MARGIN_X + 4f, y, bodyPaint)
                    drawTextRight("${cat.percentage}%", PAGE_WIDTH - MARGIN_X - 120f, y, mutedPaint)
                    drawTextRight(formatRupiah(cat.amount), PAGE_WIDTH - MARGIN_X - 4f, y, expensePaint)
                    y += 18f
                }
                y += 10f
            }

            // Ringkasan Kantong Keuangan (jika ada)
            if (spec.wallets.isNotEmpty()) {
                ensureSpace(44f)
                canvas.drawText("SALDO KANTONG KEUANGAN", MARGIN_X, y, sectionPaint)
                y += 10f
                canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, borderPaint)
                y += 16f
                spec.wallets.forEach { wallet ->
                    ensureSpace(20f)
                    canvas.drawText(
                        ellipsize("${wallet.name} (${wallet.typeLabel})", 320f, bodyPaint),
                        MARGIN_X + 4f,
                        y,
                        bodyPaint
                    )
                    drawTextRight(formatRupiah(wallet.balance), PAGE_WIDTH - MARGIN_X - 4f, y, bodyBoldPaint)
                    y += 18f
                }
                y += 10f
            }

            // Tabel Daftar Transaksi
            val colDateX = MARGIN_X + 4f
            val colDescX = MARGIN_X + 64f
            val colCatX = MARGIN_X + 244f
            val colWalletX = MARGIN_X + 334f
            val colAmountRightX = PAGE_WIDTH - MARGIN_X - 4f

            fun drawTxTableHeader() {
                canvas.drawText("DAFTAR TRANSAKSI", MARGIN_X, y, sectionPaint)
                y += 8f
                val thRect = RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + 22f)
                canvas.drawRect(thRect, headerBgPaint)
                canvas.drawRect(thRect, borderPaint)
                val textY = y + 14.5f
                canvas.drawText("Tanggal", colDateX, textY, bodyBoldPaint)
                canvas.drawText("Keterangan", colDescX, textY, bodyBoldPaint)
                canvas.drawText("Kategori", colCatX, textY, bodyBoldPaint)
                canvas.drawText("Kantong", colWalletX, textY, bodyBoldPaint)
                drawTextRight("Nominal", colAmountRightX, textY, bodyBoldPaint)
                y += 22f
            }

            ensureSpace(56f)
            drawTxTableHeader()

            if (spec.transactions.isEmpty()) {
                val emptyRect = RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + 26f)
                canvas.drawRect(emptyRect, boxBgPaint)
                canvas.drawLine(MARGIN_X, y + 26f, PAGE_WIDTH - MARGIN_X, y + 26f, dividerPaint)
                canvas.drawText("Tidak ada transaksi pada periode ini.", colDateX, y + 17f, mutedPaint)
                y += 26f
            } else {
                spec.transactions.forEachIndexed { index, tx ->
                    val rowHeight = 21f
                    ensureSpace(rowHeight + 4f) { drawTxTableHeader() }

                    if (index % 2 == 1) {
                        canvas.drawRect(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + rowHeight, rowAltPaint)
                    }
                    canvas.drawLine(MARGIN_X, y + rowHeight, PAGE_WIDTH - MARGIN_X, y + rowHeight, dividerPaint)

                    val textY = y + 14f
                    val dateText = txDateFormatter.format(Date(tx.createdAtMillis))
                    val isIncome = tx.type == TransactionType.INCOME
                    val isTransfer = tx.type == TransactionType.TRANSFER
                    val amountText = when {
                        isTransfer && tx.targetId != null && !tx.destinationWalletName.isNullOrBlank() ->
                            "+${formatRupiah(tx.amount)}"
                        isTransfer && !tx.destinationWalletName.isNullOrBlank() ->
                            formatRupiah(tx.amount)
                        isTransfer ->
                            "-${formatRupiah(tx.amount)}"
                        else ->
                            formatSignedRupiah(tx.amount, isIncome)
                    }
                    val amountPaint = when {
                        isIncome -> incomePaint
                        isTransfer -> bodyBoldPaint
                        else -> expensePaint
                    }
                    val walletLabel = when {
                        tx.walletName.isBlank() && !tx.destinationWalletName.isNullOrBlank() ->
                            "Target -> ${tx.destinationWalletName}"
                        !tx.destinationWalletName.isNullOrBlank() ->
                            "${tx.walletName} -> ${tx.destinationWalletName}"
                        else -> tx.walletName
                    }

                    canvas.drawText(dateText, colDateX, textY, mutedPaint)
                    canvas.drawText(ellipsize(tx.title, 170f, bodyPaint), colDescX, textY, bodyPaint)
                    canvas.drawText(ellipsize(tx.categoryName, 82f, bodyPaint), colCatX, textY, mutedPaint)
                    canvas.drawText(ellipsize(walletLabel, 86f, bodyPaint), colWalletX, textY, mutedPaint)
                    drawTextRight(amountText, colAmountRightX, textY, amountPaint)
                    y += rowHeight
                }
            }

            drawFooter(canvas, pageNumber)
            document.finishPage(currentPage)

            val output = ByteArrayOutputStream()
            document.writeTo(output)
            return output.toByteArray()
        } finally {
            document.close()
        }
    }

    /**
     * Menyimpan file PDF langsung ke folder Download/JejakRp pada Android 10+ (API 29+).
     * Mengembalikan path/nama file bila sukses, atau null jika perlu memakai SAF CreateDocument (< API 29).
     */
    fun savePdfToDownloadsQPlus(context: Context, fileName: String, pdfBytes: ByteArray): Result<String>? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        return runCatching {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/JejakRp")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: error("Gagal membuat file PDF di folder Download.")
            try {
                resolver.openOutputStream(uri)?.use { out ->
                    out.write(pdfBytes)
                    out.flush()
                } ?: error("Tidak dapat menulis ke file PDF.")
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                "Download/JejakRp/$fileName"
            } catch (t: Throwable) {
                resolver.delete(uri, null, null)
                throw t
            }
        }
    }

    fun writePdfToUri(context: Context, uri: Uri, pdfBytes: ByteArray): Result<Unit> = runCatching {
        context.contentResolver.openOutputStream(uri)?.use { out ->
            out.write(pdfBytes)
            out.flush()
        } ?: error("Tidak dapat membuka lokasi penyimpanan PDF.")
    }

    fun prepareSharePdfUri(
        context: Context,
        fileName: String,
        pdfBytes: ByteArray
    ): Result<Uri> = runCatching {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val pdfFile = File(exportDir, fileName)
        pdfFile.outputStream().use { out ->
            out.write(pdfBytes)
            out.flush()
        }
        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
    }

    fun launchSharePdfIntent(
        context: Context,
        uri: Uri,
        fileName: String,
        subject: String
    ): Result<Unit> = runCatching {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newRawUri(fileName, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Bagikan Laporan PDF"))
    }
}
