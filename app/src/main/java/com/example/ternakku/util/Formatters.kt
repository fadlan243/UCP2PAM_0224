package com.example.ternakku.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object Formatters {
    private val localeId: Locale = Locale.forLanguageTag("id-ID")
    private val utc: TimeZone = TimeZone.getTimeZone("UTC")

    fun rupiah(value: Int): String {
        val f = NumberFormat.getCurrencyInstance(localeId)
        f.maximumFractionDigits = 0
        return f.format(value)
    }

    private fun apiFormat() = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = utc }

    // "2024-05-01" -> "01 Mei 2024"
    fun tanggalIndo(raw: String?): String {
        if (raw.isNullOrBlank()) return "-"
        return try {
            val date = apiFormat().parse(raw.take(10)) ?: return raw
            SimpleDateFormat("dd MMMM yyyy", localeId).apply { timeZone = utc }.format(date)
        } catch (_: Exception) {
            raw
        }
    }

    fun millisToApiDate(utcMillis: Long): String = apiFormat().format(Date(utcMillis))

    fun apiDateToMillis(value: String): Long? = try {
        apiFormat().parse(value)?.time
    } catch (_: Exception) {
        null
    }
}