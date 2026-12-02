package ru.playlistmaker.library

import ru.playlistmaker.domain.Track

/** Repository boundary between screen state and the Room-backed library. */
class LibraryRepository(private val database: LibraryDatabase) {
    fun playlists() = database.playlists()
    fun playlist(id: Long) = database.playlist(id)
    fun track(id: Long) = database.track(id)
    fun isFavorite(id: Long) = database.isFavorite(id)
    fun favorites() = database.favorites()
    fun playlistTracks(id: Long) = database.playlistTracks(id)
    fun createPlaylist(name: String, description: String, coverPath: String?) = database.createPlaylist(name, description, coverPath)
    fun storeTrack(track: Track) = database.storeTrack(track)
    fun toggleFavorite(track: Track) = database.toggleFavorite(track)
    fun removeFavorite(id: Long) = database.removeFavorite(id)
    fun addToPlaylist(id: Long, track: Track) = database.addToPlaylist(id, track)
    fun removeTrack(id: Long, trackId: Long) = database.removeTrack(id, trackId)
    fun deletePlaylist(id: Long) = database.deletePlaylist(id)
    fun mergePlaylists(source: Long, target: Long) = database.mergePlaylists(source, target)
}
