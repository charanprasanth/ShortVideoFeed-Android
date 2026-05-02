package com.shortvideo.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFF3B5C),
    secondary = Color(0xFF25F4EE),
    background = Color.Black,
    surface = Color(0xFF1A1A1A),
    onBackground = Color.White,
    onSurface = Color.White,
)

@Composable
fun ShortVideoTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
