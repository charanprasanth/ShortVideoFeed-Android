package com.shortvideo.features.profile.presentation.state

import com.shortvideo.features.profile.domain.model.UserProfile

sealed class ProfileUiState {
    object Loading : ProfileUiState()
    data class Success(val profile: UserProfile) : ProfileUiState()
    data class Error(val message: String) : ProfileUiState()
}
