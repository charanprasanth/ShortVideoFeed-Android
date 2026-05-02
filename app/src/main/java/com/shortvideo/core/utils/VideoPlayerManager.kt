package com.shortvideo.core.utils

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VideoPlayerManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val maxPoolSize = 5
    private val playerPool = ArrayDeque<ExoPlayer>()
    private val activePlayerMap = LinkedHashMap<Long, ExoPlayer>()

    @Volatile private var currentVisibleVideoId: Long = -1L

    init {
        repeat(maxPoolSize) { playerPool.add(createPlayer()) }
    }

    @OptIn(UnstableApi::class)
    private fun createPlayer(): ExoPlayer {
        return ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(context))
            .build()
            .apply {
                repeatMode = Player.REPEAT_MODE_ONE
                volume = 1f
            }
    }

    fun setCurrentVisible(videoId: Long) {
        currentVisibleVideoId = videoId
    }

    fun getPlayerForVideo(videoId: Long, videoUrl: String): ExoPlayer {
        activePlayerMap[videoId]?.let { return it }

        val player = if (playerPool.isNotEmpty()) {
            playerPool.removeFirst()
        } else {
            val evictEntry = activePlayerMap.entries.firstOrNull { it.key != currentVisibleVideoId }
            if (evictEntry != null) {
                val evictedPlayer = evictEntry.value
                evictedPlayer.pause()
                evictedPlayer.clearMediaItems()
                activePlayerMap.remove(evictEntry.key)
                evictedPlayer
            } else {
                createPlayer()
            }
        }

        player.setMediaItem(MediaItem.fromUri(videoUrl))
        player.prepare()
        activePlayerMap[videoId] = player
        return player
    }

    fun releasePlayerForVideo(videoId: Long) {
        val player = activePlayerMap.remove(videoId) ?: return
        player.pause()
        player.clearMediaItems()
        if (playerPool.size < maxPoolSize) {
            playerPool.addLast(player)
        } else {
            player.release()
        }
    }

    fun pauseAll() {
        activePlayerMap.values.forEach { it.pause() }
    }

    fun releaseAll() {
        activePlayerMap.values.forEach { it.release() }
        activePlayerMap.clear()
        playerPool.forEach { it.release() }
        playerPool.clear()
    }
}