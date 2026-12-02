package ru.playlistmaker

enum class PlaylistScreen { HOME, SEARCH, PLAYLISTS, FAVORITES, SETTINGS, TRACK, NEW_PLAYLIST, PLAYLIST }

fun MainDestination.screen(): PlaylistScreen = when (this) {
    MainDestination.SEARCH -> PlaylistScreen.SEARCH
    MainDestination.PLAYLISTS -> PlaylistScreen.PLAYLISTS
    MainDestination.FAVORITES -> PlaylistScreen.FAVORITES
    MainDestination.SETTINGS -> PlaylistScreen.SETTINGS
}
