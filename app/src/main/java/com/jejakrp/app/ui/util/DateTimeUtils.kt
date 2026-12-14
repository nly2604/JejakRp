package com.jejakrp.app.ui.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateTimeUtils {
    private val idLocale = Locale.forLanguageTag("id-ID")

    fun isSameDay(millisA: Long, millisB: Long): Boolean {
        val calA = Calendar.getInstance().apply { timeInMillis = millisA }
        val calB = Calendar.getInstance().apply { timeInMillis = millisB }
        return calA.get(Calendar.YEAR) == calB.get(Calendar.YEAR) &&
            calA.get(Calendar.DAY_OF_YEAR) == calB.get(Calendar.DAY_OF_YEAR)
    }

    fun isToday(millis: Long, nowMillis: Long = System.currentTimeMillis()): Boolean =
        isSameDay(millis, nowMillis)

    fun isYesterday(millis: Long, nowMillis: Long = System.currentTimeMillis()): Boolean {
        val yesterday = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, -1)
        }
        return isSameDay(millis, yesterday.timeInMillis)
    }

    fun yesterdayMillis(nowMillis: Long = System.currentTimeMillis()): Long {
        return Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, -1)
        }.timeInMillis
    }

    fun formatDateShort(millis: Long): String {
        val formatter = SimpleDateFormat("dd MMM yyyy", idLocale)
        return formatter.format(Date(millis))
    }

    fun formatRelativeDateLabel(millis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        return when {
            isToday(millis, nowMillis) -> "Hari Ini"
            isYesterday(millis, nowMillis) -> "Kemarin"
            else -> formatDateShort(millis)
        }
    }

    fun formatTimeLabel(millis: Long): String {
        val formatter = SimpleDateFormat("HH:mm", idLocale)
        return formatter.format(Date(millis))
    }

    /**
     * Menggabungkan tanggal pilihan Material3 DatePicker (UTC midnight) dengan jam lokal saat ini.
     */
    fun combineDateWithTime(
        pickedUtcDateMillis: Long,
        timeSourceMillis: Long = System.currentTimeMillis()
    ): Long {
        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = pickedUtcDateMillis
        }
        val localCal = Calendar.getInstance().apply {
            timeInMillis = timeSourceMillis
            set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
            set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
        }
        return localCal.timeInMillis
    }
}
