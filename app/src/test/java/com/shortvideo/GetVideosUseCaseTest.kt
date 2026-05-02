package com.shortvideo

import com.shortvideo.features.feed.domain.model.Creator
import com.shortvideo.features.feed.domain.model.Video
import com.shortvideo.features.feed.domain.repository.VideoRepository
import com.shortvideo.features.feed.domain.usecase.GetVideosUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetVideosUseCaseTest {

    private val repository: VideoRepository = mockk()
    private lateinit var useCase: GetVideosUseCase

    private fun makeVideos(count: Int, startId: Int = 1): List<Video> = (startId until startId + count).map { id ->
        Video(
            id = id.toLong(),
            videoUrl = "https://example.com/video_$id.mp4",
            thumbnailUrl = "https://example.com/thumb_$id.jpg",
            duration = 15,
            width = 1080,
            height = 1920,
            creator = Creator(id = 1L, username = "@user", profileUrl = ""),
            likeCount = 100
        )
    }

    @Before
    fun setup() {
        useCase = GetVideosUseCase(repository)
    }

    @Test
    fun `fetches single page when count is under 80`() = runTest {
        coEvery { repository.fetchVideos(page = 1, perPage = 30) } returns Result.success(makeVideos(30))

        val result = useCase(totalCount = 30)

        assertTrue(result.isSuccess)
        assertEquals(30, result.getOrNull()!!.size)
        coVerify(exactly = 1) { repository.fetchVideos(any(), any()) }
    }

    @Test
    fun `fetches multiple pages when count exceeds 80`() = runTest {
        coEvery { repository.fetchVideos(page = 1, perPage = 80) } returns Result.success(makeVideos(80, startId = 1))
        coEvery { repository.fetchVideos(page = 2, perPage = 80) } returns Result.success(makeVideos(80, startId = 81))
        coEvery { repository.fetchVideos(page = 3, perPage = 40) } returns Result.success(makeVideos(40, startId = 161))

        val result = useCase(totalCount = 200)

        assertTrue(result.isSuccess)
        assertEquals(200, result.getOrNull()!!.size)
        coVerify(exactly = 3) { repository.fetchVideos(any(), any()) }
    }

    @Test
    fun `returns partial results when second page fails`() = runTest {
        coEvery { repository.fetchVideos(page = 1, perPage = 80) } returns Result.success(makeVideos(80))
        coEvery { repository.fetchVideos(page = 2, perPage = 80) } returns Result.failure(Exception("Network error"))

        val result = useCase(totalCount = 160)

        assertTrue(result.isSuccess)
        assertEquals(80, result.getOrNull()!!.size)
    }

    @Test
    fun `returns failure when first page fails`() = runTest {
        coEvery { repository.fetchVideos(page = 1, perPage = 80) } returns Result.failure(Exception("Network error"))

        val result = useCase(totalCount = 80)

        assertTrue(result.isFailure)
        assertEquals("Network error", result.exceptionOrNull()!!.message)
    }

    @Test
    fun `deducts fetched count correctly across pages`() = runTest {
        coEvery { repository.fetchVideos(page = 1, perPage = 80) } returns Result.success(makeVideos(80))
        coEvery { repository.fetchVideos(page = 2, perPage = 20) } returns Result.success(makeVideos(20, startId = 81))

        val result = useCase(totalCount = 100)

        assertTrue(result.isSuccess)
        assertEquals(100, result.getOrNull()!!.size)
        coVerify(exactly = 1) { repository.fetchVideos(page = 1, perPage = 80) }
        coVerify(exactly = 1) { repository.fetchVideos(page = 2, perPage = 20) }
    }
}
