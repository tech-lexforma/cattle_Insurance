package com.example.cattleinsurance.utils

import android.os.Build
import androidx.annotation.RequiresApi
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateTimeUtils {
    private const val DISPLAY_PATTERN = "dd/MM/yy, hh:mm a 'IST'"

    fun formatToIst(isoTimestamp: String?): String {
        if (isoTimestamp.isNullOrBlank()) return "-"
        val trimmed = isoTimestamp.trim()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return formatWithJavaTime(trimmed)
        }

        return formatWithSimpleDateFormat(trimmed)
    }

    /** Use this for timestamps created on-device so local and server values render identically. */
    fun formatDateTimeIst(date: Date = Date()): String {
        return SimpleDateFormat(DISPLAY_PATTERN, Locale.ENGLISH).apply {
            timeZone = TimeZone.getTimeZone("Asia/Kolkata")
        }.format(date)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun formatWithJavaTime(trimmed: String): String {
        val istZone = ZoneId.of("Asia/Kolkata")
        val displayFormatter = DateTimeFormatter.ofPattern(DISPLAY_PATTERN, Locale.ENGLISH)
        return try {
            val offsetDateTime = OffsetDateTime.parse(trimmed)
            offsetDateTime.atZoneSameInstant(istZone).format(displayFormatter)
        } catch (_: Exception) {
            try {
                val instant = Instant.parse(trimmed)
                instant.atZone(istZone).format(displayFormatter)
            } catch (_: Exception) {
                formatWithSimpleDateFormat(trimmed)
            }
        }
    }

    private fun formatWithSimpleDateFormat(trimmed: String): String {
        val inputFormats = arrayOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSSSSXXX",
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd"
        )

        for (formatPattern in inputFormats) {
            try {
                val sdfInput = SimpleDateFormat(formatPattern, Locale.ENGLISH)
                sdfInput.timeZone = TimeZone.getTimeZone("UTC")
                val date: Date? = sdfInput.parse(trimmed)
                if (date != null) {
                    val sdfOutput = SimpleDateFormat(DISPLAY_PATTERN, Locale.ENGLISH)
                    sdfOutput.timeZone = TimeZone.getTimeZone("Asia/Kolkata")
                    return sdfOutput.format(date)
                }
            } catch (_: Exception) {
                // Try next format
            }
        }

        return trimmed
    }
}
