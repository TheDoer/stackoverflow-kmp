package com.adonis.stackoverflow.presentation.common

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

fun Long.toFormattedDate(): String {
    if (this == 0L) return ""

    return try {
        val instant = Instant.fromEpochSeconds(this)
        val localDateTime = instant.toLocalDateTime(TimeZone.currentSystemDefault())

        val month = localDateTime.month.name.lowercase().replaceFirstChar { it.uppercase() }.take(3)
        val day = localDateTime.dayOfMonth
        val year = localDateTime.year
        val hour = localDateTime.hour.toString().padStart(2, '0')
        val minute = localDateTime.minute.toString().padStart(2, '0')

        "$month $day $year at $hour:$minute"
    } catch (e: Exception) {
        ""
    }
}

fun Long.toRelativeTime(): String {
    if (this == 0L) return ""

    return try {
        val instant = Instant.fromEpochSeconds(this)
        val now = Clock.System.now()
        val diff = now - instant

        val seconds = diff.inWholeSeconds
        val minutes = diff.inWholeMinutes
        val hours = diff.inWholeHours
        val days = diff.inWholeDays

        when {
            seconds < 60 -> "just now"
            minutes < 60 -> if (minutes == 1L) "1 min ago" else "$minutes mins ago"
            hours < 24 -> if (hours == 1L) "1 hour ago" else "$hours hours ago"
            days < 30 -> if (days == 1L) "yesterday" else "$days days ago"
            days < 365 -> {
                val months = days / 30
                if (months == 1L) "1 month ago" else "$months months ago"
            }
            else -> {
                val years = days / 365
                if (years == 1L) "1 year ago" else "$years years ago"
            }
        }
    } catch (e: Exception) {
        ""
    }
}
