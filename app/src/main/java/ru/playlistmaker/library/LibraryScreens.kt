package ru.playlistmaker.library

import android.widget.Toast
import android.content.Intent
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.playlistmaker.R
import ru.playlistmaker.ScreenHeader
import ru.playlistmaker.TrackArtwork
import ru.playlistmaker.domain.Track

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PlaylistsScreen(vm: LibraryViewModel, onBack: () -> Unit, onCreate: () -> Unit, onOpen: (Long) -> Unit) {
    val playlists by vm.playlists.collectAsState()
    var delete by remember { mutableStateOf<Playlist?>(null) }
    var source by remember { mutableStateOf<Playlist?>(null) }
    var merge by remember { mutableStateOf<Pair<Playlist, Playlist>?>(null) }
    val context = LocalContext.current
    LaunchedEffect(Unit) { vm.refresh() }
    Scaffold(floatingActionButton = { FloatingActionButton(onClick = onCreate) { Text("+") } }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            ScreenHeader(R.string.playlists, onBack)
            if (playlists.isEmpty()) Text(stringResource(R.string.no_playlists))
            LazyColumn { items(playlists, key = { it.id }) { playlist ->
                Row(Modifier.fillMaxWidth().combinedClickable(onClick = { onOpen(playlist.id) }, onLongClick = { source = playlist }).padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    TrackArtwork(playlist.coverPath, Modifier.size(56.dp))
                    Column(Modifier.padding(start = 12.dp)) {
                        Text(playlist.name, style = MaterialTheme.typography.titleMedium)
                        Text(pluralStringResource(R.plurals.track_count, playlist.trackCount, playlist.trackCount))
                    }
                }
            } }
        }
    }
    source?.let { current ->
        ModalBottomSheet(onDismissRequest = { source = null }) {
            Text(stringResource(R.string.choose_merge_target), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp))
            val options = playlists.filter { it.id != current.id }
            if (options.isEmpty()) Text(stringResource(R.string.no_merge_targets), modifier = Modifier.padding(16.dp))
            options.forEach { target ->
                Text(target.name, modifier = Modifier.fillMaxWidth().clickable { source = null; merge = current to target }.padding(16.dp))
            }
            TextButton(onClick = { source = null; delete = current }, modifier = Modifier.padding(16.dp)) { Text(stringResource(R.string.delete_playlist)) }
            Spacer(Modifier.height(24.dp))
        }
    }
    delete?.let { playlist -> ConfirmDialog(R.string.delete_playlist_confirmation, { vm.deletePlaylist(playlist.id) {}; delete = null }, { delete = null }) }
    merge?.let { (from, target) ->
        ConfirmDialog(R.string.merge_confirmation, {
            vm.merge(from.id, target.id) { Toast.makeText(context, context.getString(R.string.merged_playlists, from.name, target.name), Toast.LENGTH_LONG).show() }
            merge = null
        }, { merge = null })
    }
}

@Composable
fun NewPlaylistScreen(vm: LibraryViewModel, onBack: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var coverUri by rememberSaveable { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val saveError = stringResource(R.string.playlist_save_error)
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) coverUri = result.data?.data?.toString()
    }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenHeader(R.string.new_playlist, onBack)
        TrackArtwork(coverUri, Modifier.size(120.dp).clickable { picker.launch(Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI).setType("image/*")) })
        TextButton(onClick = { picker.launch(Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI).setType("image/*")) }) { Text(stringResource(R.string.choose_cover)) }
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(stringResource(R.string.playlist_name)) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text(stringResource(R.string.playlist_description)) }, modifier = Modifier.fillMaxWidth())
        Button(onClick = { vm.create(name, description, coverUri, onBack) { Toast.makeText(context, saveError, Toast.LENGTH_LONG).show() } }, enabled = name.isNotBlank(), modifier = Modifier.align(Alignment.CenterHorizontally)) { Text(stringResource(R.string.create)) }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FavoritesScreen(vm: LibraryViewModel, onBack: () -> Unit, onTrack: (Long) -> Unit) {
    val tracks by vm.favorites.collectAsState()
    var remove by remember { mutableStateOf<Track?>(null) }
    LaunchedEffect(Unit) { vm.refresh() }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        ScreenHeader(R.string.favorites, onBack)
        if (tracks.isEmpty()) Text(stringResource(R.string.no_favorites))
        LazyColumn { items(tracks, key = { it.id }) { track ->
            Row(Modifier.fillMaxWidth().combinedClickable(onClick = { onTrack(track.id) }, onLongClick = { remove = track }).padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                TrackArtwork(track.artworkUrl, Modifier.size(56.dp))
                Column(Modifier.weight(1f).padding(start = 12.dp)) { Text(track.name); Text(track.artist, style = MaterialTheme.typography.bodySmall) }
                Text(track.formattedDuration)
            }
        } }
    }
    remove?.let { track -> ConfirmDialog(R.string.remove_favorite_confirmation, onConfirm = { vm.removeFavorite(track); remove = null }, onDismiss = { remove = null }) }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PlaylistDetailsScreen(vm: LibraryViewModel, id: Long, onBack: () -> Unit, onTrack: (Long) -> Unit) {
    val playlist by vm.playlist.collectAsState()
    val tracks by vm.tracks.collectAsState()
    val playlists by vm.playlists.collectAsState()
    var removeTrack by remember { mutableStateOf<Track?>(null) }
    var delete by remember { mutableStateOf(false) }
    var chooseMerge by remember { mutableStateOf(false) }
    var mergeTarget by remember { mutableStateOf<Playlist?>(null) }
    val context = LocalContext.current
    LaunchedEffect(id) { vm.openPlaylist(id); vm.refresh() }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        ScreenHeader(R.string.playlists, onBack)
        playlist?.takeIf { it.id == id }?.let { current ->
            TrackArtwork(current.coverPath, Modifier.size(140.dp))
            Text(current.name, style = MaterialTheme.typography.headlineSmall)
            if (current.description.isNotBlank()) Text(current.description)
            Text(pluralStringResource(R.plurals.track_count, current.trackCount, current.trackCount))
            Row {
                TextButton(onClick = { delete = true }) { Text(stringResource(R.string.delete_playlist)) }
                TextButton(onClick = { chooseMerge = true }) { Text(stringResource(R.string.merge_playlist)) }
            }
            LazyColumn { items(tracks, key = { it.id }) { track ->
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    TrackArtwork(track.artworkUrl, Modifier.size(56.dp))
                    Column(Modifier.weight(1f).combinedClickable(onClick = { onTrack(track.id) }, onLongClick = { removeTrack = track }).padding(start = 12.dp)) { Text(track.name); Text(track.artist, style = MaterialTheme.typography.bodySmall); Text(track.formattedDuration) }
                    TextButton(onClick = { removeTrack = track }) { Text(stringResource(R.string.remove_track)) }
                }
            } }
        }
    }
    if (delete) ConfirmDialog(R.string.delete_playlist_confirmation, { vm.deletePlaylist(id, onBack); delete = false }, { delete = false })
    removeTrack?.let { track -> ConfirmDialog(R.string.remove_track_confirmation, { vm.removeTrack(id, track.id); removeTrack = null }, { removeTrack = null }) }
    if (chooseMerge) AlertDialog(onDismissRequest = { chooseMerge = false }, title = { Text(stringResource(R.string.choose_merge_target)) },
        text = { Column { val options = playlists.filter { it.id != id }; if (options.isEmpty()) Text(stringResource(R.string.no_merge_targets)); options.forEach { target ->
            Text(target.name, modifier = Modifier.fillMaxWidth().clickable { chooseMerge = false; mergeTarget = target }.padding(vertical = 12.dp))
        } } }, confirmButton = { TextButton(onClick = { chooseMerge = false }) { Text(stringResource(R.string.cancel)) } })
    mergeTarget?.let { target -> ConfirmDialog(R.string.merge_confirmation, { val sourceName = playlist?.name.orEmpty(); vm.merge(id, target.id) { Toast.makeText(context, context.getString(R.string.merged_playlists, sourceName, target.name), Toast.LENGTH_LONG).show(); onBack() }; mergeTarget = null }, { mergeTarget = null }) }
}

@Composable
private fun ConfirmDialog(message: Int, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, text = { Text(stringResource(message)) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(R.string.confirm)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } })
}
