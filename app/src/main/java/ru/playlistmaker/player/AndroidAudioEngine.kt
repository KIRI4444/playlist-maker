package ru.playlistmaker.player

import android.media.AudioAttributes
import android.media.MediaPlayer

class AndroidAudioEngine : AudioEngine {
    private val player = MediaPlayer()
    private var playing = false

    override fun prepare(url: String, onReady: () -> Unit, onComplete: () -> Unit, onError: () -> Unit) {
        player.setAudioAttributes(AudioAttributes.Builder().setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).setUsage(AudioAttributes.USAGE_MEDIA).build())
        player.setOnPreparedListener { onReady() }
        player.setOnCompletionListener { playing = false; onComplete() }
        player.setOnErrorListener { _, _, _ -> playing = false; onError(); true }
        player.setDataSource(url)
        player.prepareAsync()
    }
    override fun play() { player.start(); playing = true }
    override fun pause() { player.pause(); playing = false }
    override fun speed(value: Float) {
        player.playbackParams = player.playbackParams.setSpeed(value)
        if (!playing) player.pause()
    }
    override fun release() { player.release() }
}
