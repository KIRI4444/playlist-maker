package ru.playlistmaker.player

import org.junit.Assert.assertEquals
import org.junit.Test

class PlayerSessionTest {
    private class FakeEngine : AudioEngine {
        var ready: () -> Unit = {}
        var completed: () -> Unit = {}
        var error: () -> Unit = {}
        var plays = 0
        var pauses = 0
        var releases = 0
        var chosenSpeed = 1f
        override fun prepare(url: String, onReady: () -> Unit, onComplete: () -> Unit, onError: () -> Unit) {
            ready = onReady; completed = onComplete; error = onError
        }
        override fun play() { plays++ }
        override fun pause() { pauses++ }
        override fun speed(value: Float) { chosenSpeed = value }
        override fun release() { releases++ }
    }

    @Test
    fun loadingPlayPauseAndCloseFollowTheEngine() {
        val engine = FakeEngine()
        val session = PlayerSession(engine, "https://example.com/preview")
        assertEquals(PlayerState.LOADING, session.state.value)
        session.toggle()
        assertEquals(0, engine.plays)
        engine.ready()
        assertEquals(PlayerState.READY, session.state.value)
        session.toggle()
        assertEquals(PlayerState.PLAYING, session.state.value)
        session.setSpeed(1.25f)
        assertEquals(1.25f, engine.chosenSpeed)
        session.toggle()
        assertEquals(PlayerState.READY, session.state.value)
        assertEquals(1, engine.pauses)
        session.close()
        session.close()
        engine.ready()
        assertEquals(1, engine.releases)
        assertEquals(PlayerState.CLOSED, session.state.value)
    }

    @Test
    fun unavailablePreviewCannotPlayAndErrorIsReported() {
        val engine = FakeEngine()
        val empty = PlayerSession(engine, null)
        empty.toggle()
        assertEquals(PlayerState.UNAVAILABLE, empty.state.value)
        assertEquals(0, engine.plays)
        empty.close()
        val second = FakeEngine()
        val session = PlayerSession(second, "https://example.com/preview")
        second.error()
        assertEquals(PlayerState.ERROR, session.state.value)
    }
}
