package com.shortvideo.features.feed.domain.usecase

import com.shortvideo.features.feed.domain.repository.VideoRepository
import javax.inject.Inject

class ToggleLikeUseCase @Inject constructor(
    private val repository: VideoRepository
) {
    suspend operator fun invoke(videoId: Long, currentLikeCount: Int): Result<Pair<Boolean, Int>> {
        return repository.toggleLike(videoId, currentLikeCount)
    }
}
