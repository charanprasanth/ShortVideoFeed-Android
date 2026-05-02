package com.shortvideo.features.feed.presentation.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shortvideo.core.utils.VideoPlayerManager
import com.shortvideo.features.feed.domain.model.Video
import com.shortvideo.features.feed.presentation.state.FeedUiState
import com.shortvideo.features.feed.presentation.viewmodel.FeedViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FeedScreen(
    playerManager: VideoPlayerManager,
    onNavigateToProfile: (creatorUsername: String) -> Unit,
    initialPage: Int = 0,
    viewModel: FeedViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        is FeedUiState.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color.White)
            }
        }
        is FeedUiState.Error -> {
            ErrorScreen(
                message = state.message,
                onRetry = viewModel::loadVideos
            )
        }
        is FeedUiState.Success -> {
            VideoFeedContent(
                videos = state.videos,
                playerManager = playerManager,
                onLikeToggle = viewModel::toggleLike,
                onNavigateToProfile = onNavigateToProfile,
                onPageChanged = viewModel::onVideoVisible,
                initialPage = initialPage
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun VideoFeedContent(
    videos: List<Video>,
    playerManager: VideoPlayerManager,
    onLikeToggle: (videoId: Long) -> Unit,
    onNavigateToProfile: (creatorUsername: String) -> Unit,
    onPageChanged: (index: Int) -> Unit,
    initialPage: Int = 0
) {
    val safeInitial = initialPage.coerceIn(0, maxOf(0, videos.size - 1))

    val pagerState = rememberPagerState(
        initialPage = safeInitial,
        pageCount = { videos.size }
    )

    LaunchedEffect(pagerState, videos.size) {
        snapshotFlow { pagerState.currentPage }
            .distinctUntilChanged()
            .filter { page -> page < videos.size }
            .collect { page ->
                playerManager.setCurrentVisible(videos[page].id)
                onPageChanged(page)
            }
    }

    VerticalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize(),
        beyondViewportPageCount = 1
    ) { pageIndex ->
        if (pageIndex >= videos.size) return@VerticalPager

        val video = videos[pageIndex]
        val isVisible = pagerState.currentPage == pageIndex

        VideoFeedItem(
            video = video,
            isVisible = isVisible,
            playerManager = playerManager,
            onLikeClick = { onLikeToggle(video.id) },
            onUsernameClick = { onNavigateToProfile(video.creator.username) },
            modifier = Modifier.fillMaxSize()
        )
    }
}