package ru.playlistmaker.library

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.UUID
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.playlistmaker.domain.Track

class LibraryViewModel(private val db: LibraryRepository, private val historyStore: SearchHistory, private val context: Context) : ViewModel() {
    private val mutablePlaylists = MutableStateFlow<List<Playlist>>(emptyList())
    val playlists = mutablePlaylists.asStateFlow()
    private val mutableFavorites = MutableStateFlow<List<Track>>(emptyList())
    val favorites = mutableFavorites.asStateFlow()
    private val mutableTracks = MutableStateFlow<List<Track>>(emptyList())
    val tracks = mutableTracks.asStateFlow()
    private val mutablePlaylist = MutableStateFlow<Playlist?>(null)
    val playlist = mutablePlaylist.asStateFlow()
    private val mutableTrack = MutableStateFlow<Track?>(null)
    val track = mutableTrack.asStateFlow()
    private val mutableFavorite = MutableStateFlow(false)
    val favorite = mutableFavorite.asStateFlow()
    private var playlistId: Long? = null
    private val mutableHistory = MutableStateFlow<List<Track>>(emptyList())
    val history = mutableHistory.asStateFlow()
    init { viewModelScope.launch { historyStore.ids.collect { ids ->
        mutableHistory.value = withContext(Dispatchers.IO) { ids.mapNotNull { db.track(it) } }
    } } }
    fun clearHistory() = viewModelScope.launch { historyStore.clear() }

    fun refresh() = viewModelScope.launch {
        val data = withContext(Dispatchers.IO) { db.playlists() to db.favorites() }
        mutablePlaylists.value = data.first
        mutableFavorites.value = data.second
        playlistId?.let { loadPlaylistNow(it) }
    }
    fun create(name: String, description: String, coverUri: String?, onCreated: () -> Unit, onError: () -> Unit) = viewModelScope.launch {
        if (name.isBlank()) return@launch
        try { withContext(Dispatchers.IO) {
            val coverPath = coverUri?.let { uri ->
                val file = File(context.filesDir, "playlist-cover-${UUID.randomUUID()}.jpg")
                try { context.contentResolver.openInputStream(Uri.parse(uri))!!.use { input -> file.outputStream().use { input.copyTo(it) } }; file.absolutePath }
                catch (error: Exception) { file.delete(); throw error }
            }
            db.createPlaylist(name, description, coverPath)
        }
        refresh(); onCreated()
        } catch (error: kotlinx.coroutines.CancellationException) { throw error } catch (_: Exception) { onError() }
    }
    fun saveAndOpen(track: Track, onReady: (Long) -> Unit) = viewModelScope.launch {
        withContext(Dispatchers.IO) { db.storeTrack(track); historyStore.add(track.id) }
        onReady(track.id)
    }
    fun loadTrack(id: Long) = viewModelScope.launch {
        mutableTrack.value = null
        val result = withContext(Dispatchers.IO) { db.track(id) to db.isFavorite(id) }
        mutableTrack.value = result.first
        mutableFavorite.value = result.second
    }
    private var favoriteUpdating = false
    fun toggleFavorite() {
        val selected = mutableTrack.value ?: return
        if (favoriteUpdating) return
        val previous = mutableFavorite.value
        mutableFavorite.value = !previous
        favoriteUpdating = true
        viewModelScope.launch {
            try { mutableFavorite.value = withContext(Dispatchers.IO) { db.toggleFavorite(selected) }; refresh() }
            catch (error: kotlinx.coroutines.CancellationException) { throw error }
            catch (error: Exception) { mutableFavorite.value = previous }
            finally { favoriteUpdating = false }
        }
    }
    fun removeFavorite(track: Track) = viewModelScope.launch {
        withContext(Dispatchers.IO) { db.removeFavorite(track.id) }
        refresh()
    }
    fun openPlaylist(id: Long) = viewModelScope.launch { playlistId = id; loadPlaylistNow(id) }
    private suspend fun loadPlaylistNow(id: Long) {
        val data = withContext(Dispatchers.IO) { db.playlist(id) to db.playlistTracks(id) }
        mutablePlaylist.value = data.first
        mutableTracks.value = data.second
    }
    fun addTrack(id: Long, onResult: (Boolean) -> Unit) = viewModelScope.launch {
        val selected = mutableTrack.value ?: return@launch
        val added = withContext(Dispatchers.IO) { db.addToPlaylist(id, selected) }
        refresh(); onResult(added)
    }
    fun removeTrack(id: Long, trackId: Long) = viewModelScope.launch {
        withContext(Dispatchers.IO) { db.removeTrack(id, trackId) }
        refresh()
    }
    fun deletePlaylist(id: Long, onDeleted: () -> Unit) = viewModelScope.launch {
        withContext(Dispatchers.IO) { db.deletePlaylist(id) }
        playlistId = null; refresh(); onDeleted()
    }
    fun merge(source: Long, target: Long, onMerged: () -> Unit) = viewModelScope.launch {
        withContext(Dispatchers.IO) { db.mergePlaylists(source, target) }
        playlistId = null; refresh(); onMerged()
    }
}
