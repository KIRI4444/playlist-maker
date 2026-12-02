package ru.playlistmaker

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.playlistmaker.domain.Track

@Composable
fun TrackDetailsScreen(track: Track?, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        ScreenHeader(R.string.track_details, onBack)
        if (track != null) {
            TrackArtwork(track.artworkUrl, Modifier.fillMaxWidth().height(240.dp))
            Spacer(Modifier.height(16.dp))
            Text(track.name, style = MaterialTheme.typography.headlineSmall)
            Text(track.artist, style = MaterialTheme.typography.bodyLarge)
            Text(formatDuration(track.durationMillis))
        }
    }
}
