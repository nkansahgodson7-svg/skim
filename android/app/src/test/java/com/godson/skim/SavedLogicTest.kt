package com.godson.skim

import com.godson.skim.data.SavedRepository
import com.godson.skim.data.local.FeedItemEntity
import com.godson.skim.data.local.SavedItemDao
import com.godson.skim.data.local.SavedItemEntity
import com.godson.skim.data.local.toSaved
import com.godson.skim.ui.digest.FetchState
import com.godson.skim.ui.saved.SavedUiState
import com.godson.skim.ui.saved.savedState
import com.godson.skim.ui.digest.DigestUiState
import com.godson.skim.ui.digest.digestState
import com.godson.skim.ui.story.StoryUiState
import com.godson.skim.ui.story.storyState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SavedLogicTest {
    private val item = FeedItemEntity("a", "article", "u", "t", "img", null, 7, "dev", 3, "s", "sum")

    private class FakeSavedDao : SavedItemDao {
        val rows = mutableMapOf<String, SavedItemEntity>()
        override fun observeAll(): Flow<List<SavedItemEntity>> = emptyFlow()
        override fun observeIds(): Flow<List<String>> = emptyFlow()
        override fun observeById(id: String): Flow<SavedItemEntity?> = emptyFlow()
        override suspend fun exists(id: String) = id in rows
        override suspend fun insert(item: SavedItemEntity) { rows[item.id] = item }
        override suspend fun delete(id: String) { rows.remove(id) }
    }

    @Test
    fun toggleSavesFullCopyThenRemoves() = runBlocking {
        val dao = FakeSavedDao()
        val repo = SavedRepository(dao)
        repo.toggle(item, now = 99)
        assertEquals(item.toSaved(99), dao.rows["a"])
        repo.toggle(item, now = 100)
        assertTrue(dao.rows.isEmpty())
    }

    @Test
    fun storyFallsBackToSavedCopy() {
        val saved = item.toSaved(1)
        assertEquals(StoryUiState.NotFound, storyState(null, null))
        assertEquals(StoryUiState.Content(item, isSaved = false), storyState(item, null))
        assertEquals(StoryUiState.Content(item, isSaved = true), storyState(item, saved))
        // Only importance is lost in the copy; it is not shown on the story screen.
        assertEquals(StoryUiState.Content(item.copy(importance = null), isSaved = true), storyState(null, saved))
    }

    @Test
    fun digestCarriesSavedIds() {
        val s = digestState(null, listOf(item), FetchState(attempted = true), setOf("a"))
        assertEquals(setOf("a"), (s as DigestUiState.Content).savedIds)
    }

    @Test
    fun savedStateIsEmptyWithNoItems() {
        assertEquals(SavedUiState.Empty, savedState(emptyList()))
    }

    @Test
    fun savedStateKeepsItemOrder() {
        val items = listOf(item.toSaved(2), item.copy(id = "b", kind = "video").toSaved(1))
        assertEquals(SavedUiState.Content(items), savedState(items))
    }
}
