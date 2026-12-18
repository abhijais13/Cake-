package com.example.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

object FormatUtils {
    private val inrLocale = Locale("en", "IN")
    private val isoDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val prettyDateFormat = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
    private val timestampFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)

    fun todayIso(): String = isoDateFormat.format(Date())

    fun tomorrowIso(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, 1)
        return isoDateFormat.format(cal.time)
    }

    fun nowIsoTimestamp(): String = timestampFormat.format(Date())

    fun formatDisplayDate(isoDate: String): String {
        if (isoDate.isBlank()) return "—"
        return try {
            val parsed = isoDateFormat.parse(isoDate)
            if (parsed != null) prettyDateFormat.format(parsed) else isoDate
        } catch (_: Exception) {
            isoDate
        }
    }

    fun formatRupees(amount: Double): String {
        val formatter = NumberFormat.getNumberInstance(inrLocale)
        return if (amount % 1.0 == 0.0) {
            formatter.maximumFractionDigits = 0
            "₹${formatter.format(amount.roundToInt())}"
        } else {
            formatter.minimumFractionDigits = 2
            formatter.maximumFractionDigits = 2
            "₹${formatter.format(amount)}"
        }
    }
}
