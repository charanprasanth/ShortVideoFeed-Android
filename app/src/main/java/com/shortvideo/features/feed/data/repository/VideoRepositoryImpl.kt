package com.shortvideo.features.feed.data.repository

import com.shortvideo.core.data.local.LikeDao
import com.shortvideo.core.data.local.LikeEntity
import com.shortvideo.core.network.PexelsApiService
import com.shortvideo.features.feed.data.remote.dto.toDomain
import com.shortvideo.features.feed.domain.model.Video
import com.shortvideo.features.feed.domain.repository.VideoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class VideoRepositoryImpl @Inject constructor(
    private val apiService: PexelsApiService,
    private val likeDao: LikeDao,
) : VideoRepository {

    override suspend fun fetchVideos(page: Int, perPage: Int): Result<List<Video>> = runCatching {
        val response = apiService.searchVideos(
            query = "people",
            perPage = perPage,
            page = page
        )
        response.videos
            .filter { it.videoFiles.isNotEmpty() }
            .map { dto ->
                val domainVideo = dto.toDomain()
                val likeEntity = likeDao.getLikeForVideo(domainVideo.id)
                domainVideo.copy(
                    isLiked = likeEntity?.isLiked ?: false,
                    likeCount = likeEntity?.likeCount ?: domainVideo.likeCount
                )
            }
    }

    override fun observeLikeState(videoId: Long): Flow<Pair<Boolean, Int>> {
        return likeDao.observeAllLikes().map { likes ->
            val entity = likes.find { it.videoId == videoId }
            Pair(entity?.isLiked ?: false, entity?.likeCount ?: 0)
        }
    }

    override suspend fun toggleLike(videoId: Long, currentLikeCount: Int): Result<Pair<Boolean, Int>> =
        runCatching {
            val existing = likeDao.getLikeForVideo(videoId)
            val isCurrentlyLiked = existing?.isLiked ?: false
            val newIsLiked = !isCurrentlyLiked
            val newCount = if (newIsLiked) currentLikeCount + 1 else maxOf(0, currentLikeCount - 1)

            likeDao.upsertLike(
                LikeEntity(
                    videoId = videoId,
                    isLiked = newIsLiked,
                    likeCount = newCount
                )
            )
            Pair(newIsLiked, newCount)
        }

    override fun observeTotalLikes(): Flow<Int> = likeDao.observeTotalLikedCount()
}
