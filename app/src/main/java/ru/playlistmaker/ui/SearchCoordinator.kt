package ru.playlistmaker.ui

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.playlistmaker.domain.Track
import ru.playlistmaker.domain.TracksRepository

sealed interface SearchState {
    data object Initial : SearchState
    data object Searching : SearchState
    data class Success(val tracks: List<Track>) : SearchState
    data class Fail(val error: Throwable) : SearchState
}

class SearchCoordinator(private val repository: TracksRepository, private val scope: CoroutineScope, private val debounceMillis: Long = 400) {
    private val mutableState = MutableStateFlow<SearchState>(SearchState.Initial)
    val state = mutableState.asStateFlow()
    private var searchJob: Job? = null
    private var lastQuery = ""

    fun onQueryChanged(query: String) = schedule(query, debounceMillis)
    fun search(query: String) = schedule(query, 0)
    private fun schedule(query: String, delayMillis: Long) {
        val cleaned = query.trim()
        searchJob?.cancel()
        if (cleaned.isEmpty()) { mutableState.value = SearchState.Initial; return }
        lastQuery = cleaned
        searchJob = scope.launch {
            if (delayMillis > 0) delay(delayMillis)
            mutableState.value = SearchState.Searching
            try { mutableState.value = SearchState.Success(repository.searchTracks(cleaned)) }
            catch (error: CancellationException) { throw error }
            catch (error: Exception) { mutableState.value = SearchState.Fail(error) }
        }
    }
    fun clear() { searchJob?.cancel(); mutableState.value = SearchState.Initial }
    fun retry() { search(lastQuery) }
}
