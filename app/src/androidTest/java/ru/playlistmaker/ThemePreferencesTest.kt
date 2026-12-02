package ru.playlistmaker

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import ru.playlistmaker.ui.theme.ThemePreferences

@RunWith(AndroidJUnit4::class)
class ThemePreferencesTest {
    @Test fun chosenThemePersistsAcrossInstances() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val preferences = ThemePreferences(context)
        preferences.setDark(true)
        assertTrue(ThemePreferences(context).dark.first())
        preferences.setDark(false)
        assertFalse(ThemePreferences(context).dark.first())
    }
}
