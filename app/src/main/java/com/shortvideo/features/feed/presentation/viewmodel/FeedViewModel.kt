package com.shortvideo.features.feed.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shortvideo.features.feed.domain.model.Creator
import com.shortvideo.features.feed.domain.model.Video
import com.shortvideo.features.feed.domain.usecase.GetVideosUseCase
import com.shortvideo.features.feed.domain.usecase.ToggleLikeUseCase
import com.shortvideo.features.feed.presentation.state.FeedUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FeedViewModel @Inject constructor(
    private val getVideosUseCase: GetVideosUseCase,
    private val toggleLikeUseCase: ToggleLikeUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _uiState = MutableStateFlow<FeedUiState>(FeedUiState.Loading)
    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()

    private val _currentIndex = MutableStateFlow(0)
    val currentIndex: StateFlow<Int> = _currentIndex.asStateFlow()

    init {
        val preselectedId  = savedStateHandle.get<Long>("preselectedVideoId")
        val preselectedUrl = savedStateHandle.get<String>("preselectedVideoUrl")
        val preselectedUsername = savedStateHandle.get<String>("preselectedVideoUsername") ?: ""
        val preselectedThumbnail = savedStateHandle.get<String>("preselectedVideoThumbnail") ?: ""
        val preselectedDuration = savedStateHandle.get<Int>("preselectedVideoDuration") ?: 0
        val preselectedCreatorId = savedStateHandle.get<Long>("preselectedCreatorId") ?: 0L

        if (preselectedId != null && preselectedUrl != null) {
            val seedVideo = Video(
                id            = preselectedId,
                videoUrl      = preselectedUrl,
                thumbnailUrl  = preselectedThumbnail,
                duration      = preselectedDuration,
                width         = 1080,
                height        = 1920,
                creator       = Creator(
                    id         = preselectedCreatorId,
                    username   = preselectedUsername,
                    profileUrl = ""
                ),
                likeCount     = ((preselectedId % 9_000) + 100).toInt(),
                isLiked       = false
            )
            _uiState.value = FeedUiState.Success(videos = listOf(seedVideo))

            viewModelScope.launch {
                getVideosUseCase(totalCount = 200)
                    .onSuccess { fetched ->
                        val deduped = listOf(seedVideo) + fetched.filter { it.id != preselectedId }
                        _uiState.value = FeedUiState.Success(videos = deduped)
                    }
            }
        } else {
            loadVideos()
        }
    }

    fun loadVideos() {
        viewModelScope.launch {
            _uiState.value = FeedUiState.Loading
            getVideosUseCase(totalCount = 200)
                .onSuccess { videos ->
                    _uiState.value = FeedUiState.Success(videos = videos)
                }
                .onFailure { error ->
                    _uiState.value = FeedUiState.Error(
                        message = error.message ?: "Failed to load videos"
                    )
                }
        }
    }

    fun onVideoVisible(index: Int) {
        _currentIndex.value = index
        _uiState.update { state ->
            if (state is FeedUiState.Success) state.copy(currentIndex = index) else state
        }
    }

    fun toggleLike(videoId: Long) {
        val currentState = _uiState.value as? FeedUiState.Success ?: return
        val video = currentState.videos.find { it.id == videoId } ?: return

        _uiState.update { state ->
            if (state is FeedUiState.Success) {
                state.copy(
                    videos = state.videos.map { v ->
                        if (v.id == videoId) {
                            val newLiked = !v.isLiked
                            v.copy(
                                isLiked   = newLiked,
                                likeCount = if (newLiked) v.likeCount + 1 else maxOf(0, v.likeCount - 1)
                            )
                        } else v
                    }
                )
            } else state
        }

        viewModelScope.launch {
            toggleLikeUseCase(videoId, video.likeCount)
                .onFailure {
                    _uiState.update { state ->
                        if (state is FeedUiState.Success) {
                            state.copy(videos = state.videos.map { v -> if (v.id == videoId) video else v })
                        } else state
                    }
                }
        }
    }
}