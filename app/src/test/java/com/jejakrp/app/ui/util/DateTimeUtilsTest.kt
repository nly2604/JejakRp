package com.jejakrp.app.ui.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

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

    @Test
    fun combineDateWithTime_preservesPickedDateAndLocalTime() {
        val pickedUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(2026, Calendar.DECEMBER, 10, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val timeSource = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 14, 14, 25, 30)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val combined = DateTimeUtils.combineDateWithTime(pickedUtc, timeSource)
        val resultCal = Calendar.getInstance().apply { timeInMillis = combined }

        assertEquals(2026, resultCal.get(Calendar.YEAR))
        assertEquals(Calendar.DECEMBER, resultCal.get(Calendar.MONTH))
        assertEquals(10, resultCal.get(Calendar.DAY_OF_MONTH))
        assertEquals(14, resultCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(25, resultCal.get(Calendar.MINUTE))
    }
}
