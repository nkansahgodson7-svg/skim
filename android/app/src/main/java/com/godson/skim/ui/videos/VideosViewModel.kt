package com.godson.skim.ui.videos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.godson.skim.AppContainer
import com.godson.skim.data.FeedRepository
import com.godson.skim.data.FetchResult
import com.godson.skim.data.SavedRepository
import com.godson.skim.data.local.FeedItemEntity
import com.godson.skim.ui.digest.DigestUiState
import com.godson.skim.ui.digest.FetchState
import com.godson.skim.ui.digest.digestState
import java.net.URI
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Videos has no topic filter, so it shares the Digest state shape with topic = null. */
internal fun videosState(items: List<FeedItemEntity>, f: FetchState, savedIds: Set<String>): DigestUiState =
    digestState(null, items, f, savedIds)

private val videoIdPattern = Regex("[A-Za-z0-9_-]{11}")
private val pathIdPattern = Regex("^/(?:shorts|embed|live)/([^/]+)")

/** The 11-character video id from a youtube.com (watch, shorts, embed, live) or youtu.be url; null if none. */
internal fun youTubeId(url: String): String? {
    val uri = runCatching { URI(url.trim()) }.getOrNull() ?: return null
    val host = uri.host?.lowercase() ?: return null
    val path = uri.rawPath.orEmpty()
    val candidate = when {
        host == "youtu.be" -> path.removePrefix("/").substringBefore('/')
        host != "youtube.com" && !host.endsWith(".youtube.com") -> null
        path == "/watch" -> uri.rawQuery?.split('&')?.firstOrNull { it.startsWith("v=") }?.removePrefix("v=")
        else -> pathIdPattern.find(path)?.groupValues?.get(1)
    }
    return candidate?.takeIf { videoIdPattern.matches(it) }
}

class VideosViewModel(private val repo: FeedRepository, private val saved: SavedRepository) : ViewModel() {
    private val fetch = MutableStateFlow(FetchState(refreshing = true))
    private var job: Job? = null

    val state: StateFlow<DigestUiState> =
        combine(repo.observeFeed(null), fetch, saved.observeIds(), ::videosState)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DigestUiState.Loading(null))

    init {
        refresh()
    }

    fun refresh() {
        job?.cancel()
        fetch.value = fetch.value.copy(refreshing = true, loadingMore = false)
        job = viewModelScope.launch {
            val r = repo.refresh(null)
            fetch.value = fetch.value.copy(
                attempted = true,
                refreshing = false,
                failure = r.takeIf { it !is FetchResult.Success },
                lastUpdatedMillis = if (r is FetchResult.Success) System.currentTimeMillis() else fetch.value.lastUpdatedMillis,
                endReached = (r as? FetchResult.Success)?.endReached ?: false,
            )
        }
    }

    fun loadMore() {
        val f = fetch.value
        if (f.refreshing || f.loadingMore || f.endReached) return
        fetch.value = f.copy(loadingMore = true)
        job = viewModelScope.launch {
            val r = repo.loadMore(null)
            fetch.value = fetch.value.copy(
                loadingMore = false,
                endReached = (r as? FetchResult.Success)?.endReached ?: fetch.value.endReached,
            )
        }
    }

    fun toggleSaved(item: FeedItemEntity) {
        viewModelScope.launch { saved.toggle(item) }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            VideosViewModel(
                FeedRepository(container.feedApi, container.database.feedItemDao(), kind = "video"),
                container.savedRepository,
            ) as T
    }
}
