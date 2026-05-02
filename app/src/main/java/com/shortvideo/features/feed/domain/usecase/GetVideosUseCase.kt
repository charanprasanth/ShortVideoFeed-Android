package com.shortvideo.features.feed.domain.usecase

import com.shortvideo.features.feed.domain.model.Video
import com.shortvideo.features.feed.domain.repository.VideoRepository
import javax.inject.Inject

class GetVideosUseCase @Inject constructor(
    private val repository: VideoRepository
) {

    suspend operator fun invoke(totalCount: Int = 200): Result<List<Video>> = runCatching {
        val perPage = 80
        val pages = (totalCount + perPage - 1) / perPage

        val allVideos = mutableListOf<Video>()
        for (page in 1..pages) {
            val remaining = totalCount - allVideos.size
            val count = minOf(perPage, remaining)
            val result = repository.fetchVideos(page = page, perPage = count)
            result.onSuccess { allVideos.addAll(it) }
            result.onFailure {
                if (allVideos.isEmpty()) throw it
                else return@runCatching allVideos
            }
        }
        allVideos
    }
}
