package com.shortvideo.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.shortvideo.core.utils.VideoPlayerManager
import com.shortvideo.features.feed.domain.model.Video
import com.shortvideo.features.feed.presentation.ui.FeedScreen
import com.shortvideo.features.profile.presentation.ui.ProfileScreen
import java.net.URLEncoder

object Routes {
    const val FEED = "feed"
    const val FEED_FROM_PROFILE =
        "feed_profile?" +
                "preselectedVideoId={preselectedVideoId}&" +
                "preselectedVideoUrl={preselectedVideoUrl}&" +
                "preselectedVideoUsername={preselectedVideoUsername}&" +
                "preselectedVideoThumbnail={preselectedVideoThumbnail}&" +
                "preselectedVideoDuration={preselectedVideoDuration}&" +
                "preselectedCreatorId={preselectedCreatorId}"

    fun feedFromProfile(video: Video): String {
        val encodedUrl      = URLEncoder.encode(video.videoUrl,           "UTF-8")
        val encodedThumb    = URLEncoder.encode(video.thumbnailUrl,       "UTF-8")
        val encodedUsername = URLEncoder.encode(video.creator.username,   "UTF-8")
        return "feed_profile?" +
                "preselectedVideoId=${video.id}&" +
                "preselectedVideoUrl=$encodedUrl&" +
                "preselectedVideoUsername=$encodedUsername&" +
                "preselectedVideoThumbnail=$encodedThumb&" +
                "preselectedVideoDuration=${video.duration}&" +
                "preselectedCreatorId=${video.creator.id}"
    }

    const val PROFILE = "profile?username={username}"
    fun profile(username: String = "") = "profile?username=$username"
}

@Composable
fun AppNavGraph(
    playerManager: VideoPlayerManager = hiltViewModel<NavHostViewModel>().playerManager
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val isFeedActive = currentRoute == Routes.FEED ||
            currentRoute?.startsWith("feed_profile") == true
    val isProfileActive = currentRoute?.startsWith("profile") == true

    Scaffold(
        containerColor = Color.Black,
        bottomBar = {
            NavigationBar(containerColor = Color.Black) {

                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, "Feed", tint = Color.White) },
                    label = { Text("Feed", color = Color.White) },
                    selected = isFeedActive,
                    onClick = {
                        navController.navigate(Routes.FEED) {
                            popUpTo(Routes.FEED) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        indicatorColor = Color.White.copy(alpha = 0.15f)
                    )
                )

                NavigationBarItem(
                    icon = { Icon(Icons.Default.Person, "Profile", tint = Color.White) },
                    label = { Text("Profile", color = Color.White) },
                    selected = isProfileActive,
                    onClick = {
                        navController.navigate(Routes.profile()) {
                            popUpTo(Routes.FEED) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        indicatorColor = Color.White.copy(alpha = 0.15f)
                    )
                )
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Routes.FEED,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(route = Routes.FEED) {
                FeedScreen(
                    playerManager = playerManager,
                    onNavigateToProfile = { username ->
                        navController.navigate(Routes.profile(username))
                    }
                )
            }

            composable(
                route = Routes.FEED_FROM_PROFILE,
                arguments = listOf(
                    navArgument("preselectedVideoId")        { type = NavType.LongType },
                    navArgument("preselectedVideoUrl")       { type = NavType.StringType },
                    navArgument("preselectedVideoUsername")  { type = NavType.StringType },
                    navArgument("preselectedVideoThumbnail") { type = NavType.StringType },
                    navArgument("preselectedVideoDuration")  { type = NavType.IntType },
                    navArgument("preselectedCreatorId")      { type = NavType.LongType }
                )
            ) {
                FeedScreen(
                    playerManager = playerManager,
                    onNavigateToProfile = { username ->
                        navController.navigate(Routes.profile(username))
                    }
                )
            }

            composable(
                route = Routes.PROFILE,
                arguments = listOf(
                    navArgument("username") {
                        type = NavType.StringType
                        defaultValue = ""
                    }
                )
            ) {
                ProfileScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onVideoClick = { _, video ->
                        navController.navigate(Routes.feedFromProfile(video)) {
                            popUpTo(Routes.PROFILE) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}