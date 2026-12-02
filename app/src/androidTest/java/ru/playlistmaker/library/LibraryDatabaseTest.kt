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


    @Test fun migratesExistingSqliteLibraryWithoutLosingData() {
        db.close()
        context.deleteDatabase(name)
        context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null).use { old ->
            old.execSQL("CREATE TABLE tracks (id INTEGER PRIMARY KEY, name TEXT NOT NULL, artist TEXT NOT NULL, duration INTEGER NOT NULL, artwork TEXT, preview TEXT, favorite INTEGER NOT NULL DEFAULT 0)")
            old.execSQL("CREATE TABLE playlists (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, description TEXT NOT NULL)")
            old.execSQL("CREATE TABLE playlist_tracks (playlist_id INTEGER NOT NULL REFERENCES playlists(id) ON DELETE CASCADE, track_id INTEGER NOT NULL REFERENCES tracks(id) ON DELETE CASCADE, added INTEGER NOT NULL, PRIMARY KEY (playlist_id, track_id))")
            old.execSQL("INSERT INTO tracks VALUES (1,'First','Artist',1000,NULL,NULL,1)")
            old.execSQL("INSERT INTO playlists VALUES (1,'Saved','Description')")
            old.execSQL("INSERT INTO playlist_tracks VALUES (1,1,1)")
            old.version = 1
        }
        db = LibraryDatabase(context, name)
        assertEquals("Saved", db.playlist(1)?.name)
        assertEquals(listOf(1L), db.playlistTracks(1).map { it.id })
        assertTrue(db.isFavorite(1))
        db.storeTrack(first.copy(name = "Updated"))
        assertTrue(db.isFavorite(1))
    }


    @Test fun playlistCoverAndFavoriteSurviveReopeningDatabase() {
        val playlistId = db.createPlaylist("Cover", "Description", "/files/cover.jpg")
        db.toggleFavorite(first)
        db.close()
        db = LibraryDatabase(context, name)
        assertEquals("/files/cover.jpg", db.playlist(playlistId)?.coverPath)
        assertTrue(db.track(first.id)?.isFavorite == true)
        db.removeFavorite(first.id)
        assertFalse(db.isFavorite(first.id))
        assertTrue(db.favorites().isEmpty())
    }

    @Test fun refreshOfTrackMetadataDoesNotEraseFavorite() {
        assertTrue(db.toggleFavorite(first))
        db.storeTrack(first.copy(name = "Updated"))
        assertEquals("Updated", db.track(first.id)?.name)
        assertTrue(db.isFavorite(first.id))
    }
}
