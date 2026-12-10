package com.godson.skim.ui.story

import com.godson.skim.data.local.FeedItemEntity

sealed interface StoryUiState {
    data object Loading : StoryUiState
    data class Content(val item: FeedItemEntity, val isSaved: Boolean) : StoryUiState
    /** The id is neither in the feed cache nor saved. */
    data object NotFound : StoryUiState
}
