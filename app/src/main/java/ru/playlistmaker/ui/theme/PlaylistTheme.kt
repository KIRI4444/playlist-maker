package ru.playlistmaker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val PlaylistBlue = Color(0xFF3772E7)
val PlaylistBlack = Color(0xFF1A1B22)
val PlaylistGray = Color(0xFFAEAFB4)
val PlaylistLightGray = Color(0xFFE6E8EB)
val LocalPlaylistDark = staticCompositionLocalOf { false }

private val LightColors = lightColorScheme(primary = PlaylistBlue, background = Color.White, surface = Color.White, onBackground = PlaylistBlack, onSurface = PlaylistBlack)
private val DarkColors = darkColorScheme(primary = PlaylistBlue, background = PlaylistBlack, surface = PlaylistBlack, onBackground = Color.White, onSurface = Color.White)

@Composable
fun PlaylistTheme(dark: Boolean = false, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalPlaylistDark provides dark) {
        MaterialTheme(colorScheme = if (dark) DarkColors else LightColors) {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background, content = content)
        }
    }
}
