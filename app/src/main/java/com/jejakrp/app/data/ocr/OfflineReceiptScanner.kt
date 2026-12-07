package com.jejakrp.app.data.ocr

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.jejakrp.app.data.model.ReceiptScanResult
import com.jejakrp.app.data.model.ScannedReceiptItem
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.abs
import kotlin.math.max

/**
 * Pemindai struk belanja 100% offline menggunakan Google ML Kit Text Recognition (bundled)
 * dan parser teks struk Indonesia (mendukung format 1-baris, 2-baris Alfamart/Indomaret,
 * dan angka desimal ,00/.00).
 */
object OfflineReceiptScanner {

    private val recognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    suspend fun scanFromUri(context: Context, uri: Uri): ReceiptScanResult {
        val image = InputImage.fromFilePath(context, uri)
        val visionText = recognize(image)
        return parseVisionText(visionText, imageUriString = uri.toString())
    }

    suspend fun scanFromBitmap(
        bitmap: Bitmap,
        rotationDegrees: Int = 0,
        imageUriString: String? = null
    ): ReceiptScanResult {
        val image = InputImage.fromBitmap(bitmap, rotationDegrees)
        val visionText = recognize(image)
        return parseVisionText(visionText, imageUriString = imageUriString)
    }

    private suspend fun recognize(image: InputImage): Text =
        suspendCancellableCoroutine { cont ->
            recognizer.process(image)
                .addOnSuccessListener { result ->
                    if (cont.isActive) cont.resume(result)
                }
                .addOnFailureListener { error ->
                    if (cont.isActive) cont.resumeWithException(error)
                }
        }

    fun parseVisionText(visionText: Text, imageUriString: String? = null): ReceiptScanResult {
        val reconstructedRows = mergeRowsByYCoordinate(visionText)
        val rawText = if (reconstructedRows.isNotEmpty()) {
            reconstructedRows.joinToString("\n")
        } else {
            visionText.text
        }
        return parseReceiptLines(reconstructedRows, rawText, imageUriString)
    }

    /**
     * Menggabungkan fragmen teks ML Kit yang berada pada baris vertikal yang sama
     * (misalnya nama barang di kiri dan harga di kanan yang terpisah blok).
     */
    private fun mergeRowsByYCoordinate(visionText: Text): List<String> {
        val allLines = visionText.textBlocks.flatMap { it.lines }
        if (allLines.isEmpty()) return emptyList()

        val sorted = allLines.sortedBy { it.boundingBox?.top ?: 0 }
        val rows = mutableListOf<MutableList<Text.Line>>()

        for (line in sorted) {
            val box = line.boundingBox
            if (box == null) {
                rows.add(mutableListOf(line))
                continue
            }
            val centerY = (box.top + box.bottom) / 2
            val lineHeight = max(box.height(), 18)

            val matchingRow = rows.lastOrNull()?.let { lastRow ->
                val refCenters = lastRow.mapNotNull { it.boundingBox?.let { b -> (b.top + b.bottom) / 2 } }
                if (refCenters.isNotEmpty()) {
                    val avgCenterY = refCenters.average()
                    val tolerance = max((lineHeight * 0.85f).toInt(), 24)
                    if (abs(centerY - avgCenterY) <= tolerance) lastRow else null
                } else null
            }

            if (matchingRow != null) {
                matchingRow.add(line)
            } else {
                rows.add(mutableListOf(line))
            }
        }

        return rows.mapNotNull { row ->
            val joined = row
                .sortedBy { it.boundingBox?.left ?: 0 }
                .joinToString(" ") { it.text.trim() }
                .trim()
            joined.takeIf { it.isNotEmpty() }
        }
    }

    // Menangkap nominal Rupiah dengan atau tanpa desimal ,00 / .00 di akhir
    private val priceRegex = Regex(
        pattern = """(?i)(?:rp\.?\s*)?(\d{1,3}(?:[.,]\d{3})+|\d{4,8})(?:[.,]00)?(?:\s*,-)?"""
    )

    private val qtyPriceRegex = Regex(
        pattern = """(?i)^\s*\d+\s*(?:[xX*@]|pcs|btl|bks|kg)?\s*"""
    )

    private val grandTotalKeywords = listOf(
        "grand total", "total bayar", "total belanja", "total tagihan", "total pembayaran", "net total"
    )

    private val totalKeywordRegex = Regex(
        pattern = """(?i)\b(grand\s*total|total\s*bayar|total\s*belanja|total\s*tagihan|total|jumlah|amount)\b"""
    )

    private val skipWordRegex = Regex(
        pattern = """(?i)\b(subtotal|sub\s*total|tunai|cash|kembali|kembalian|change|debit|kredit|credit|qris|edc|bayar|ppn|pb1|tax|pajak|service|diskon|discount|potongan|voucher|telp|npwp|struk|kasir|cashier|terima\s*kasih|thank\s*you|jl\.?|jalan|tanggal|tgl|wib|wita|wit|ref)\b"""
    )

    private val headerMetaRegex = Regex(
        pattern = """(?i)^(jl\.|jalan|npwp|telp|tel\.|hp\.|struk|no\.|kasir|tgl|tanggal)"""
    )

    fun parseReceiptLines(
        lines: List<String>,
        rawText: String,
        imageUriString: String? = null
    ): ReceiptScanResult {
        val cleanedLines = lines.map { it.trim() }.filter { it.isNotEmpty() }
        val merchantName = detectMerchantName(cleanedLines)
        val items = mutableListOf<ScannedReceiptItem>()
        var explicitTotal = 0L
        var grandTotal = 0L
        var maxPriceSeen = 0L

        var pendingItemName: String? = null
        var pendingTotalLine = false
        var pendingGrandTotalLine = false

        for ((index, line) in cleanedLines.withIndex()) {
            val lower = line.lowercase()
            val priceMatches = priceRegex.findAll(line).toList()
            val parsedPrice = priceMatches.lastOrNull()?.let { match ->
                extractRupiahValue(match.groupValues[1], line, match.range)
            } ?: 0L

            if (parsedPrice > maxPriceSeen) {
                maxPriceSeen = parsedPrice
            }

            // Jika baris sebelumnya adalah label "TOTAL" / "TOTAL BELANJA" tanpa angka, pasang dengan angka baris ini
            if (pendingTotalLine && parsedPrice >= 500L) {
                if (pendingGrandTotalLine) {
                    grandTotal = parsedPrice
                } else {
                    explicitTotal = parsedPrice
                }
                pendingTotalLine = false
                pendingGrandTotalLine = false
                pendingItemName = null
                continue
            }

            val isSubtotal = lower.contains("subtotal") || lower.contains("sub total") || lower.contains("sub-total")
            val isGrandTotal = !isSubtotal && grandTotalKeywords.any { lower.contains(it) }
            val isTotalLine = !isSubtotal && totalKeywordRegex.containsMatchIn(line)

            if (isGrandTotal || isTotalLine) {
                pendingItemName = null
                if (parsedPrice >= 500L) {
                    if (isGrandTotal) grandTotal = parsedPrice else explicitTotal = parsedPrice
                    pendingTotalLine = false
                    pendingGrandTotalLine = false
                } else {
                    pendingTotalLine = true
                    pendingGrandTotalLine = isGrandTotal
                }
                continue
            }

            if (skipWordRegex.containsMatchIn(line)) {
                pendingItemName = null
                pendingTotalLine = false
                continue
            }

            // Hindari baris alamat / header toko di paling atas menjadi item belanja
            if (index == 0 && line.equals(merchantName, ignoreCase = true) && parsedPrice == 0L) {
                continue
            }
            if (headerMetaRegex.containsMatchIn(line) && parsedPrice == 0L) {
                pendingItemName = null
                continue
            }

            if (parsedPrice >= 500L && priceMatches.isNotEmpty()) {
                val lastMatch = priceMatches.last()
                val beforePrice = line.substring(0, lastMatch.range.first)
                    .replace(Regex("""(?i)\s+\d+\s*[xX*@]\s*$"""), "")
                    .replace(Regex("""\s+\d{1,2}\s*$"""), "")
                    .trim(' ', '-', ':', '.', '*', '@')

                // Bersihkan sisa pola "2 x 3.500" jika harga satuan ikut tertangkap di beforePrice
                val cleanedInlineName = beforePrice
                    .replace(Regex("""(?i)\b\d+\s*[xX*@]\s*(?:rp\.?\s*)?\d[\d.,]*\s*$"""), "")
                    .replace(Regex("""(?i)^\s*\d+\s*[xX*]\s*(?:rp\.?\s*)?\d[\d.,]*\s*"""), "")
                    .trim(' ', '-', ':', '.', '*')

                val resolvedName = when {
                    cleanedInlineName.count { it.isLetter() } >= 2 -> cleanedInlineName
                    !pendingItemName.isNullOrBlank() -> pendingItemName!!
                    else -> ""
                }

                if (resolvedName.count { it.isLetter() } >= 2) {
                    val (catId, catName, emoji) = categorizeItem(resolvedName)
                    items.add(
                        ScannedReceiptItem(
                            id = "ocr-$index-${System.currentTimeMillis()}",
                            name = resolvedName.take(40),
                            amount = parsedPrice,
                            categoryId = catId,
                            categoryName = catName,
                            emoji = emoji
                        )
                    )
                }
                pendingItemName = null
            } else {
                // Baris teks tanpa harga: kandidat nama barang untuk pola struk 2 baris (Alfamart/Indomaret)
                val cleanCandidate = line
                    .replace(qtyPriceRegex, "")
                    .trim(' ', '-', ':', '.', '*')
                val letters = cleanCandidate.count { it.isLetter() }
                val digits = cleanCandidate.count { it.isDigit() }
                // Abaikan baris yang isinya sebagian besar angka/kode/tanggal
                pendingItemName = if (letters >= 3 && letters >= digits && !headerMetaRegex.containsMatchIn(cleanCandidate)) {
                    cleanCandidate
                } else {
                    null
                }
            }
        }

        val itemsSum = items.sumOf { it.amount }
        val finalTotal = when {
            grandTotal > 0L -> grandTotal
            explicitTotal > 0L -> explicitTotal
            itemsSum > 0L -> itemsSum
            else -> maxPriceSeen
        }

        val finalItems = if (items.isEmpty() && finalTotal > 0L) {
            val (catId, catName, emoji) = categorizeItem(merchantName)
            listOf(
                ScannedReceiptItem(
                    id = "ocr-summary-${System.currentTimeMillis()}",
                    name = "Belanja $merchantName".take(40),
                    amount = finalTotal,
                    categoryId = catId,
                    categoryName = catName,
                    emoji = emoji
                )
            )
        } else {
            items
        }

        return ReceiptScanResult(
            merchantName = merchantName,
            detectedTotal = finalTotal,
            items = finalItems,
            rawText = rawText,
            imageUriString = imageUriString,
            isFromRealOcr = true
        )
    }

    private fun detectMerchantName(lines: List<String>): String {
        val candidate = lines.firstOrNull { line ->
            val trimmed = line.trim()
            val letters = trimmed.count { it.isLetter() }
            letters >= 3 && !headerMetaRegex.containsMatchIn(trimmed)
        }
        return candidate?.trim()?.take(30) ?: "Struk Belanja"
    }

    private fun extractRupiahValue(digitsGroup: String, fullLine: String, range: IntRange): Long {
        val beforeChar = fullLine.getOrNull(range.first - 1)
        val afterChar = fullLine.getOrNull(range.last + 1)
        if (beforeChar == '/' || afterChar == '/' || beforeChar == '-') {
            return 0L
        }
        val clean = digitsGroup.replace(".", "").replace(",", "")
        val value = clean.toLongOrNull() ?: return 0L
        return if (value in 500L..100_000_000L) value else 0L
    }

    private fun categorizeItem(text: String): Triple<String, String, String> {
        val lower = text.lowercase()
        return when {
            listOf(
                "kopi", "coffee", "latte", "matcha", "teh", "tea", "boba", "jus",
                "nasi", "mie", "indomie", "ayam", "bakso", "soto", "roti", "bread",
                "cake", "croissant", "makan", "susu", "milk", "indomilk", "aqua",
                "air", "snack", "es "
            ).any { lower.contains(it) } -> Triple("food", "Makan", "🍔")

            listOf(
                "bensin", "pertamax", "pertalite", "solar", "shell", "spbu",
                "parkir", "tol", "ojek", "grab", "gojek", "tiket", "kereta", "bus"
            ).any { lower.contains(it) } -> Triple("transport", "Transport", "🛵")

            listOf(
                "pln", "listrik", "token", "pulsa", "paket data", "kuota",
                "internet", "wifi", "pdam", "bpjs", "tagihan"
            ).any { lower.contains(it) } -> Triple("bills", "Tagihan", "⚡")

            listOf(
                "game", "netflix", "spotify", "bioskop", "cinema", "tiket film", "steam"
            ).any { lower.contains(it) } -> Triple("entertainment", "Hiburan", "🎮")

            listOf(
                "gym", "olahraga", "vitamin", "obat", "apotek", "kimia farma"
            ).any { lower.contains(it) } -> Triple("sport", "Olahraga", "🏃")

            listOf(
                "donasi", "infaq", "zakat", "sedekah"
            ).any { lower.contains(it) } -> Triple("donation", "Donasi", "🤲")

            else -> Triple("shopping", "Belanja", "🛒")
        }
    }
}
