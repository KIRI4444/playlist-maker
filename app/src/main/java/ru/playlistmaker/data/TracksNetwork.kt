package ru.playlistmaker.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.http.GET
import retrofit2.http.Query
import ru.playlistmaker.domain.Track
import ru.playlistmaker.domain.TracksRepository

interface NetworkClient {
    @GET("search")
    suspend fun search(@Query("term") term: String, @Query("entity") entity: String = "song"): SearchResponse
}

data class SearchResponse(val results: List<TrackDto> = emptyList())
data class TrackDto(
    val trackId: Long?,
    val trackName: String?,
    val artistName: String?,
    val trackTimeMillis: Long?,
    val artworkUrl100: String?,
    val previewUrl: String?
)

fun TrackDto.toTrackOrNull(): Track? {
    val id = trackId ?: return null
    val title = trackName?.takeIf { it.isNotBlank() } ?: return null
    return Track(id, title, artistName.orEmpty(), trackTimeMillis ?: 0L, artworkUrl100, previewUrl)
}

class TracksRepositoryImpl(private val client: NetworkClient) : TracksRepository {
    override suspend fun searchTracks(query: String): List<Track> = withContext(Dispatchers.IO) {
        client.search(query).results.mapNotNull { it.toTrackOrNull() }.distinctBy { it.id }
    }
}
