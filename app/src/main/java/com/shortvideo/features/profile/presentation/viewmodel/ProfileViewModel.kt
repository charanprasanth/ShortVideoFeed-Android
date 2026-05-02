package com.shortvideo.features.profile.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shortvideo.features.feed.domain.usecase.GetVideosUseCase
import com.shortvideo.features.profile.domain.model.UserProfile
import com.shortvideo.features.profile.presentation.state.ProfileUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getVideosUseCase: GetVideosUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val username: String = savedStateHandle.get<String>("username") ?: "@user"

    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.value = ProfileUiState.Loading

            getVideosUseCase(totalCount = 80)
                .onSuccess { videos ->
                    val profileVideos = videos.take(24)

                    val totalLikes = profileVideos.sumOf { it.likeCount }

                    _uiState.value = ProfileUiState.Success(
                        profile = UserProfile(
                            id = 1,
                            username = username.ifBlank { "@shortvideo_user" },
                            bio = "Short video creator 🎬 | Sharing moments that matter",
                            avatarUrl = "https://i.pravatar.cc/300?u=profile_user_1",
                            videoCount = profileVideos.size,
                            totalLikes = totalLikes,
                            followers = 12_400,
                            following = 342,
                            videos = profileVideos
                        )
                    )
                }
                .onFailure { error ->
                    _uiState.value = ProfileUiState.Error(
                        message = error.message ?: "Failed to load profile"
                    )
                }
        }
    }
}
