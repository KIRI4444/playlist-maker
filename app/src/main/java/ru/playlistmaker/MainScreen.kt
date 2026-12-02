package ru.playlistmaker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.playlistmaker.ui.theme.FigmaIcon
import ru.playlistmaker.ui.theme.LocalPlaylistDark
import ru.playlistmaker.ui.theme.PlaylistBlue

@Composable
fun MainScreen(onNavigate: (MainDestination) -> Unit) {
    val dark = LocalPlaylistDark.current
    Column(Modifier.fillMaxSize().background(PlaylistBlue)) {
        Box(Modifier.fillMaxWidth().statusBarsPadding().height(70.dp), contentAlignment = Alignment.CenterStart) {
            Text(stringResource(R.string.app_name), color = Color.White, fontSize = 22.sp,
                fontWeight = FontWeight.Medium, modifier = Modifier.padding(start = 16.dp))
        }
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)).padding(start = 16.dp, end = 16.dp, top = 8.dp)) {
            MainDestination.entries.forEach { destination ->
                Row(Modifier.fillMaxWidth().height(66.dp).clickable { onNavigate(destination) }.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    val name = when (destination) {
                        MainDestination.SEARCH -> "search"
                        MainDestination.PLAYLISTS -> "library"
                        MainDestination.FAVORITES -> "favorite"
                        MainDestination.SETTINGS -> "settings"
                    }
                    FigmaIcon(name + if (dark) "_dark" else "", Modifier.size(24.dp))
                    Text(stringResource(destination.titleRes), modifier = Modifier.weight(1f).padding(start = 8.dp), fontSize = 22.sp,
                        fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onBackground, maxLines = 1)
                    FigmaIcon(if (dark) "forward_dark" else "forward", Modifier.size(24.dp))
                }
            }
        }
    }
}
