package com.example.trackme.presentation.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatDistance(meters: Double): String =
    if (meters < 1000) "%.0f m".format(meters)
    else "%.2f km".format(meters / 1000)

fun formatDuration(millis: Long): String {
    val totalSeconds = millis / 1000
    val h = totalSeconds / 3600
    val m = (totalSeconds % 3600) / 60
    val s = totalSeconds % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
}

fun formatSpeed(kmh: Double): String = "%.1f km/s".format(kmh)

fun formatDate(millis: Long): String =
    SimpleDateFormat("d MMMM yyyy, HH:mm", Locale.forLanguageTag("az"))
        .format(Date(millis))