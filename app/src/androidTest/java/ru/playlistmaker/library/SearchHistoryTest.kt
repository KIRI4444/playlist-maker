package ru.playlistmaker.library

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SearchHistoryTest {
    @Test fun historyPersistsInOrderDeduplicatesAndClears() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val history = SearchHistory(context)
        history.clear()
        history.add(1); history.add(2); history.add(1)
        assertEquals(listOf(1L, 2L), SearchHistory(context).ids.first())
        for (id in 3L..14L) history.add(id)
        assertEquals((14L downTo 5L).toList(), SearchHistory(context).ids.first())
        history.clear()
        assertEquals(emptyList<Long>(), SearchHistory(context).ids.first())
    }
}
