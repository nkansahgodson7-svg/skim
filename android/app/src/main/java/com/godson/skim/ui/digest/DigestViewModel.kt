package com.godson.skim.ui.digest

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.godson.skim.AppContainer
import com.godson.skim.data.FeedRepository
import com.godson.skim.data.FetchResult
import com.godson.skim.data.SavedRepository
import com.godson.skim.data.local.FeedItemEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal data class FetchState(
    /** False until the first fetch for the current topic has finished, so an empty cache reads as Loading. */
    val attempted: Boolean = false,
    val refreshing: Boolean = false,
    val loadingMore: Boolean = false,
    val failure: FetchResult? = null,
    val lastUpdatedMillis: Long? = null,
    val endReached: Boolean = false,
)

internal fun digestState(
    topic: String?,
    items: List<FeedItemEntity>,
    f: FetchState,
    savedIds: Set<String> = emptySet(),
): DigestUiState = when {
    items.isNotEmpty() -> DigestUiState.Content(
        topic = topic,
        items = items,
        isRefreshing = f.refreshing,
        isLoadingMore = f.loadingMore,
        isOffline = f.failure == FetchResult.Offline,
        lastUpdatedMillis = f.lastUpdatedMillis,
        endReached = f.endReached,
        savedIds = savedIds,
    )
    f.refreshing || !f.attempted -> DigestUiState.Loading(topic)
    f.failure != null -> DigestUiState.Error(topic, offline = f.failure == FetchResult.Offline)
    else -> DigestUiState.Empty(topic)
}

@OptIn(ExperimentalCoroutinesApi::class)
class DigestViewModel(private val repo: FeedRepository, private val saved: SavedRepository) : ViewModel() {
    private val topic = MutableStateFlow<String?>(null)
    private val fetch = MutableStateFlow(FetchState(refreshing = true))
    private var job: Job? = null

    val state: StateFlow<DigestUiState> = topic
        .flatMapLatest { t ->
            combine(repo.observeFeed(t), fetch, saved.observeIds()) { items, f, ids -> digestState(t, items, f, ids) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DigestUiState.Loading(null))

    init {
        refresh()
    }

    fun selectTopic(newTopic: String?) {
        if (newTopic == topic.value) return
        job?.cancel()
        fetch.value = FetchState(refreshing = true, lastUpdatedMillis = fetch.value.lastUpdatedMillis)
        topic.value = newTopic
        launchRefresh()
    }

    fun refresh() {
        job?.cancel()
        fetch.value = fetch.value.copy(refreshing = true, loadingMore = false)
        launchRefresh()
    }

    fun retry() = refresh()

    fun toggleSaved(item: FeedItemEntity) {
        viewModelScope.launch { saved.toggle(item) }
    }

    fun loadMore() {
        val f = fetch.value
        if (f.refreshing || f.loadingMore || f.endReached) return
        val t = topic.value
        fetch.value = f.copy(loadingMore = true)
        job = viewModelScope.launch {
            val r = repo.loadMore(t)
            // A failed page keeps the list; offline state is only set by refresh.
            fetch.value = fetch.value.copy(
                loadingMore = false,
                endReached = (r as? FetchResult.Success)?.endReached ?: fetch.value.endReached,
            )
        }
    }

    private fun launchRefresh() {
        val t = topic.value
        job = viewModelScope.launch {
            val r = repo.refresh(t)
            fetch.value = fetch.value.copy(
                attempted = true,
                refreshing = false,
                failure = r.takeIf { it !is FetchResult.Success },
                lastUpdatedMillis = if (r is FetchResult.Success) System.currentTimeMillis() else fetch.value.lastUpdatedMillis,
                endReached = (r as? FetchResult.Success)?.endReached ?: false,
            )
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            DigestViewModel(
                FeedRepository(container.feedApi, container.database.feedItemDao()),
                container.savedRepository,
            ) as T
    }
}
