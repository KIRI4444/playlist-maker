package ru.playlistmaker.domain

import java.util.Locale

data class Track(
    val id: Long,
    val name: String,
    val artist: String,
    val durationMillis: Long,
    val artworkUrl: String?,
    val previewUrl: String?,
    val isFavorite: Boolean = false
) {
    val formattedDuration: String
        get() { val seconds = durationMillis.coerceAtLeast(0) / 1000; return String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60) }
}

interface TracksRepository {
    suspend fun searchTracks(query: String): List<Track>
}
