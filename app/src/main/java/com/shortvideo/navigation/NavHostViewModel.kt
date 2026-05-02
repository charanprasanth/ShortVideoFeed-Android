package com.shortvideo.navigation

import androidx.lifecycle.ViewModel
import com.shortvideo.core.utils.VideoPlayerManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class NavHostViewModel @Inject constructor(
    val playerManager: VideoPlayerManager
) : ViewModel() {

    override fun onCleared() {
        super.onCleared()
        playerManager.releaseAll()
    }
}
