package ru.playlistmaker

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import ru.playlistmaker.library.LibraryViewModel
import androidx.compose.ui.unit.dp
import ru.playlistmaker.domain.Track
import ru.playlistmaker.player.AndroidAudioEngine
import ru.playlistmaker.player.PlayerSession
import ru.playlistmaker.player.PlayerState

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
    Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        ScreenHeader(R.string.track_details, onBack)
        if (track != null) {
            TrackArtwork(track.artworkUrl, Modifier.fillMaxWidth().height(240.dp))
            Spacer(Modifier.height(16.dp))
            Text(track.name, style = MaterialTheme.typography.headlineSmall)
            Text(track.artist, style = MaterialTheme.typography.bodyLarge)
            Text(track.formattedDuration)
            Row {
                val favoriteLabel = stringResource(if (favorite) R.string.remove_from_favorites else R.string.add_to_favorites)
                IconButton(onClick = { vm.toggleFavorite() }, modifier = Modifier.semantics { contentDescription = favoriteLabel }) { Text(if (favorite) "♥" else "♡", style = MaterialTheme.typography.headlineMedium) }
                TextButton(onClick = { showPlaylists = true }) { Text(stringResource(R.string.add_to_playlist)) }
            }
            Spacer(Modifier.height(20.dp))
            when (state) {
                PlayerState.LOADING -> CircularProgressIndicator()
                PlayerState.ERROR -> Text(stringResource(R.string.preview_error))
                PlayerState.UNAVAILABLE -> Text(stringResource(R.string.preview_unavailable))
                PlayerState.READY, PlayerState.PLAYING -> {
                    FloatingActionButton(onClick = session::toggle) {
                        Text(stringResource(if (state == PlayerState.PLAYING) R.string.pause else R.string.play))
                    }
                    TextButton(onClick = { showSpeed = true }) { Text(stringResource(R.string.playback_speed, speed)) }
                }
                PlayerState.CLOSED -> Unit
            }
        }
    }
    if (showSpeed) {
        ModalBottomSheet(onDismissRequest = { showSpeed = false }) {
            Text(stringResource(R.string.choose_speed), style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(16.dp))
            listOf(0.75f, 1f, 1.25f, 1.5f).forEach { option ->
                Text(stringResource(R.string.playback_speed, option), modifier = Modifier.fillMaxWidth().clickable {
                    session.setSpeed(option)
                    showSpeed = false
                }.padding(18.dp))
            }
            Spacer(Modifier.height(24.dp))
        }
    }
    if (showPlaylists) {
        ModalBottomSheet(onDismissRequest = { showPlaylists = false }) {
            Text(stringResource(R.string.choose_playlist), style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(16.dp))
            if (playlists.isEmpty()) Text(stringResource(R.string.no_playlists), modifier = Modifier.padding(16.dp))
            playlists.forEach { playlist ->
                Text(playlist.name, modifier = Modifier.fillMaxWidth().clickable {
                    vm.addTrack(playlist.id) { added -> Toast.makeText(context, if (added) addedText else duplicateText, Toast.LENGTH_SHORT).show() }
                    showPlaylists = false
                }.padding(18.dp))
            }
            TextButton(onClick = { showPlaylists = false; onNewPlaylist() }) { Text(stringResource(R.string.new_playlist)) }
            Spacer(Modifier.height(24.dp))
        }
    }

}
