package com.shortvideo.core.di

import android.content.Context
import androidx.room.Room
import com.shortvideo.core.data.local.AppDatabase
import com.shortvideo.core.data.local.LikeDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "short_video_db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideLikeDao(database: AppDatabase): LikeDao = database.likeDao()
}
