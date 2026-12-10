package com.godson.skim.ui.story

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.godson.skim.AppContainer
import com.godson.skim.data.FeedRepository
import com.godson.skim.data.SavedRepository
import com.godson.skim.data.local.FeedItemEntity
import com.godson.skim.data.local.SavedItemEntity
import com.godson.skim.data.local.toFeedItem
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Prefers the fresh feed row; falls back to the saved copy once a refresh has dropped it from the feed. */
internal fun storyState(feed: FeedItemEntity?, saved: SavedItemEntity?): StoryUiState {
    val item = feed ?: saved?.toFeedItem() ?: return StoryUiState.NotFound
    return StoryUiState.Content(item, isSaved = saved != null)
}

class StoryViewModel(repo: FeedRepository, private val saved: SavedRepository, id: String) : ViewModel() {
    val state: StateFlow<StoryUiState> = combine(repo.observeItem(id), saved.observeItem(id), ::storyState)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StoryUiState.Loading)

    fun toggleSaved(item: FeedItemEntity) {
        viewModelScope.launch { saved.toggle(item) }
    }

    class Factory(private val container: AppContainer, private val id: String) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = StoryViewModel(
            FeedRepository(container.feedApi, container.database.feedItemDao()),
            container.savedRepository,
            id,
        ) as T
    }
}
