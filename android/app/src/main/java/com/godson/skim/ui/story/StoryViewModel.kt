package com.godson.skim.ui.story

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.godson.skim.AppContainer
import com.godson.skim.data.FeedRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class StoryViewModel(repo: FeedRepository, id: String) : ViewModel() {
    val state: StateFlow<StoryUiState> = repo.observeItem(id)
        .map { if (it == null) StoryUiState.NotFound else StoryUiState.Content(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StoryUiState.Loading)

    class Factory(private val container: AppContainer, private val id: String) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            StoryViewModel(FeedRepository(container.feedApi, container.database.feedItemDao()), id) as T
    }
}
