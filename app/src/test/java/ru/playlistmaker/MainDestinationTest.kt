package ru.playlistmaker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MainDestinationTest {
    @Test
    fun menuContainsFourDistinctDestinationsWithDistinctLabels() {
        val destinations = MainDestination.entries
        assertEquals(4, destinations.size)
        assertEquals(setOf(MainDestination.SEARCH, MainDestination.PLAYLISTS, MainDestination.FAVORITES, MainDestination.SETTINGS), destinations.toSet())
        assertEquals(destinations.size, destinations.map { it.titleRes }.toSet().size)
        assertTrue(destinations.all { it.titleRes != 0 })
    }
}
