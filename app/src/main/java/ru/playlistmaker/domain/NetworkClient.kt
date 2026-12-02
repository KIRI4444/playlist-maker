package ru.playlistmaker.domain

/** Network data independent of Retrofit and the application's persistence layer. */
data class NetworkTrack(val id: Long?, val title: String?, val artist: String?, val durationMillis: Long?, val artworkUrl: String?, val previewUrl: String?)
interface NetworkClient { suspend fun search(term: String): List<NetworkTrack> }
