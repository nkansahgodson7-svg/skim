package com.godson.skim.ui.digest

import com.godson.skim.data.local.FeedItemEntity

/** Topics shown in the filter row. `null` topic = "All". Values match items.topic in the backend. */
val DigestTopics = listOf("models", "startups", "security", "gadgets", "dev")

sealed interface DigestUiState {
    /** null = All */
    val topic: String?

    /** Nothing cached yet and the first fetch is running: show skeleton cards. */
    data class Loading(override val topic: String?) : DigestUiState

    data class Content(
        override val topic: String?,
        val items: List<FeedItemEntity>,
        /** Pull to refresh or background refresh running over cached content: thin progress bar. */
        val isRefreshing: Boolean,
        /** Next page is loading: inline spinner at the bottom. */
        val isLoadingMore: Boolean,
        /** Last refresh failed because there is no connection: show the offline banner. */
        val isOffline: Boolean,
        /** Epoch millis of the last successful refresh, for "Showing stories from 09:12". Null if unknown. */
        val lastUpdatedMillis: Long?,
        /** No more pages: show "That's everything for today." */
        val endReached: Boolean,
        /** Ids of bookmarked items, for the filled bookmark icon. */
        val savedIds: Set<String> = emptySet(),
    ) : DigestUiState

    data class Empty(override val topic: String?) : DigestUiState

    /** Nothing to show and the fetch failed. [offline] picks "No connection" vs "server error" copy. */
    data class Error(override val topic: String?, val offline: Boolean) : DigestUiState
}
