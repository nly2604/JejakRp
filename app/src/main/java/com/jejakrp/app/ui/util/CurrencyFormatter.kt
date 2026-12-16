package com.jejakrp.app.ui.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import java.text.NumberFormat
import java.util.Locale

private val indonesiaLocale = Locale.forLanguageTag("id-ID")

fun formatRupiah(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(indonesiaLocale)
    val absFormatted = formatter.format(kotlin.math.abs(amount))
    return if (amount < 0L) "-Rp $absFormatted" else "Rp $absFormatted"
}

fun formatSignedRupiah(amount: Long, isIncome: Boolean): String {
    val prefix = if (isIncome) "+" else "-"
    return "$prefix${formatRupiah(kotlin.math.abs(amount))}"
}

fun formatCompactMillions(amount: Long): String {
    val millions = amount / 1_000_000.0
    return if (millions >= 1.0) {
        String.format(indonesiaLocale, "%.1fjt", millions)
    } else {
        "${amount / 1_000}rb"
    }
}

object ThousandSeparatorTransformation : VisualTransformation {
    private val formatter = NumberFormat.getNumberInstance(indonesiaLocale)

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
