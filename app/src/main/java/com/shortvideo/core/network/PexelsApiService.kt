package com.shortvideo.core.network

import com.shortvideo.features.feed.data.remote.dto.PexelsVideoResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface PexelsApiService {

    @GET("videos/search")
    suspend fun searchVideos(
        @Query("query") query: String,
        @Query("per_page") perPage: Int,
        @Query("page") page: Int,
    ): PexelsVideoResponse
}
