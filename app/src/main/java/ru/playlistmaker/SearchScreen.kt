package ru.playlistmaker

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import ru.playlistmaker.domain.Track
import ru.playlistmaker.ui.SearchState
import ru.playlistmaker.ui.SearchViewModel
import ru.playlistmaker.library.LibraryViewModel
import ru.playlistmaker.ui.theme.FigmaIcon
import ru.playlistmaker.ui.theme.LocalPlaylistDark
import ru.playlistmaker.ui.theme.PlaylistBlack
import ru.playlistmaker.ui.theme.PlaylistGray
import ru.playlistmaker.ui.theme.PlaylistLightGray

@Composable
fun SearchScreen(viewModel: SearchViewModel, library: LibraryViewModel, onBack: () -> Unit, onTrack: (Track) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val state by viewModel.state.collectAsState()
    val history by library.history.collectAsState()
    val dark = LocalPlaylistDark.current
    val findLabel = stringResource(R.string.find)
    val clearLabel = stringResource(R.string.clear_search)
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(R.string.search, onBack)
        Row(Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 16.dp, vertical = 8.dp)
            .background(if (dark) Color.White else PlaylistLightGray, RoundedCornerShape(8.dp)), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(width = 36.dp, height = 36.dp).clickable { viewModel.search(query) }
                .semantics { contentDescription = findLabel }, contentAlignment = Alignment.Center) {
                FigmaIcon(if (dark) "search_field_dark" else "search_field", Modifier.size(16.dp))
            }
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) Text(stringResource(R.string.search), color = PlaylistGray, fontSize = 16.sp)
                BasicTextField(value = query, onValueChange = { query = it; viewModel.onQueryChanged(it) }, modifier = Modifier.fillMaxWidth(),
                    singleLine = true, textStyle = TextStyle(color = PlaylistBlack, fontSize = 16.sp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search), keyboardActions = KeyboardActions(onSearch = { viewModel.search(query) }))
            }
            if (query.isNotEmpty()) Box(Modifier.size(width = 40.dp, height = 36.dp).clickable { query = ""; viewModel.clear() }
                .semantics { contentDescription = clearLabel }, contentAlignment = Alignment.Center) {
                FigmaIcon(if (dark) "clear_dark" else "clear", Modifier.size(16.dp))
            }
        }
        when (val current = state) {
            SearchState.Initial -> if (history.isNotEmpty()) {
                Text(stringResource(R.string.search_history), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                LazyColumn(Modifier.weight(1f, fill = false)) { items(history, key = { it.id }) { track -> TrackRow(track) { onTrack(track) } } }
                TextButton(onClick = { library.clearHistory() }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text(stringResource(R.string.clear_history)) }
            }
            SearchState.Searching -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            is SearchState.Fail -> SearchMessage(isError = true) { viewModel.retry() }
            is SearchState.Success -> if (current.tracks.isEmpty()) SearchMessage(isError = false) {} else {
                LazyColumn { items(current.tracks, key = { it.id }) { track -> TrackRow(track) { onTrack(track) } } }
            }
        }
    }
}

@Composable
private fun SearchMessage(isError: Boolean, onRetry: () -> Unit) {
    val dark = LocalPlaylistDark.current
    Column(Modifier.fillMaxWidth().padding(top = 102.dp, start = 24.dp, end = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        if (isError) FigmaIcon(if (dark) "internet_error_dark" else "internet_error", Modifier.size(120.dp)) else EmptySearchIllustration()
        Spacer(Modifier.height(16.dp))
        Text(stringResource(if (isError) R.string.search_error else R.string.nothing_found), textAlign = TextAlign.Center,
            fontSize = 19.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onBackground)
        if (isError) { Spacer(Modifier.height(16.dp)); Button(onClick = onRetry) { Text(stringResource(R.string.retry)) } }
    }
}

@Composable
fun EmptySearchIllustration(modifier: Modifier = Modifier) {
    val dark = LocalPlaylistDark.current
    Box(modifier.size(120.dp)) {
        FigmaIcon(if (dark) "empty_base_dark" else "empty_base", Modifier.offset(9.dp, 3.dp).size(102.dp, 94.dp))
        FigmaIcon("empty_face", Modifier.offset(37.dp, 28.dp).size(69.dp))
        FigmaIcon("empty_expression", Modifier.offset(37.dp, 28.dp).size(69.dp))
        FigmaIcon(if (dark) "empty_end_dark" else "empty_end", Modifier.offset(80.dp, 6.dp).size(31.dp, 110.dp))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TrackRow(track: Track, onLongClick: (() -> Unit)? = null, onClick: () -> Unit) {
    val dark = LocalPlaylistDark.current
    Row(Modifier.fillMaxWidth().height(61.dp).combinedClickable(onClick = onClick, onLongClick = onLongClick).padding(start = 13.dp, end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        TrackArtwork(track.artworkUrl, Modifier.size(45.dp))
        Column(Modifier.weight(1f).padding(start = 8.dp)) {
            Text(track.name, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onBackground)
            Text("${track.artist} • ${track.formattedDuration}", color = PlaylistGray, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        FigmaIcon(if (dark) "forward_dark" else "forward", Modifier.size(24.dp))
    }
}

@Composable
fun TrackArtwork(url: String?, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var bitmap by remember(url) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(url) {
        bitmap = withContext(Dispatchers.IO) {
            try {
                if (url == null) null else if (url.startsWith("content://")) { context.contentResolver.openInputStream(android.net.Uri.parse(url))?.use { BitmapFactory.decodeStream(it)?.asImageBitmap() } } else if (url.startsWith("/")) { BitmapFactory.decodeFile(url)?.asImageBitmap() } else if (url.startsWith("https://")) {
                    val connection = URL(url).openConnection() as HttpURLConnection
                    try { connection.connectTimeout = 5000; connection.readTimeout = 5000; connection.inputStream.use { BitmapFactory.decodeStream(it)?.asImageBitmap() } }
                    finally { connection.disconnect() }
                } else null
            } catch (_: Exception) { null }
        }
    }
    Box(modifier, contentAlignment = Alignment.Center) {
        val image = bitmap
        if (image != null) Image(image, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else Image(painterResource(R.drawable.track_placeholder), contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    }
}
