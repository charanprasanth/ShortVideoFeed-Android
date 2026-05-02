package com.shortvideo.features.feed.domain.repository

import com.shortvideo.features.feed.domain.model.Video
import kotlinx.coroutines.flow.Flow

interface VideoRepository {
    suspend fun fetchVideos(page: Int, perPage: Int): Result<List<Video>>
    fun observeLikeState(videoId: Long): Flow<Pair<Boolean, Int>>
    suspend fun toggleLike(videoId: Long, currentLikeCount: Int): Result<Pair<Boolean, Int>>
    fun observeTotalLikes(): Flow<Int>
}
