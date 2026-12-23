package com.example.data

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object CurrencyFormatter {
    private val indonesiaLocale = Locale.forLanguageTag("id-ID")
    private val numberFormat: NumberFormat
        get() = NumberFormat.getNumberInstance(indonesiaLocale).apply {
            maximumFractionDigits = 0
        }

    fun formatRupiah(amount: Long): String {
        val absValue = kotlin.math.abs(amount)
        return "Rp ${numberFormat.format(absValue)}"
    }

    fun formatSignedRupiah(amount: Long, type: TransactionType): String {
        val prefix = if (type == TransactionType.INCOME) "+" else "-"
        return "$prefix${formatRupiah(amount)}"
    }

    fun formatCompactRupiah(amount: Long): String {
        return when {
            amount >= 1_000_000L -> {
                val jt = amount / 1_000_000.0
                val text = if (jt % 1.0 == 0.0) {
                    jt.toLong().toString()
                } else {
                    String.format(indonesiaLocale, "%.1f", jt).replace('.', ',')
                }
                "Rp ${text}jt"
            }
            amount >= 1_000L -> {
                val rb = amount / 1_000L
                "Rp ${rb}rb"
            }
            else -> "Rp $amount"
        }
    }

    fun formatCompactLimit(amount: Long): String {
        return when {
            amount >= 1_000_000L -> {
                val jt = amount / 1_000_000.0
                val text = if (jt % 1.0 == 0.0) {
                    jt.toLong().toString()
                } else {
                    String.format(indonesiaLocale, "%.1f", jt).replace('.', ',')
                }
                "dari $text jt"
            }
            amount >= 1_000L -> "dari ${amount / 1_000L} rb"
            else -> "dari Rp $amount"
        }
    }

    private val shortMonths = listOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )

    private val fullMonths = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    fun formatYearMonthShort(yearMonth: String): String {
        val parts = yearMonth.split("-")
        if (parts.size != 2) return yearMonth
        val year = parts[0]
        val monthIndex = (parts[1].toIntOrNull() ?: 12).coerceIn(1, 12) - 1
        return "${shortMonths[monthIndex]} $year"
    }

    fun formatYearMonthFull(yearMonth: String): String {
        val parts = yearMonth.split("-")
        if (parts.size != 2) return yearMonth
        val year = parts[0]
        val monthIndex = (parts[1].toIntOrNull() ?: 12).coerceIn(1, 12) - 1
        return "${fullMonths[monthIndex]} $year"
    }

    fun formatTimestampShort(millis: Long): String {
        if (millis <= 0L) return "Belum pernah"
        val fmt = SimpleDateFormat("dd MMM yyyy, HH:mm", indonesiaLocale)
        return fmt.format(Date(millis))
    }

    fun formatTimeLabel(dayOffset: Int, yearMonth: String): String {
        val cal = Calendar.getInstance()
        val timeFmt = SimpleDateFormat("HH:mm", indonesiaLocale)
        return when (dayOffset) {
            0 -> "Hari ini, ${timeFmt.format(cal.time)}"
            1 -> "Kemarin, ${timeFmt.format(cal.time)}"
            else -> {
                val monthIdx = (yearMonth.substringAfter("-").toIntOrNull() ?: 12).coerceIn(1, 12) - 1
                val day = (22 - dayOffset).coerceIn(1, 28)
                "$day ${shortMonths[monthIdx]}"
            }
        }
    }

    fun shiftYearMonth(yearMonth: String, deltaMonths: Int): String {
        val parts = yearMonth.split("-")
        val year = parts.getOrNull(0)?.toIntOrNull() ?: 2026
        val month = (parts.getOrNull(1)?.toIntOrNull() ?: 12) - 1
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, deltaMonths)
        }
        return String.format(Locale.US, "%04d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
    }

    fun formatCsvDate(millis: Long): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(Date(millis))
    }
}
