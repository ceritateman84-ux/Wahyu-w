package com.example.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateUtils {
    private val indonesianLocale = Locale.forLanguageTag("id-ID")

    fun nowTimestamp(): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm", indonesianLocale).format(Date())

    fun formatFileTimestamp(): String =
        SimpleDateFormat("yyyyMMdd_HHmm", indonesianLocale).format(Date())

    fun formatDateDisplay(millis: Long): String =
        SimpleDateFormat("EEEE, d MMMM yyyy", indonesianLocale).format(Date(millis))

    fun formatDateDisplayUtc(millis: Long): String =
        SimpleDateFormat("EEEE, d MMMM yyyy", indonesianLocale).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date(millis))

    fun formatDateIso(millis: Long): String =
        SimpleDateFormat("yyyy-MM-dd", indonesianLocale).format(Date(millis))

    fun formatTimeDisplay(hour: Int, minute: Int): String =
        String.format(indonesianLocale, "%02d:%02d", hour, minute)
}
