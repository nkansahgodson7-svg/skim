package com.godson.skim.ui.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.godson.skim.AppContainer
import com.godson.skim.data.SavedRepository
import com.godson.skim.data.local.SavedItemEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface SavedUiState {
    data object Loading : SavedUiState
    data object Empty : SavedUiState
    data class Content(val items: List<SavedItemEntity>) : SavedUiState
}

internal fun savedState(items: List<SavedItemEntity>): SavedUiState =
    if (items.isEmpty()) SavedUiState.Empty else SavedUiState.Content(items)

/** Reads Room only, so Saved works offline. */
class SavedViewModel(saved: SavedRepository) : ViewModel() {
    val state: StateFlow<SavedUiState> = saved.observeAll()
        .map(::savedState)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SavedUiState.Loading)

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = SavedViewModel(container.savedRepository) as T
    }
}
