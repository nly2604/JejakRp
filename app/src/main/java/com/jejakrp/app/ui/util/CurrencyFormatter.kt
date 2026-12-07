package com.jejakrp.app.ui.util

import java.text.NumberFormat
import java.util.Locale

private val indonesiaLocale = Locale.forLanguageTag("id-ID")

fun formatRupiah(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(indonesiaLocale)
    return "Rp ${formatter.format(amount)}"
}

fun formatSignedRupiah(amount: Long, isIncome: Boolean): String {
    val prefix = if (isIncome) "+" else "-"
    return "$prefix${formatRupiah(amount)}"
}

fun formatCompactMillions(amount: Long): String {
    val millions = amount / 1_000_000.0
    return if (millions >= 1.0) {
        String.format(indonesiaLocale, "%.1fjt", millions)
    } else {
        "${amount / 1_000}rb"
    }
}
