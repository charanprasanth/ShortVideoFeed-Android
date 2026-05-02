package com.shortvideo

import com.shortvideo.features.feed.data.remote.dto.PexelsUserDto
import com.shortvideo.features.feed.data.remote.dto.PexelsVideoDto
import com.shortvideo.features.feed.data.remote.dto.PexelsVideoFileDto
import com.shortvideo.features.feed.data.remote.dto.PexelsVideoPictureDto
import com.shortvideo.features.feed.data.remote.dto.PexelsVideoResponse
import com.shortvideo.features.feed.data.remote.dto.toDomain
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VideoMapperTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private fun makeVideoDto(
        id: Long = 1L,
        quality: String = "hd",
        fileType: String = "video/mp4",
        link: String = "https://example.com/video.mp4"
    ) = PexelsVideoDto(
        id = id,
        width = 1920,
        height = 1080,
        url = "https://pexels.com/video/$id",
        image = "https://pexels.com/thumb/$id.jpg",
        duration = 30,
        user = PexelsUserDto(id = 10L, name = "John Doe", url = "https://pexels.com/john"),
        videoFiles = listOf(
            PexelsVideoFileDto(
                id = 100,
                quality = quality,
                fileType = fileType,
                width = 1920,
                height = 1080,
                fps = 30.0,
                link = link
            )
        ),
        videoPictures = listOf(
            PexelsVideoPictureDto(id = 200L, picture = "https://example.com/thumb.jpg", nr = 0)
        )
    )

    @Test
    fun `toDomain maps video id correctly`() {
        val dto = makeVideoDto(id = 42L)
        val domain = dto.toDomain()
        assertEquals(42L, domain.id)
    }

    @Test
    fun `toDomain maps thumbnail url correctly`() {
        val dto = makeVideoDto(id = 1L)
        val domain = dto.toDomain()
        assertEquals("https://pexels.com/thumb/1.jpg", domain.thumbnailUrl)
    }

    @Test
    fun `toDomain maps creator username with @ prefix and underscores`() {
        val dto = makeVideoDto()
        val domain = dto.toDomain()
        assertEquals("@john_doe", domain.creator.username)
    }

    @Test
    fun `toDomain picks mp4 file over non-mp4`() {
        val dto = makeVideoDto().copy(
            videoFiles = listOf(
                PexelsVideoFileDto(1, "hd", "video/webm", 1920, 1080, 30.0, "https://example.com/video.webm"),
                PexelsVideoFileDto(2, "sd", "video/mp4", 1280, 720, 30.0, "https://example.com/video.mp4"),
            )
        )
        val domain = dto.toDomain()
        assertTrue("Expected mp4 url", domain.videoUrl.contains(".mp4"))
    }

    @Test
    fun `toDomain prefers hd quality over sd`() {
        val dto = makeVideoDto().copy(
            videoFiles = listOf(
                PexelsVideoFileDto(1, "sd", "video/mp4", 1280, 720, 30.0, "https://example.com/sd.mp4"),
                PexelsVideoFileDto(2, "hd", "video/mp4", 1920, 1080, 30.0, "https://example.com/hd.mp4"),
            )
        )
        val domain = dto.toDomain()
        assertEquals("https://example.com/hd.mp4", domain.videoUrl)
    }

    @Test
    fun `toDomain falls back to first link if no mp4`() {
        val dto = makeVideoDto().copy(
            videoFiles = listOf(
                PexelsVideoFileDto(1, "hd", "video/hls", 1920, 1080, 30.0, "https://example.com/stream.m3u8"),
            )
        )
        val domain = dto.toDomain()
        assertEquals("https://example.com/stream.m3u8", domain.videoUrl)
    }

    @Test
    fun `toDomain returns empty videoUrl when videoFiles is empty`() {
        val dto = makeVideoDto().copy(videoFiles = emptyList())
        val domain = dto.toDomain()
        assertEquals("", domain.videoUrl)
    }

    @Test
    fun `toDomain maps duration correctly`() {
        val dto = makeVideoDto().copy()
        val domain = dto.toDomain()
        assertEquals(30, domain.duration)
    }

    @Test
    fun `toDomain generates deterministic like count from video id`() {
        val dto1 = makeVideoDto(id = 100L)
        val dto2 = makeVideoDto(id = 100L)
        assertEquals(dto1.toDomain().likeCount, dto2.toDomain().likeCount)
    }

    @Test
    fun `deserializes PexelsVideoResponse correctly`() {
        val responseJson = """
            {
                "page": 1,
                "per_page": 1,
                "total_results": 500,
                "videos": [
                    {
                        "id": 999,
                        "width": 1920,
                        "height": 1080,
                        "url": "https://pexels.com/video/999",
                        "image": "https://pexels.com/thumb/999.jpg",
                        "duration": 15,
                        "user": {
                            "id": 5,
                            "name": "Jane Smith",
                            "url": "https://pexels.com/jane"
                        },
                        "video_files": [
                            {
                                "id": 10,
                                "quality": "hd",
                                "file_type": "video/mp4",
                                "width": 1920,
                                "height": 1080,
                                "fps": 30.0,
                                "link": "https://cdn.pexels.com/hd.mp4"
                            }
                        ],
                        "video_pictures": []
                    }
                ]
            }
        """.trimIndent()

        val response = json.decodeFromString<PexelsVideoResponse>(responseJson)

        assertEquals(1, response.page)
        assertEquals(500, response.totalResults)
        assertEquals(1, response.videos.size)
        assertEquals(999, response.videos.first().id)
        assertEquals("Jane Smith", response.videos.first().user.name)
    }

    @Test
    fun `deserializes response with missing optional fields`() {
        val responseJson = """
            {
                "page": 2,
                "per_page": 10,
                "total_results": 100,
                "videos": []
            }
        """.trimIndent()

        val response = json.decodeFromString<PexelsVideoResponse>(responseJson)

        assertEquals(2, response.page)
        assertTrue(response.videos.isEmpty())
        assertEquals(null, response.nextPage)
    }
}
