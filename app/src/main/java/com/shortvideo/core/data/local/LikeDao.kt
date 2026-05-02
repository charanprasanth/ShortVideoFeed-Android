package com.shortvideo.core.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LikeDao {

    @Query("SELECT * FROM likes WHERE videoId = :videoId LIMIT 1")
    suspend fun getLikeForVideo(videoId: Long): LikeEntity?

    @Query("SELECT * FROM likes")
    fun observeAllLikes(): Flow<List<LikeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLike(like: LikeEntity)

    @Query("SELECT COUNT(*) FROM likes WHERE isLiked = 1")
    fun observeTotalLikedCount(): Flow<Int>
}
