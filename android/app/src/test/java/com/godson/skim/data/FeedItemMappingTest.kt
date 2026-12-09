package com.godson.skim.data

import com.godson.skim.data.local.toEntity
import com.godson.skim.data.remote.FeedItemDto
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FeedItemMappingTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun parsesFeedRowAndTurnsEmptyImageAndSummaryIntoNull() {
        val row = """
            {"id":"a","kind":"article","url":"https://x.test/a","title":"T","image_url":"",
             "published_at":"2026-12-07T10:00:00+00:00","source_name":"S","summary":"","extra":1}
        """
        val e = json.decodeFromString<FeedItemDto>(row).toEntity()
        assertNull(e.imageUrl)
        assertNull(e.summary)
        assertEquals(1796637600000L, e.publishedAt)
    }
}
