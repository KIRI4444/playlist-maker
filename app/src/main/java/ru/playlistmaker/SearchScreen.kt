package ru.playlistmaker

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import ru.playlistmaker.domain.Track
import ru.playlistmaker.ui.SearchState
import ru.playlistmaker.ui.SearchViewModel
import ru.playlistmaker.library.LibraryViewModel

@Composable
fun SearchScreen(viewModel: SearchViewModel, library: LibraryViewModel, onBack: () -> Unit, onTrack: (Track) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val state by viewModel.state.collectAsState()
    val history by library.history.collectAsState()
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        ScreenHeader(R.string.search, onBack)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it; viewModel.onQueryChanged(it) },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            placeholder = { Text(stringResource(R.string.search)) },
            leadingIcon = {
                val searchLabel = stringResource(R.string.find)
                IconButton(onClick = { viewModel.search(query) }, modifier = Modifier.semantics { contentDescription = searchLabel }) {
                    Canvas(Modifier.size(20.dp)) {
                        val stroke = 2.dp.toPx()
                        drawCircle(Color.DarkGray, radius = size.minDimension * 0.32f, center = Offset(size.width * 0.4f, size.height * 0.4f), style = Stroke(stroke))
                        drawLine(Color.DarkGray, Offset(size.width * 0.63f, size.height * 0.63f), Offset(size.width * 0.9f, size.height * 0.9f), strokeWidth = stroke)
                    }
                }
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = ""; viewModel.clear() }) { Text("×", style = MaterialTheme.typography.headlineSmall) }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { viewModel.search(query) })
        )
        when (val current = state) {
            SearchState.Initial -> if (history.isNotEmpty()) {
                Text(stringResource(R.string.search_history), style = MaterialTheme.typography.titleMedium)
                LazyColumn(Modifier.weight(1f, fill = false)) { items(history, key = { it.id }) { track -> TrackRow(track) { onTrack(track) } } }
                TextButton(onClick = { library.clearHistory() }) { Text(stringResource(R.string.clear_history)) }
            }
            SearchState.Searching -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            is SearchState.Fail -> Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(R.string.search_error))
                Button(onClick = viewModel::retry) { Text(stringResource(R.string.retry)) }
            }
            is SearchState.Success -> if (current.tracks.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(stringResource(R.string.nothing_found)) }
            } else {
                LazyColumn { items(current.tracks, key = { it.id }) { track -> TrackRow(track) { onTrack(track) } } }
            }
        }
    }
}

@Composable
private fun TrackRow(track: Track, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        TrackArtwork(track.artworkUrl, Modifier.size(56.dp))
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(track.name, style = MaterialTheme.typography.bodyLarge)
            Text(track.artist, style = MaterialTheme.typography.bodySmall)
        }
        Text(track.formattedDuration)
    }
}

@Composable
fun TrackArtwork(url: String?, modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var bitmap by remember(url) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(url) {
        bitmap = withContext(Dispatchers.IO) {
            try {
                if (url == null) null else if (url.startsWith("content://")) { context.contentResolver.openInputStream(android.net.Uri.parse(url))?.use { BitmapFactory.decodeStream(it)?.asImageBitmap() } } else if (url.startsWith("/")) { BitmapFactory.decodeFile(url)?.asImageBitmap() } else if (url.startsWith("https://")) {
                    val connection = URL(url).openConnection() as HttpURLConnection
                    try {
                        connection.connectTimeout = 5000
                        connection.readTimeout = 5000
                        connection.inputStream.use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
                    } finally { connection.disconnect() }
                } else null
            } catch (_: Exception) { null }
        }
    }
    Box(modifier, contentAlignment = Alignment.Center) {
        val image = bitmap
        if (image != null) Image(image, contentDescription = null, modifier = Modifier.fillMaxSize())
        else Text("♫", style = MaterialTheme.typography.headlineMedium)
    }
}
