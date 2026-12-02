package ru.playlistmaker.domain

data class Track(
    val id: Long,
    val name: String,
    val artist: String,
    val durationMillis: Long,
    val artworkUrl: String?,
    val previewUrl: String?
)

interface TracksRepository {
    suspend fun searchTracks(query: String): List<Track>
}
