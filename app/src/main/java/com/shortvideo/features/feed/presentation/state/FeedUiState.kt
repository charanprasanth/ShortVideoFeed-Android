package com.shortvideo.features.feed.presentation.state

import com.shortvideo.features.feed.domain.model.Video

sealed class FeedUiState {
    object Loading : FeedUiState()
    data class Success(
        val videos: List<Video>,
        val currentIndex: Int = 0,
        val isLoadingMore: Boolean = false
    ) : FeedUiState()
    data class Error(val message: String) : FeedUiState()
}
