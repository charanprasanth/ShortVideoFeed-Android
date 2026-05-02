package com.shortvideo.features.feed.domain.model

data class Video(
    val id: Long,
    val videoUrl: String,
    val thumbnailUrl: String,
    val duration: Int,
    val width: Int,
    val height: Int,
    val creator: Creator,
    val likeCount: Int,
    val isLiked: Boolean = false
)

data class Creator(
    val id: Long,
    val username: String,
    val profileUrl: String
)
