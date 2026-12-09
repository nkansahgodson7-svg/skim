package com.godson.skim.ui.story

import com.godson.skim.data.local.FeedItemEntity

sealed interface StoryUiState {
    data object Loading : StoryUiState
    data class Content(val item: FeedItemEntity) : StoryUiState
    /** The id is not in the Room cache. */
    data object NotFound : StoryUiState
}
