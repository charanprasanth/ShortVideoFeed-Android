package com.shortvideo.core.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "likes")
data class LikeEntity(
    @PrimaryKey val videoId: Long,
    val isLiked: Boolean,
    val likeCount: Int,
    val likedAt: Long = System.currentTimeMillis()
)
