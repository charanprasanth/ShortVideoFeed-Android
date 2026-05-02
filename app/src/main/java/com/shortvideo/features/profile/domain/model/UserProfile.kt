package com.shortvideo.features.profile.domain.model

import com.shortvideo.features.feed.domain.model.Video

data class UserProfile(
    val id: Int,
    val username: String,
    val bio: String,
    val avatarUrl: String,
    val videoCount: Int,
    val totalLikes: Int,
    val followers: Int,
    val following: Int,
    val videos: List<Video>
)
