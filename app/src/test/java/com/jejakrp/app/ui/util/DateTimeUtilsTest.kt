package com.jejakrp.app.ui.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class DateTimeUtilsTest {

    @Test
    fun formatRelativeDateLabel_distinguishesTodayYesterdayAndOlder() {
        val now = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 12, 15, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val todayMorning = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 12, 8, 30, 0)
        }.timeInMillis

        val yesterday = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 11, 21, 0, 0)
        }.timeInMillis

        val older = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 1, 10, 0, 0)
        }.timeInMillis

        assertTrue(DateTimeUtils.isToday(todayMorning, now))
        assertFalse(DateTimeUtils.isToday(yesterday, now))
        assertTrue(DateTimeUtils.isYesterday(yesterday, now))

        assertEquals("Hari Ini", DateTimeUtils.formatRelativeDateLabel(todayMorning, now))
        assertEquals("Kemarin", DateTimeUtils.formatRelativeDateLabel(yesterday, now))
        assertEquals(DateTimeUtils.formatDateShort(older), DateTimeUtils.formatRelativeDateLabel(older, now))
    }

    @Test
    fun formatTimeLabel_formatsHourAndMinute() {
        val millis = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 12, 9, 5, 0)
        }.timeInMillis

        val formatted = DateTimeUtils.formatTimeLabel(millis)
        assertTrue(formatted.length == 5)
    }
}
