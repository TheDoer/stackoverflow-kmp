package com.adonis.stackoverflow.presentation.common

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
        val year = localDateTime.year.toString().takeLast(2)
        
        "$month $day '$year"
    } catch (e: Exception) {
        ""
    }
}
