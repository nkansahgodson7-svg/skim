package com.godson.skim.ui.components

fun relativeTime(publishedAtMillis: Long, nowMillis: Long): String {
    val minutes = (nowMillis - publishedAtMillis) / 60_000
    return when {
        minutes < 1 -> "just now"
        minutes < 60 -> "${minutes}m ago"
        minutes < 24 * 60 -> "${minutes / 60}h ago"
        else -> "${minutes / (24 * 60)}d ago"
    }
}
