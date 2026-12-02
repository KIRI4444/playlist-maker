package ru.playlistmaker.library

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import android.content.Context
import ru.playlistmaker.domain.Track
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class LibraryDatabaseTest {
    private lateinit var context: Context
    private lateinit var name: String
    private lateinit var db: LibraryDatabase
    private val first = Track(1, "First", "Artist", 1000, null, null)
    private val second = Track(2, "Second", "Artist", 2000, null, null)

    @Before fun setup() {
        context = ApplicationProvider.getApplicationContext()
        name = "test-${UUID.randomUUID()}.db"
        db = LibraryDatabase(context, name)
    }
    @After fun cleanup() { db.close(); context.deleteDatabase(name) }

    @Test fun mergeRemovesSourceWithoutDuplicatingTracksAndKeepsFavorites() {
        val source = db.createPlaylist("Source", "")
        val target = db.createPlaylist("Target", "")
        assertTrue(db.addToPlaylist(source, first))
        assertTrue(db.addToPlaylist(source, second))
        assertTrue(db.addToPlaylist(target, first))
        assertFalse(db.addToPlaylist(target, first))
        assertTrue(db.toggleFavorite(first))
        db.mergePlaylists(source, target)
        assertNull(db.playlist(source))
        assertEquals(setOf(1L, 2L), db.playlistTracks(target).map { it.id }.toSet())
        assertEquals(2, db.playlistTracks(target).size)
        assertTrue(db.isFavorite(first.id))
    }

    @Test fun removalOnlyUnlinksTheSelectedTrackAndPlaylist() {
        val source = db.createPlaylist("Source", "")
        val target = db.createPlaylist("Target", "")
        db.addToPlaylist(source, first); db.addToPlaylist(target, first)
        db.removeTrack(source, first.id)
        assertTrue(db.playlistTracks(source).isEmpty())
        assertEquals(1, db.playlistTracks(target).size)
        db.deletePlaylist(source)
        assertNull(db.playlist(source))
        assertNotNull(db.track(first.id))
        assertEquals(1, db.playlistTracks(target).size)
    }

    @Test fun refreshOfTrackMetadataDoesNotEraseFavorite() {
        assertTrue(db.toggleFavorite(first))
        db.storeTrack(first.copy(name = "Updated"))
        assertEquals("Updated", db.track(first.id)?.name)
        assertTrue(db.isFavorite(first.id))
    }
}
