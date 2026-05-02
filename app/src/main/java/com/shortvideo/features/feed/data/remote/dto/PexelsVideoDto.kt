package com.shortvideo.features.feed.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PexelsVideoResponse(
    val page: Int,
    @SerialName("per_page") val perPage: Int,
    @SerialName("total_results") val totalResults: Int,
    val videos: List<PexelsVideoDto>,
    @SerialName("next_page") val nextPage: String? = null,
    @SerialName("prev_page") val prevPage: String? = null,
    val url: String? = null
)

@Serializable
data class PexelsVideoDto(
    val id: Long,
    val width: Int,
    val height: Int,
    val url: String,
    val image: String,
    val duration: Int,
    val user: PexelsUserDto,
    @SerialName("video_files") val videoFiles: List<PexelsVideoFileDto>,
    @SerialName("video_pictures") val videoPictures: List<PexelsVideoPictureDto>
)

@Serializable
data class PexelsUserDto(
    val id: Long,
    val name: String,
    val url: String
)

@Serializable
data class PexelsVideoFileDto(
    val id: Int,
    val quality: String?,
    @SerialName("file_type") val fileType: String?,
    val width: Int? = null,
    val height: Int? = null,
    @SerialName("fps") val fps: Double? = null,
    val link: String
)

@Serializable
data class PexelsVideoPictureDto(
    val id: Long,
    val picture: String,
    val nr: Int
)
