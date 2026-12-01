package com.example.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.security.MessageDigest
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max

object Formatters {
    private val localeId = Locale("id", "ID")

    fun formatCurrency(amount: Long, currencyCode: String = "IDR"): String {
        return when (currencyCode) {
            "USD" -> NumberFormat.getCurrencyInstance(Locale.US).format(amount)
            "MYR" -> "RM " + NumberFormat.getNumberInstance(localeId).format(amount)
            "SGD" -> "S$ " + NumberFormat.getNumberInstance(localeId).format(amount)
            else -> "Rp " + NumberFormat.getNumberInstance(localeId).format(amount)
        }
    }

    fun formatCompactCurrency(amount: Long, currencyCode: String = "IDR"): String {
        val prefix = when (currencyCode) {
            "USD" -> "$"
            "MYR" -> "RM "
            "SGD" -> "S$"
            else -> "Rp"
        }
        val abs = kotlin.math.abs(amount)
        val sign = if (amount < 0) "-" else ""
        return when {
            abs >= 1_000_000_000L -> String.format(localeId, "%s%s%.1fM", sign, prefix, abs / 1_000_000_000.0)
            abs >= 1_000_000L -> String.format(localeId, "%s%s%.1fjt", sign, prefix, abs / 1_000_000.0)
            abs >= 1_000L -> String.format(localeId, "%s%s%.0frb", sign, prefix, abs / 1_000.0)
            else -> "$sign$prefix$abs"
        }
    }

    fun formatDate(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", localeId)
        return sdf.format(Date(millis))
    }

    fun formatDateFull(millis: Long): String {
        val sdf = SimpleDateFormat("EEEE, dd MMMM yyyy", localeId)
        return sdf.format(Date(millis))
    }

    fun formatDateTime(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", localeId)
        return sdf.format(Date(millis))
    }

    fun formatTime(millis: Long): String {
        val sdf = SimpleDateFormat("HH:mm", localeId)
        return sdf.format(Date(millis))
    }

    fun formatTimeWithSeconds(millis: Long): String {
        val sdf = SimpleDateFormat("HH:mm:ss", localeId)
        return sdf.format(Date(millis))
    }

    fun monthKey(millis: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy-MM", Locale.US)
        return sdf.format(Date(millis))
    }

    fun monthLabel(monthKey: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM", Locale.US)
            val date = parser.parse(monthKey) ?: return monthKey
            SimpleDateFormat("MMMM yyyy", localeId).format(date)
        } catch (_: Exception) {
            monthKey
        }
    }

    fun dateKey(millis: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date(millis))
    }

    fun greetingForHour(hour: Int): String {
        return when (hour) {
            in 4..10 -> "Selamat Pagi"
            in 11..14 -> "Selamat Siang"
            in 15..17 -> "Selamat Sore"
            else -> "Selamat Malam"
        }
    }

    fun calculateAgeLabel(birthDateMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        if (birthDateMillis > nowMillis) return "Baru lahir"
        val birth = Calendar.getInstance().apply { timeInMillis = birthDateMillis }
        val now = Calendar.getInstance().apply { timeInMillis = nowMillis }
        var years = now.get(Calendar.YEAR) - birth.get(Calendar.YEAR)
        var months = now.get(Calendar.MONTH) - birth.get(Calendar.MONTH)
        var days = now.get(Calendar.DAY_OF_MONTH) - birth.get(Calendar.DAY_OF_MONTH)
        if (days < 0) {
            months -= 1
            days += 30
        }
        if (months < 0) {
            years -= 1
            months += 12
        }
        years = max(0, years)
        months = max(0, months)
        return when {
            years >= 1 && months > 0 -> "$years tahun $months bulan"
            years >= 1 -> "$years tahun"
            months >= 1 -> "$months bulan $days hari"
            else -> "$days hari"
        }
    }

    fun ageInMonths(birthDateMillis: Long, atMillis: Long = System.currentTimeMillis()): Double {
        val diff = max(0L, atMillis - birthDateMillis)
        return diff / (1000.0 * 60.0 * 60.0 * 24.0 * 30.4375)
    }

    fun sha256(input: String): String {
        if (input.isEmpty()) return ""
        val bytes = MessageDigest.getInstance("SHA-256").digest(("HomeNexusSalt::$input").toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun copyMediaToInternal(context: Context, uri: Uri): String? {
        return try {
            val dir = File(context.filesDir, "photos").apply { if (!exists()) mkdirs() }
            val dest = File(dir, "media_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            }
            dest.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    fun parseDateInput(dateString: String): Long? {
        val formats = listOf("yyyy-MM-dd", "dd/MM/yyyy", "dd-MM-yyyy")
        for (fmt in formats) {
            try {
                val sdf = SimpleDateFormat(fmt, Locale.US).apply { isLenient = false }
                val parsed = sdf.parse(dateString.trim())
                if (parsed != null) return parsed.time
            } catch (_: Exception) {
            }
        }
        return null
    }
}
