package com.example.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FormatUtils {
    private val numberFormatThreadLocal = ThreadLocal.withInitial {
        NumberFormat.getIntegerInstance(Locale.US).apply {
            isGroupingUsed = true
        }
    }

    private val timeFormatThreadLocal = ThreadLocal.withInitial {
        SimpleDateFormat("hh:mm a", Locale.US)
    }

    private val dateFormatThreadLocal = ThreadLocal.withInitial {
        SimpleDateFormat("yyyy-MM-dd", Locale.US)
    }

    private val yearMonthFormatThreadLocal = ThreadLocal.withInitial {
        SimpleDateFormat("yyyy-MM", Locale.US)
    }

    private val shortDayMonthThreadLocal = ThreadLocal.withInitial {
        SimpleDateFormat("dd/MM", Locale.US)
    }

    private val displayDateFormatThreadLocal = ThreadLocal.withInitial {
        SimpleDateFormat("dd MMM, yyyy", Locale.US)
    }

    private val banglaLocale: Locale = Locale.forLanguageTag("bn-BD")

    private val banglaDisplayDateThreadLocal = ThreadLocal.withInitial {
        SimpleDateFormat("dd MMMM, yyyy", banglaLocale)
    }

    private val banglaFullDateThreadLocal = ThreadLocal.withInitial {
        SimpleDateFormat("EEEE, dd MMMM, yyyy", banglaLocale)
    }

    private val banglaMonthYearThreadLocal = ThreadLocal.withInitial {
        SimpleDateFormat("MMMM yyyy", banglaLocale)
    }

    private val printTimestampThreadLocal = ThreadLocal.withInitial {
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
    }

    private val dayMonthTimeThreadLocal = ThreadLocal.withInitial {
        SimpleDateFormat("dd/MM hh:mm a", Locale.US)
    }

    fun formatTaka(amount: Double): String {
        return "৳ " + (numberFormatThreadLocal.get() ?: NumberFormat.getIntegerInstance(Locale.US)).format(amount.toLong())
    }

    fun formatNumber(amount: Double): String {
        return (numberFormatThreadLocal.get() ?: NumberFormat.getIntegerInstance(Locale.US)).format(amount.toLong())
    }

    fun formatEditableAmount(amount: Double): String {
        if (amount <= 0.0) return "0"
        val asLong = amount.toLong()
        return if (kotlin.math.abs(amount - asLong.toDouble()) < 0.005) {
            asLong.toString()
        } else {
            "%.2f".format(Locale.US, amount).trimEnd('0').trimEnd('.')
        }
    }

    fun formatTime(timestamp: Long): String {
        return (timeFormatThreadLocal.get() ?: SimpleDateFormat("hh:mm a", Locale.US)).format(Date(timestamp))
    }

    fun formatDate(timestamp: Long): String {
        return (dateFormatThreadLocal.get() ?: SimpleDateFormat("yyyy-MM-dd", Locale.US)).format(Date(timestamp))
    }

    fun formatYearMonth(timestamp: Long): String {
        return (yearMonthFormatThreadLocal.get() ?: SimpleDateFormat("yyyy-MM", Locale.US)).format(Date(timestamp))
    }

    fun formatShortDayMonth(timestamp: Long): String {
        return (shortDayMonthThreadLocal.get() ?: SimpleDateFormat("dd/MM", Locale.US)).format(Date(timestamp))
    }

    fun formatDisplayDate(timestamp: Long): String {
        return (displayDateFormatThreadLocal.get() ?: SimpleDateFormat("dd MMM, yyyy", Locale.US)).format(Date(timestamp))
    }

    fun formatBanglaDisplayDate(timestamp: Long): String {
        return (banglaDisplayDateThreadLocal.get() ?: SimpleDateFormat("dd MMMM, yyyy", banglaLocale)).format(Date(timestamp))
    }

    fun formatBanglaFullDate(timestamp: Long): String {
        return (banglaFullDateThreadLocal.get() ?: SimpleDateFormat("EEEE, dd MMMM, yyyy", banglaLocale)).format(Date(timestamp))
    }

    fun formatBanglaMonthYear(dateOrYearMonth: String): String {
        val parsed = when {
            dateOrYearMonth.length >= 10 -> parseDate(dateOrYearMonth.take(10))
            dateOrYearMonth.length >= 7 -> parseDate("${dateOrYearMonth.take(7)}-01")
            else -> null
        } ?: Date()
        return (banglaMonthYearThreadLocal.get() ?: SimpleDateFormat("MMMM yyyy", banglaLocale)).format(parsed)
    }

    fun formatPrintTimestamp(timestamp: Long): String {
        return (printTimestampThreadLocal.get() ?: SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)).format(Date(timestamp))
    }

    fun formatDayMonthTime(timestamp: Long): String {
        return (dayMonthTimeThreadLocal.get() ?: SimpleDateFormat("dd/MM hh:mm a", Locale.US)).format(Date(timestamp))
    }

    fun parseDate(dateString: String): Date? {
        return runCatching {
            (dateFormatThreadLocal.get() ?: SimpleDateFormat("yyyy-MM-dd", Locale.US)).parse(dateString)
        }.getOrNull()
    }

    fun isValidDecimalInput(input: String): Boolean {
        var dotSeen = false
        for (ch in input) {
            if (ch == '.') {
                if (dotSeen) return false
                dotSeen = true
            } else if (!ch.isDigit()) {
                return false
            }
        }
        return true
    }
}

