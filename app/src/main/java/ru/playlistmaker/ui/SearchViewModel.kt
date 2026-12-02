package ru.playlistmaker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ru.playlistmaker.domain.Track
import ru.playlistmaker.domain.TracksRepository

class SearchViewModel(repository: TracksRepository) : ViewModel() {
    private val coordinator = SearchCoordinator(repository, viewModelScope)
    val state = coordinator.state
    var selectedTrack: Track? = null
        private set
    fun onQueryChanged(query: String) = coordinator.onQueryChanged(query)
    fun search(query: String) = coordinator.search(query)
    fun clear() = coordinator.clear()
    fun retry() = coordinator.retry()
    fun select(track: Track) { selectedTrack = track }
}
