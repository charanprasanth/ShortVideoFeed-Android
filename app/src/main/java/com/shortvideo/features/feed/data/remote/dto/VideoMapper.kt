package com.shortvideo.features.feed.data.remote.dto

import com.shortvideo.features.feed.domain.model.Creator
import com.shortvideo.features.feed.domain.model.Video

fun PexelsVideoDto.toDomain(): Video {
    val videoUrl = videoFiles
        .filter { it.fileType == "video/mp4" }
        .sortedByDescending { qualityRank(it.quality) }
        .firstOrNull()?.link
        ?: videoFiles.firstOrNull()?.link
        ?: ""

    return Video(
        id = id,
        videoUrl = videoUrl,
        thumbnailUrl = image,
        duration = duration,
        width = width,
        height = height,
        creator = Creator(
            id = user.id,
            username = "@${user.name.replace(" ", "_").lowercase()}",
            profileUrl = user.url
        ),
        likeCount = ((id % 9_000) + 100).toInt()
    )
}

private fun qualityRank(quality: String?): Int = when (quality?.lowercase()) {
    "hd" -> 3
    "sd" -> 2
    "hls" -> 1
    else -> 0
}