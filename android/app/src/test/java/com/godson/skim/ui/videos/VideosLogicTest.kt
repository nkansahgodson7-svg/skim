package com.godson.skim.ui.videos

import com.godson.skim.data.FetchResult
import com.godson.skim.data.local.FeedItemEntity
import com.godson.skim.ui.digest.DigestUiState
import com.godson.skim.ui.digest.FetchState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VideosLogicTest {
    @Test
    fun parsesYouTubeIds() {
        val id = "dQw4w9WgXcQ"
        assertEquals(id, youTubeId("https://www.youtube.com/watch?v=$id"))
        assertEquals(id, youTubeId("https://m.youtube.com/watch?feature=share&v=$id&t=42s"))
        assertEquals(id, youTubeId("https://youtube.com/shorts/$id?si=abc"))
        assertEquals(id, youTubeId("https://youtu.be/$id?si=abc"))
        assertEquals(id, youTubeId("https://www.youtube.com/embed/$id"))
    }

    @Test
    fun rejectsNonVideoUrls() {
        assertNull(youTubeId("https://www.youtube.com/watch?v=short"))
        assertNull(youTubeId("https://www.youtube.com/@channel"))
        assertNull(youTubeId("https://example.com/watch?v=dQw4w9WgXcQ"))
        assertNull(youTubeId("https://notyoutube.com/shorts/dQw4w9WgXcQ"))
        assertNull(youTubeId("not a url"))
        assertNull(youTubeId(""))
    }

    @Test
    fun stateMapping() {
        val none = emptyList<FeedItemEntity>()
        val video = FeedItemEntity("v", "video", "u", "t", null, null, 0, null, null, "s", null)
        assertTrue(videosState(none, FetchState(), emptySet()) is DigestUiState.Loading)
        assertTrue(videosState(none, FetchState(attempted = true), emptySet()) is DigestUiState.Empty)
        assertEquals(
            DigestUiState.Error(null, offline = true),
            videosState(none, FetchState(attempted = true, failure = FetchResult.Offline), emptySet()),
        )
        val content = videosState(listOf(video), FetchState(attempted = true, failure = FetchResult.Offline), setOf("v"))
        assertTrue(content is DigestUiState.Content && content.isOffline && "v" in content.savedIds)
    }
}
