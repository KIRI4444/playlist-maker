package ru.playlistmaker.library

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.searchHistory by preferencesDataStore(name = "search_history")
class SearchHistory(private val context: Context) {
    private val key = stringPreferencesKey("track_ids")
    val ids = context.searchHistory.data.map { preferences ->
        preferences[key].orEmpty().split(',').mapNotNull { it.toLongOrNull() }
    }
    suspend fun add(id: Long) { context.searchHistory.edit { preferences ->
        val ids = preferences[key].orEmpty().split(',').mapNotNull { it.toLongOrNull() }
        preferences[key] = (listOf(id) + ids.filter { it != id }).take(10).joinToString(",")
    } }
    suspend fun clear() { context.searchHistory.edit { it.remove(key) } }
}
