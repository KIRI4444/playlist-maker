package ru.playlistmaker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.playlistmaker.domain.Track
import ru.playlistmaker.domain.TracksRepository

sealed interface SearchState {
    data object Initial : SearchState
    data object Searching : SearchState
    data class Success(val tracks: List<Track>) : SearchState
    data object Fail : SearchState
}

class SearchViewModel(private val repository: TracksRepository) : ViewModel() {
    private val mutableState = MutableStateFlow<SearchState>(SearchState.Initial)
    val state = mutableState.asStateFlow()
    private var searchJob: Job? = null
    private var lastQuery = ""
    var selectedTrack: Track? = null
        private set

    fun search(query: String) {
        val cleaned = query.trim()
        searchJob?.cancel()
        if (cleaned.isEmpty()) { mutableState.value = SearchState.Initial; return }
        lastQuery = cleaned
        searchJob = viewModelScope.launch {
            mutableState.value = SearchState.Searching
            try { mutableState.value = SearchState.Success(repository.searchTracks(cleaned)) }
            catch (error: CancellationException) { throw error }
            catch (_: Exception) { mutableState.value = SearchState.Fail }
        }
    }
    fun clear() { searchJob?.cancel(); mutableState.value = SearchState.Initial }
    fun retry() { search(lastQuery) }
    fun select(track: Track) { selectedTrack = track }
}
