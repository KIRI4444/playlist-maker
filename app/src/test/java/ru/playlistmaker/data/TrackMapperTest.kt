package ru.playlistmaker.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TrackMapperTest {
    @Test
    fun completeTrackMapsRequiredFieldsAndPreservesPreview() {
        val track = TrackDto(42, "Song", "Artist", 61000, "https://example.com/art.jpg", "https://example.com/preview").toTrackOrNull()!!
        assertEquals(42L, track.id)
        assertEquals("Song", track.name)
        assertEquals("Artist", track.artist)
        assertEquals(61000L, track.durationMillis)
        assertEquals("01:01", track.formattedDuration)
        assertEquals("https://example.com/preview", track.previewUrl)
    }

    @Test
    fun rejectsMissingIdentityOrNameAndHandlesMissingOptionalFields() {
        assertNull(TrackDto(null, "Song", null, null, null, null).toTrackOrNull())
        assertNull(TrackDto(1, " ", null, null, null, null).toTrackOrNull())
        val track = TrackDto(1, "Song", null, null, null, null).toTrackOrNull()!!
        assertEquals("", track.artist)
        assertEquals(0L, track.durationMillis)
    }
}
