package ru.playlistmaker

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.playlistmaker.domain.Track
import ru.playlistmaker.library.LibraryViewModel
import ru.playlistmaker.player.AndroidAudioEngine
import ru.playlistmaker.player.PlayerSession
import ru.playlistmaker.player.PlayerState
import ru.playlistmaker.ui.theme.FigmaIcon
import ru.playlistmaker.ui.theme.PlaylistGray

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackDetailsScreen(track: Track?, vm: LibraryViewModel, onBack: () -> Unit, onNewPlaylist: () -> Unit) {
    val session = remember(track?.id) { PlayerSession(AndroidAudioEngine(), track?.previewUrl) }
    val state by session.state.collectAsState()
    val speed by session.speed.collectAsState()
    var showSpeed by remember { mutableStateOf(false) }
    var showPlaylists by remember { mutableStateOf(false) }
    val favorite by vm.favorite.collectAsState()
    val playlists by vm.playlists.collectAsState()
    val context = LocalContext.current
    val addedText = stringResource(R.string.added_to_playlist)
    val duplicateText = stringResource(R.string.already_in_playlist)
    LaunchedEffect(Unit) { vm.refresh() }
    DisposableEffect(session) { onDispose { session.close() } }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(R.string.track_details, onBack, showTitle = false)
        if (track != null) Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
            Spacer(Modifier.height(26.dp))
            TrackArtwork(track.artworkUrl, Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(8.dp)))
            Spacer(Modifier.height(24.dp))
            Text(track.name, fontSize = 22.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.height(8.dp))
            Text(track.artist, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.height(30.dp))
            val favoriteLabel = stringResource(if (favorite) R.string.remove_from_favorites else R.string.add_to_favorites)
            val addLabel = stringResource(R.string.add_to_playlist)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Box(Modifier.size(51.dp).clickable { showPlaylists = true }.semantics { contentDescription = addLabel }, contentAlignment = Alignment.Center) {
                    FigmaIcon("player_queue", Modifier.size(51.dp))
                }
                when (state) {
                    PlayerState.LOADING -> Box(Modifier.size(100.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                    PlayerState.READY, PlayerState.PLAYING -> {
                        val playLabel = stringResource(if (state == PlayerState.PLAYING) R.string.pause else R.string.play)
                        Box(Modifier.size(100.dp).clickable(onClick = session::toggle).semantics { contentDescription = playLabel }, contentAlignment = Alignment.Center) {
                            if (state == PlayerState.PLAYING) Text("❚❚", fontSize = 42.sp, color = MaterialTheme.colorScheme.onBackground)
                            else FigmaIcon("player_play", Modifier.size(100.dp))
                        }
                    }
                    PlayerState.ERROR, PlayerState.UNAVAILABLE, PlayerState.CLOSED -> Spacer(Modifier.size(100.dp))
                }
                Box(Modifier.size(51.dp).clickable { vm.toggleFavorite() }.semantics { contentDescription = favoriteLabel }, contentAlignment = Alignment.Center) {
                    if (favorite) Box(Modifier.fillMaxSize().background(Color(0xFFF44336), CircleShape), contentAlignment = Alignment.Center) { Text("♥", color = Color.White, fontSize = 27.sp) }
                    else FigmaIcon("player_favorite", Modifier.size(51.dp))
                }
            }
            when (state) {
                PlayerState.ERROR -> Text(stringResource(R.string.preview_error), color = MaterialTheme.colorScheme.onBackground)
                PlayerState.UNAVAILABLE -> Text(stringResource(R.string.preview_unavailable), color = MaterialTheme.colorScheme.onBackground)
                PlayerState.READY, PlayerState.PLAYING -> TextButton(onClick = { showSpeed = true }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text(stringResource(R.string.playback_speed, speed)) }
                else -> Unit
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.track_duration), color = PlaylistGray, fontSize = 13.sp)
                Text(track.formattedDuration, color = MaterialTheme.colorScheme.onBackground, fontSize = 13.sp)
            }
        }
    }
    if (showSpeed) {
        ModalBottomSheet(onDismissRequest = { showSpeed = false }, containerColor = MaterialTheme.colorScheme.surface) {
            Text(stringResource(R.string.choose_speed), style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(16.dp))
            listOf(0.75f, 1f, 1.25f, 1.5f).forEach { option ->
                Text(stringResource(R.string.playback_speed, option), modifier = Modifier.fillMaxWidth().clickable { session.setSpeed(option); showSpeed = false }.padding(18.dp))
            }
            Spacer(Modifier.height(24.dp))
        }
    }
    if (showPlaylists) {
        ModalBottomSheet(onDismissRequest = { showPlaylists = false }, containerColor = MaterialTheme.colorScheme.surface) {
            Text(stringResource(R.string.choose_playlist), style = MaterialTheme.typography.titleLarge, modifier = Modifier.align(Alignment.CenterHorizontally).padding(16.dp))
            if (playlists.isEmpty()) Text(stringResource(R.string.no_playlists), modifier = Modifier.padding(16.dp))
            playlists.forEach { playlist ->
                Row(Modifier.fillMaxWidth().height(61.dp).clickable {
                    vm.addTrack(playlist.id) { added -> Toast.makeText(context, if (added) addedText else duplicateText, Toast.LENGTH_SHORT).show() }
                    showPlaylists = false
                }.padding(horizontal = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                    TrackArtwork(playlist.coverPath, Modifier.size(45.dp))
                    Column(Modifier.weight(1f).padding(start = 8.dp)) {
                        Text(playlist.name, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 16.sp)
                        Text(pluralStringResource(R.plurals.track_count, playlist.trackCount, playlist.trackCount), color = PlaylistGray, fontSize = 11.sp)
                    }
                }
            }
            TextButton(onClick = { showPlaylists = false; onNewPlaylist() }) { Text(stringResource(R.string.new_playlist)) }
            Spacer(Modifier.height(24.dp))
        }
    }
}
