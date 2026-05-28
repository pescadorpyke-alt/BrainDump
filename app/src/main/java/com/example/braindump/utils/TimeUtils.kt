package com.example.braindump.utils

import java.util.concurrent.TimeUnit

fun formatRelativeTime(createdAt: Long): String {
    val diff = System.currentTimeMillis() - createdAt
    val minutes = TimeUnit.MILLISECONDS.toMinutes(diff)
    val hours = TimeUnit.MILLISECONDS.toHours(diff)
    val days = TimeUnit.MILLISECONDS.toDays(diff)
    return when {
        minutes < 1   -> "agora"
        minutes < 60  -> "${minutes}m atrás"
        hours < 24    -> "${hours}h atrás"
        days == 1L    -> "ontem"
        else          -> "${days}d atrás"
    }
}

fun formatDuration(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}
