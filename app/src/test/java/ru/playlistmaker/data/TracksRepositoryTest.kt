package ru.playlistmaker.data

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class TracksRepositoryTest {
    @Test
    fun searchForwardsQueryAndDropsIncompleteResults() = runBlocking {
        var received = ""
        val client = object : NetworkClient {
            override suspend fun search(term: String, entity: String): SearchResponse {
                received = term
                assertEquals("song", entity)
                return SearchResponse(listOf(
                    TrackDto(1, "Track", "Artist", 12000, null, null),
                    TrackDto(1, "Duplicate", "Artist", 12000, null, null),
                    TrackDto(null, "Missing id", "Artist", null, null, null)
                ))
            }
        }
        val tracks = TracksRepositoryImpl(client).searchTracks("Muse")
        assertEquals("Muse", received)
        assertEquals(listOf("Track"), tracks.map { it.name })
    }

    @Test
    fun networkFailureIsPropagated() {
        val client = object : NetworkClient {
            override suspend fun search(term: String, entity: String): SearchResponse {
                throw IllegalStateException("offline")
            }
        }
        assertThrows(IllegalStateException::class.java) {
            runBlocking { TracksRepositoryImpl(client).searchTracks("Muse") }
        }
    }
}
