package ru.playlistmaker.domain

data class Track(
    val id: Long,
    val name: String,
    val artist: String,
    val durationMillis: Long,
    val artworkUrl: String?,
    val previewUrl: String?,
    val isFavorite: Boolean = false
)

interface TracksRepository {
    suspend fun searchTracks(query: String): List<Track>
}
