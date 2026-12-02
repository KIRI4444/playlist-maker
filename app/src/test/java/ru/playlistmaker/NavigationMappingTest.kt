package ru.playlistmaker

import org.junit.Assert.assertEquals
import org.junit.Test

class NavigationMappingTest {
    @Test
    fun eachMenuItemOpensItsOwnScreen() {
        assertEquals(PlaylistScreen.SEARCH, MainDestination.SEARCH.screen())
        assertEquals(PlaylistScreen.PLAYLISTS, MainDestination.PLAYLISTS.screen())
        assertEquals(PlaylistScreen.FAVORITES, MainDestination.FAVORITES.screen())
        assertEquals(PlaylistScreen.SETTINGS, MainDestination.SETTINGS.screen())
    }
}
