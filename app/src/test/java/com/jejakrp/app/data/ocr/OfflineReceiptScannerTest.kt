package com.jejakrp.app.data.ocr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineReceiptScannerTest {

    @Test
    fun parseIndonesianReceipt_extractsMerchantItemsAndTotal() {
        val lines = listOf(
            "SUPERINDO EXPRESS",
            "JL. SUDIRMAN NO 12",
            "INDOMILK UHT 250ML 1 7.500",
            "ROTI TAWAR SARI ROTI 1 15.000",
            "KOPI KENANGAN MANTAN 1 22.000",
            "SUBTOTAL 44.500",
            "TOTAL 44.500",
            "TUNAI 50.000",
            "KEMBALI 5.500"
        )

        val result = OfflineReceiptScanner.parseReceiptLines(lines, lines.joinToString("\n"))

        assertEquals("SUPERINDO EXPRESS", result.merchantName)
        assertEquals(44_500L, result.detectedTotal)
        assertEquals(3, result.items.size)
        assertEquals("INDOMILK UHT 250ML", result.items[0].name)
        assertEquals(7_500L, result.items[0].amount)
        assertEquals(15_000L, result.items[1].amount)
        assertEquals(22_000L, result.items[2].amount)
        assertEquals("food", result.items[2].categoryId)
        assertTrue(result.isFromRealOcr)
    }

    @Test
    fun parseTwoLineIndonesianReceipt_pairsItemNamesWithPrices() {
        val lines = listOf(
            "ALFAMART MELATI",
            "INDOMIE GORENG SPECIAL",
            "2 x 3.500   7.000",
            "AQUA BOTOL 600ML",
            "1 x 4.000   4.000",
            "TOTAL BELANJA",
            "Rp 11.000,00"
        )

        val result = OfflineReceiptScanner.parseReceiptLines(lines, lines.joinToString("\n"))

        assertEquals("ALFAMART MELATI", result.merchantName)
        assertEquals(11_000L, result.detectedTotal)
        assertEquals(2, result.items.size)
        assertEquals("INDOMIE GORENG SPECIAL", result.items[0].name)
        assertEquals(7_000L, result.items[0].amount)
        assertEquals("AQUA BOTOL 600ML", result.items[1].name)
        assertEquals(4_000L, result.items[1].amount)
    }
}
