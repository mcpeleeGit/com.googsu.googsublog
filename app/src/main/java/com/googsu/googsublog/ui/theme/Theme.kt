package com.googsu.googsublog.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF1B6B4B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8F2E4),
    onPrimaryContainer = Color(0xFF062016),
    secondary = Color(0xFF52635A),
    background = Color(0xFFFCFDF9),
    onBackground = Color(0xFF1A1C19),
    surface = Color.White,
    onSurface = Color(0xFF1A1C19),
    surfaceVariant = Color(0xFFE9EEE8),
    onSurfaceVariant = Color(0xFF424940),
    outline = Color(0xFF73796F)
)

@Composable
fun GoogsuBlogTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = MaterialTheme.typography,
        content = content
    )
}
