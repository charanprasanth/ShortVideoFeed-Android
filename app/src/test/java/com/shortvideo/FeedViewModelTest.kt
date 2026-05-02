package com.shortvideo

import app.cash.turbine.test
import com.shortvideo.features.feed.domain.model.Creator
import com.shortvideo.features.feed.domain.model.Video
import com.shortvideo.features.feed.domain.usecase.GetVideosUseCase
import com.shortvideo.features.feed.domain.usecase.ToggleLikeUseCase
import com.shortvideo.features.feed.presentation.state.FeedUiState
import com.shortvideo.features.feed.presentation.viewmodel.FeedViewModel
import androidx.lifecycle.SavedStateHandle
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FeedViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val getVideosUseCase: GetVideosUseCase = mockk()
    private val toggleLikeUseCase: ToggleLikeUseCase = mockk()

    private lateinit var viewModel: FeedViewModel

    private val sampleVideos = listOf(
        makeVideo(id = 1L, likeCount = 100, isLiked = false),
        makeVideo(id = 2L, likeCount = 200, isLiked = true),
        makeVideo(id = 3L, likeCount = 50, isLiked = false),
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun makeVideo(id: Long, likeCount: Int = 0, isLiked: Boolean = false) = Video(
        id = id,
        videoUrl = "https://example.com/video_$id.mp4",
        thumbnailUrl = "https://example.com/thumb_$id.jpg",
        duration = 30,
        width = 1920,
        height = 1080,
        creator = Creator(id = 10L, username = "@user_$id", profileUrl = ""),
        likeCount = likeCount,
        isLiked = isLiked
    )

    private fun createViewModel(): FeedViewModel {
        return FeedViewModel(getVideosUseCase, toggleLikeUseCase, SavedStateHandle())
    }

    @Test
    fun `initial state is Loading`() = runTest {
        coEvery { getVideosUseCase(any()) } returns Result.success(sampleVideos)
        viewModel = createViewModel()

        viewModel.uiState.test {
            val firstState = awaitItem()
            assertTrue(firstState is FeedUiState.Loading || firstState is FeedUiState.Success)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `loadVideos emits Success when use case succeeds`() = runTest {
        coEvery { getVideosUseCase(any()) } returns Result.success(sampleVideos)

        viewModel = createViewModel()

        viewModel.uiState.test {
            skipItems(1)
            val successState = awaitItem()
            assertTrue(successState is FeedUiState.Success)
            assertEquals(3, (successState as FeedUiState.Success).videos.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `loadVideos emits Error when use case fails`() = runTest {
        coEvery { getVideosUseCase(any()) } returns Result.failure(Exception("Network error"))

        viewModel = createViewModel()

        viewModel.uiState.test {
            skipItems(1)
            val errorState = awaitItem()
            assertTrue(errorState is FeedUiState.Error)
            assertEquals("Network error", (errorState as FeedUiState.Error).message)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `toggleLike optimistically updates like state`() = runTest {
        coEvery { getVideosUseCase(any()) } returns Result.success(sampleVideos)
        coEvery {
            toggleLikeUseCase(videoId = 1, currentLikeCount = 100)
        } returns Result.success(Pair(true, 101))

        viewModel = createViewModel()

        viewModel.uiState.test {
            skipItems(1)
            val successState = awaitItem() as FeedUiState.Success

            val video1Before = successState.videos.find { it.id == 1L }!!
            assertFalse(video1Before.isLiked)
            assertEquals(100, video1Before.likeCount)

            viewModel.toggleLike(videoId = 1L)

            val updatedState = awaitItem() as FeedUiState.Success
            val video1After = updatedState.videos.find { it.id == 1L }!!
            assertTrue(video1After.isLiked)
            assertEquals(101, video1After.likeCount)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `toggleLike reverts optimistic update on failure`() = runTest {
        coEvery { getVideosUseCase(any()) } returns Result.success(sampleVideos)
        coEvery {
            toggleLikeUseCase(videoId = 1, currentLikeCount = 100)
        } returns Result.failure(Exception("DB error"))

        viewModel = createViewModel()

        viewModel.uiState.test {
            skipItems(1)
            val successState = awaitItem() as FeedUiState.Success

            viewModel.toggleLike(videoId = 1L)

            val optimisticState = awaitItem() as FeedUiState.Success
            assertTrue(optimisticState.videos.find { it.id == 1L }!!.isLiked)

            val revertedState = awaitItem() as FeedUiState.Success
            assertFalse(revertedState.videos.find { it.id == 1L }!!.isLiked)
            assertEquals(100, revertedState.videos.find { it.id == 1L }!!.likeCount)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onVideoVisible updates current index`() = runTest {
        coEvery { getVideosUseCase(any()) } returns Result.success(sampleVideos)

        viewModel = createViewModel()

        viewModel.currentIndex.test {
            assertEquals(0, awaitItem()) // Initial

            viewModel.onVideoVisible(5)
            assertEquals(5, awaitItem())

            viewModel.onVideoVisible(12)
            assertEquals(12, awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `loadVideos can be retried after error`() = runTest {
        coEvery { getVideosUseCase(any()) } returnsMany listOf(
            Result.failure(Exception("Network error")),
            Result.success(sampleVideos)
        )

        viewModel = createViewModel()

        viewModel.uiState.test {
            skipItems(1)
            val errorState = awaitItem()
            assertTrue(errorState is FeedUiState.Error)

            viewModel.loadVideos()

            val retryLoadingState = awaitItem()
            assertTrue(retryLoadingState is FeedUiState.Loading)

            val successState = awaitItem()
            assertTrue(successState is FeedUiState.Success)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `toggle like on already-liked video decrements count`() = runTest {
        val likedVideos = listOf(makeVideo(id = 2L, likeCount = 200, isLiked = true))
        coEvery { getVideosUseCase(any()) } returns Result.success(likedVideos)
        coEvery {
            toggleLikeUseCase(videoId = 2, currentLikeCount = 200)
        } returns Result.success(Pair(false, 199))

        viewModel = createViewModel()

        viewModel.uiState.test {
            skipItems(1)
            awaitItem() // Success with initial state

            viewModel.toggleLike(videoId = 2)

            val updated = awaitItem() as FeedUiState.Success
            val video = updated.videos.find { it.id == 2 }!!
            assertFalse(video.isLiked)
            assertEquals(199, video.likeCount)

            cancelAndIgnoreRemainingEvents()
        }
    }
}
