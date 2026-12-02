package ru.playlistmaker

enum class PlaylistScreen { HOME, SEARCH, PLAYLISTS, FAVORITES, SETTINGS }

fun MainDestination.screen(): PlaylistScreen = when (this) {
    MainDestination.SEARCH -> PlaylistScreen.SEARCH
    MainDestination.PLAYLISTS -> PlaylistScreen.PLAYLISTS
    MainDestination.FAVORITES -> PlaylistScreen.FAVORITES
    MainDestination.SETTINGS -> PlaylistScreen.SETTINGS
}
