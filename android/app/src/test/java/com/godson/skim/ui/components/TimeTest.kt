package com.godson.skim.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class TimeTest {
    private val now = 1_000_000_000_000L
    private val minute = 60_000L

    @Test
    fun formatsEachRange() {
        assertEquals("just now", relativeTime(now - 30_000, now))
        assertEquals("just now", relativeTime(now + minute, now))
        assertEquals("5m ago", relativeTime(now - 5 * minute, now))
        assertEquals("2h ago", relativeTime(now - 125 * minute, now))
        assertEquals("3d ago", relativeTime(now - 3 * 24 * 60 * minute, now))
    }
}
