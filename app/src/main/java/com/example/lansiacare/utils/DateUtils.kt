package com.example.lansiacare.utils

import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateUtils {
    private val apiFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val displayFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")
    private val indonesianMonths = listOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )
    private val indonesianFullMonths = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    fun formatToDisplay(dateString: String?): String {
        if (dateString.isNullOrBlank()) return "-"
        return try {
            val date = LocalDate.parse(dateString.take(10), apiFormatter)
            date.format(displayFormatter)
        } catch (_: Exception) {
            dateString
        }
    }

    fun formatToIndonesianLong(dateString: String?): String {
        if (dateString.isNullOrBlank()) return "-"
        return try {
            val date = LocalDate.parse(dateString.take(10), apiFormatter)
            val monthName = indonesianFullMonths[date.monthValue - 1]
            "${date.dayOfMonth} $monthName ${date.year}"
        } catch (_: Exception) {
            dateString
        }
    }

    fun extractDayAndMonth(dateString: String?): Pair<String, String> {
        if (dateString.isNullOrBlank()) return "--" to "---"
        return try {
            val date = LocalDate.parse(dateString.take(10), apiFormatter)
            val day = String.format(Locale.getDefault(), "%02d", date.dayOfMonth)
            val month = indonesianMonths[date.monthValue - 1]
            day to month
        } catch (_: Exception) {
            "--" to "---"
        }
    }

    fun calculateAge(birthDateString: String?): Int? {
        if (birthDateString.isNullOrBlank()) return null
        return try {
            val birthDate = LocalDate.parse(birthDateString.take(10), apiFormatter)
            Period.between(birthDate, LocalDate.now()).years.coerceAtLeast(0)
        } catch (_: Exception) {
            null
        }
    }

    fun todayIso(): String = LocalDate.now().format(apiFormatter)
}
