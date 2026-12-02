package ru.playlistmaker

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.runBlocking
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import ru.playlistmaker.domain.Track
import ru.playlistmaker.domain.TracksRepository
import ru.playlistmaker.library.LibraryDatabase
import ru.playlistmaker.library.LibraryViewModel
import ru.playlistmaker.library.LibraryRepository
import ru.playlistmaker.library.SearchHistory
import ru.playlistmaker.ui.SearchViewModel
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class StudentFlowTest {
    @get:Rule val compose = createComposeRule()
    private lateinit var context: Context
    private lateinit var db: LibraryDatabase
    private lateinit var dbName: String
    private val item = Track(98765, "Sample Song", "Sample Artist", 125000, null, null)
    private lateinit var vm: LibraryViewModel
    private fun text(id: Int) = context.getString(id)
    private fun waitFor(label: String) = compose.waitUntil(10000) { compose.onAllNodesWithText(label).fetchSemanticsNodes().isNotEmpty() }
    @Before fun setup() {
        context = ApplicationProvider.getApplicationContext()
        dbName = "ui-${UUID.randomUUID()}.db"
        db = LibraryDatabase(context, dbName)
        vm = LibraryViewModel(LibraryRepository(db), SearchHistory(context), context)
        val repo = object : TracksRepository {
            override suspend fun searchTracks(query: String): List<Track> = when (query) {
                "emptyquery" -> emptyList()
                "errorquery" -> throw IllegalStateException("offline")
                else -> listOf(item)
            }
        }
        compose.setContent { MaterialTheme { PlaylistHost(rememberNavController(), SearchViewModel(repo), vm) } }
    }
    @After fun cleanup() { runBlocking { vm.viewModelScope.coroutineContext[Job]?.cancelAndJoin() }; db.close(); context.deleteDatabase(dbName) }

    @Test fun playlistTrackAndFavoriteFlow() {
        compose.onNodeWithText(text(R.string.playlists)).performClick()
        compose.onNodeWithContentDescription(text(R.string.new_playlist)).performClick()
        compose.onNodeWithText(text(R.string.playlist_name)).performTextInput("My Playlist")
        compose.onNodeWithText(text(R.string.playlist_description)).performTextInput("A description")
        compose.onNodeWithText(text(R.string.create)).performClick()
        waitFor("My Playlist")
        compose.onNodeWithText("My Playlist").performClick()
        waitFor("A description")
        compose.onNodeWithContentDescription(text(R.string.back)).performClick()
        compose.onNodeWithContentDescription(text(R.string.back)).performClick()
        compose.onNodeWithText(text(R.string.search)).performClick()
        compose.onNode(hasSetTextAction()).performTextInput("query")
        waitFor("Sample Song")
        compose.onNodeWithText("Sample Song").performClick()
        waitFor("Sample Artist")
        compose.waitUntil(10000) { compose.onAllNodesWithContentDescription(text(R.string.add_to_favorites)).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription(text(R.string.add_to_favorites)).performClick()
        compose.onNodeWithContentDescription(text(R.string.remove_from_favorites)).assertExists()
        compose.onNodeWithContentDescription(text(R.string.add_to_playlist)).performClick()
        waitFor("My Playlist")
        compose.onNodeWithText("My Playlist").performClick()
        compose.onNodeWithContentDescription(text(R.string.back)).performClick()
        compose.onNodeWithContentDescription(text(R.string.back)).performClick()
        compose.onNodeWithText(text(R.string.playlists)).performClick()
        waitFor("My Playlist")
        compose.onNodeWithText("My Playlist").performClick()
        waitFor("Sample Song")
        compose.onNodeWithText("Sample Song").performTouchInput { longClick() }
        compose.onNodeWithText(text(R.string.remove_track_confirmation)).assertExists()
        compose.onNodeWithText(text(R.string.confirm)).performClick()
        compose.waitUntil(10000) { compose.onAllNodesWithText("Sample Song").fetchSemanticsNodes().isEmpty() }
        compose.onNodeWithText("A description").assertExists()
        assertTrue(runBlocking { withContext(Dispatchers.IO) { db.playlistTracks(db.playlists().single().id).isEmpty() } })
        compose.onNodeWithContentDescription(text(R.string.back)).performClick()
        compose.onNodeWithContentDescription(text(R.string.back)).performClick()
        compose.onNodeWithText(text(R.string.favorites)).performClick()
        waitFor("Sample Song")
        compose.onNodeWithText("Sample Song").performClick()
        waitFor("Sample Artist")
        compose.waitUntil(10000) { compose.onAllNodesWithContentDescription(text(R.string.remove_from_favorites)).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription(text(R.string.remove_from_favorites)).assertExists()
        compose.onNodeWithContentDescription(text(R.string.back)).performClick()
        waitFor("Sample Song")
        compose.onNodeWithText("Sample Song").performTouchInput { longClick() }
        compose.onNodeWithText(text(R.string.confirm)).performClick()
        waitFor(text(R.string.no_favorites))
        assertFalse(runBlocking { withContext(Dispatchers.IO) { db.isFavorite(item.id) } })
    }
    @Test fun mergingAndDeletingPlaylistsRequireConfirmation() {
        runBlocking { withContext(Dispatchers.IO) {
            val source = db.createPlaylist("Source playlist", "", null)
            val target = db.createPlaylist("Target playlist", "", null)
            db.addToPlaylist(source, item)
            db.addToPlaylist(target, item)
        } }
        compose.onNodeWithText(text(R.string.playlists)).performClick()
        waitFor("Source playlist")
        compose.onNodeWithText("Source playlist").performTouchInput { longClick() }
        compose.onAllNodesWithText("Target playlist").onLast().performClick()
        compose.onNodeWithText(text(R.string.merge_confirmation)).assertExists()
        compose.onNodeWithText(text(R.string.cancel)).performClick()
        compose.onNodeWithText("Source playlist").assertExists()
        compose.onNodeWithText("Source playlist").performTouchInput { longClick() }
        compose.onAllNodesWithText("Target playlist").onLast().performClick()
        compose.onNodeWithText(text(R.string.confirm)).performClick()
        compose.waitUntil(10000) { compose.onAllNodesWithText("Source playlist").fetchSemanticsNodes().isEmpty() }
        assertTrue(runBlocking { withContext(Dispatchers.IO) {
            val playlists = db.playlists()
            playlists.size == 1 && db.playlistTracks(playlists.single().id).map { it.id } == listOf(item.id)
        } })
        compose.onNodeWithText("Target playlist").performTouchInput { longClick() }
        compose.onNodeWithText(text(R.string.delete_playlist)).performClick()
        compose.onNodeWithText(text(R.string.delete_playlist_confirmation)).assertExists()
        compose.onNodeWithText(text(R.string.confirm)).performClick()
        waitFor(text(R.string.no_playlists))
        assertTrue(runBlocking { withContext(Dispatchers.IO) { db.playlists().isEmpty() } })
    }
    @Test fun emptyAndErrorSearchStatesAreReachable() {
        compose.onNodeWithText(text(R.string.search)).performClick()
        compose.onNode(hasSetTextAction()).performTextInput("emptyquery")
        waitFor(text(R.string.nothing_found))
        compose.onNode(hasSetTextAction()).performTextClearance()
        compose.onNode(hasSetTextAction()).performTextInput("errorquery")
        waitFor(text(R.string.search_error))
        compose.onNodeWithText(text(R.string.retry)).performClick()
        waitFor(text(R.string.search_error))
    }
}
