package ru.playlistmaker.ui

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.playlistmaker.domain.Track
import ru.playlistmaker.domain.TracksRepository

class SearchCoordinatorTest {
    private val result = Track(1, "Track", "Artist", 1000, null, null)

    @Test
    fun newerQueryCancelsOldRequestAndClearResetsState() = runBlocking {
        val started = CompletableDeferred<Unit>()
        val repo = object : TracksRepository {
            override suspend fun searchTracks(query: String): List<Track> {
                if (query == "old") { started.complete(Unit); CompletableDeferred<Unit>().await() }
                return listOf(result.copy(name = query))
            }
        }
        val coordinator = SearchCoordinator(repo, this, 0)
        coordinator.search("old")
        started.await()
        assertEquals(SearchState.Searching, coordinator.state.value)
        coordinator.onQueryChanged(" new ")
        yield()
        assertEquals("new", (coordinator.state.value as SearchState.Success).tracks.single().name)
        coordinator.clear()
        assertEquals(SearchState.Initial, coordinator.state.value)
    }

    @Test
    fun failedQueryCanBeRetried() = runBlocking {
        var calls = 0
        val repo = object : TracksRepository {
            override suspend fun searchTracks(query: String): List<Track> {
                calls++
                if (calls == 1) error("offline")
                return listOf(result)
            }
        }
        val coordinator = SearchCoordinator(repo, this, 0)
        coordinator.search("Muse")
        yield()
        assertTrue(coordinator.state.value is SearchState.Fail)
        coordinator.retry()
        yield()
        assertTrue(coordinator.state.value is SearchState.Success)
        assertEquals(2, calls)
    }
}
