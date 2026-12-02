package ru.playlistmaker.library

import android.widget.Toast
import android.content.Intent
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import ru.playlistmaker.EmptySearchIllustration
import ru.playlistmaker.TrackRow
import ru.playlistmaker.ui.theme.FigmaIcon
import ru.playlistmaker.ui.theme.PlaylistGray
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
    val newLabel = stringResource(R.string.new_playlist)
    Scaffold(contentWindowInsets = WindowInsets(0), floatingActionButton = {
        Box(Modifier.size(51.dp).background(Color(0x40000000), CircleShape).clickable(onClick = onCreate).semantics { contentDescription = newLabel }, contentAlignment = Alignment.Center) {
            FigmaIcon("plus", Modifier.size(24.dp))
        }
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            ScreenHeader(R.string.playlists, onBack)
            if (playlists.isEmpty()) Text(stringResource(R.string.no_playlists))
            LazyColumn { items(playlists, key = { it.id }) { playlist ->
                Row(Modifier.fillMaxWidth().height(61.dp).combinedClickable(onClick = { onOpen(playlist.id) }, onLongClick = { source = playlist }).padding(horizontal = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                    PlaylistCover(playlist.coverPath, Modifier.size(45.dp))
                    Column(Modifier.weight(1f).padding(start = 8.dp)) {
                        Text(playlist.name, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(pluralStringResource(R.plurals.track_count, playlist.trackCount, playlist.trackCount), color = PlaylistGray, fontSize = 11.sp)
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
    val coverLabel = stringResource(R.string.choose_cover)
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) coverUri = result.data?.data?.toString()
    }
    val selectCover = { picker.launch(Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI).setType("image/*")) }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(R.string.new_playlist, onBack)
        Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 8.dp).aspectRatio(1f).clickable(onClick = selectCover).semantics { contentDescription = coverLabel }, contentAlignment = Alignment.Center) {
                if (coverUri == null) FigmaIcon("add_photo", Modifier.size(100.dp))
                else TrackArtwork(coverUri, Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp)))
            }
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(stringResource(R.string.playlist_name)) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text(stringResource(R.string.playlist_description)) }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(28.dp))
            Button(onClick = { vm.create(name, description, coverUri, onBack) { Toast.makeText(context, saveError, Toast.LENGTH_LONG).show() } }, enabled = name.isNotBlank(), modifier = Modifier.fillMaxWidth().height(48.dp)) { Text(stringResource(R.string.create)) }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FavoritesScreen(vm: LibraryViewModel, onBack: () -> Unit, onTrack: (Long) -> Unit) {
    val tracks by vm.favorites.collectAsState()
    var remove by remember { mutableStateOf<Track?>(null) }
    LaunchedEffect(Unit) { vm.refresh() }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(R.string.favorites, onBack)
        if (tracks.isEmpty()) {
            Column(Modifier.fillMaxWidth().padding(top = 154.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                EmptySearchIllustration()
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.no_favorites), fontSize = 19.sp, fontWeight = FontWeight.Medium)
            }
        } else LazyColumn { items(tracks, key = { it.id }) { track ->
            TrackRow(track, onLongClick = { remove = track }) { onTrack(track.id) }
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
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(R.string.playlists, onBack, showTitle = false)
        playlist?.takeIf { it.id == id }?.let { current ->
            PlaylistCover(current.coverPath, Modifier.fillMaxWidth().padding(horizontal = 24.dp).aspectRatio(1f).clip(RoundedCornerShape(8.dp)))
            Spacer(Modifier.height(16.dp))
            Text(current.name, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(horizontal = 16.dp))
            if (current.description.isNotBlank()) Text(current.description, modifier = Modifier.padding(horizontal = 16.dp))
            Text(pluralStringResource(R.plurals.track_count, current.trackCount, current.trackCount), modifier = Modifier.padding(horizontal = 16.dp))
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
    AlertDialog(onDismissRequest = onDismiss, shape = RoundedCornerShape(4.dp), text = { Text(stringResource(message)) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(R.string.confirm)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } })
}

@Composable
private fun PlaylistCover(path: String?, modifier: Modifier = Modifier) {
    if (path == null) Box(modifier, contentAlignment = Alignment.Center) { FigmaIcon("add_photo", Modifier.sizeIn(maxWidth = 100.dp, maxHeight = 100.dp).fillMaxSize()) }
    else TrackArtwork(path, modifier)
}
