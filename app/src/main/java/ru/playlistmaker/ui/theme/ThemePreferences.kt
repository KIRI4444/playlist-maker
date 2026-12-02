package ru.playlistmaker.ui.theme

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.themeDataStore by preferencesDataStore(name = "display_theme")
class ThemePreferences(private val context: Context) {
    private val key = booleanPreferencesKey("dark_theme")
    val dark = context.themeDataStore.data.map { it[key] ?: false }
    suspend fun setDark(value: Boolean) { context.themeDataStore.edit { it[key] = value } }
}
