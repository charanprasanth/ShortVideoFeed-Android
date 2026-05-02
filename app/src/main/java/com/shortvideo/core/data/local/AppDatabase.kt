package com.shortvideo.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [LikeEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun likeDao(): LikeDao
}
