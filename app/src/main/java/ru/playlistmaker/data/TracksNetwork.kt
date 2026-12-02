package ru.playlistmaker.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.http.GET
import retrofit2.http.Query
import ru.playlistmaker.domain.NetworkClient
import ru.playlistmaker.domain.NetworkTrack
import ru.playlistmaker.domain.Track
import ru.playlistmaker.domain.TracksRepository

interface ITunesService {
    @GET("search")
    suspend fun search(@Query("term") term: String, @Query("entity") entity: String = "song"): SearchResponse
}

data class SearchResponse(val results: List<TrackDto> = emptyList())
data class TrackDto(val trackId: Long?, val trackName: String?, val artistName: String?, val trackTimeMillis: Long?, val artworkUrl100: String?, val previewUrl: String?)

class ITunesNetworkClient(private val service: ITunesService) : NetworkClient {
    override suspend fun search(term: String): List<NetworkTrack> = service.search(term).results.map {
        NetworkTrack(it.trackId, it.trackName, it.artistName, it.trackTimeMillis, it.artworkUrl100, it.previewUrl)
    }
}

fun NetworkTrack.toTrackOrNull(): Track? {
    val trackId = id ?: return null
    val name = title?.takeIf { it.isNotBlank() } ?: return null
    return Track(trackId, name, artist.orEmpty(), durationMillis ?: 0L, artworkUrl, previewUrl)
}
fun TrackDto.toTrackOrNull(): Track? = NetworkTrack(trackId, trackName, artistName, trackTimeMillis, artworkUrl100, previewUrl).toTrackOrNull()

class TracksRepositoryImpl(private val client: NetworkClient) : TracksRepository {
    override suspend fun searchTracks(query: String): List<Track> = withContext(Dispatchers.IO) {
        client.search(query).mapNotNull { it.toTrackOrNull() }.distinctBy { it.id }
    }
}
