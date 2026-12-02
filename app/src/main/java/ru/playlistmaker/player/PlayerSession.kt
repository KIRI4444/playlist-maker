package ru.playlistmaker.player

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

interface AudioEngine {
    fun prepare(url: String, onReady: () -> Unit, onComplete: () -> Unit, onError: () -> Unit)
    fun play()
    fun pause()
    fun speed(value: Float)
    fun release()
}

enum class PlayerState { UNAVAILABLE, LOADING, READY, PLAYING, ERROR, CLOSED }

class PlayerSession(private val engine: AudioEngine, url: String?) {
    private val mutableState = MutableStateFlow(if (url.isNullOrBlank()) PlayerState.UNAVAILABLE else PlayerState.LOADING)
    val state = mutableState.asStateFlow()
    private val mutableSpeed = MutableStateFlow(1f)
    val speed = mutableSpeed.asStateFlow()
    private var closed = false

    init {
        if (!url.isNullOrBlank()) {
            try {
                engine.prepare(url,
                    onReady = { if (!closed) mutableState.value = PlayerState.READY },
                    onComplete = { if (!closed) mutableState.value = PlayerState.READY },
                    onError = { if (!closed) mutableState.value = PlayerState.ERROR })
            } catch (_: Exception) { mutableState.value = PlayerState.ERROR }
        }
    }

    fun toggle() {
        try {
            when (mutableState.value) {
                PlayerState.READY -> { engine.play(); mutableState.value = PlayerState.PLAYING }
                PlayerState.PLAYING -> { engine.pause(); mutableState.value = PlayerState.READY }
                else -> Unit
            }
        } catch (_: Exception) { mutableState.value = PlayerState.ERROR }
    }

    fun setSpeed(value: Float) {
        if (value !in listOf(0.75f, 1f, 1.25f, 1.5f)) return
        if (mutableState.value != PlayerState.READY && mutableState.value != PlayerState.PLAYING) return
        try { engine.speed(value); mutableSpeed.value = value }
        catch (_: Exception) { mutableState.value = PlayerState.ERROR }
    }

    fun close() {
        if (closed) return
        closed = true
        engine.release()
        mutableState.value = PlayerState.CLOSED
    }
}
