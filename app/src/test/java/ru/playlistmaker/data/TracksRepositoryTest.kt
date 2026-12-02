package ru.playlistmaker.data

import kotlinx.coroutines.runBlocking
import ru.playlistmaker.domain.NetworkClient
import ru.playlistmaker.domain.NetworkTrack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class TracksRepositoryTest {
    @Test
    fun searchForwardsQueryAndDropsIncompleteResults() = runBlocking {
        var received = ""
        val client = object : NetworkClient {
            override suspend fun search(term: String): List<NetworkTrack> {
                received = term
                return listOf(
                    NetworkTrack(1, "Track", "Artist", 12000, null, null),
                    NetworkTrack(1, "Duplicate", "Artist", 12000, null, null),
                    NetworkTrack(null, "Missing id", "Artist", null, null, null)
                )
            }
        }
        val tracks = TracksRepositoryImpl(client).searchTracks("Muse")
        assertEquals("Muse", received)
        assertEquals(listOf("Track"), tracks.map { it.name })
    }

    @Test
    fun networkFailureIsPropagated() {
        val client = object : NetworkClient {
            override suspend fun search(term: String): List<NetworkTrack> {
                throw IllegalStateException("offline")
            }
        }
        assertThrows(IllegalStateException::class.java) {
            runBlocking { TracksRepositoryImpl(client).searchTracks("Muse") }
        }
    }
}
