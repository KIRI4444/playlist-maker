package ru.playlistmaker

import androidx.annotation.StringRes

enum class MainDestination(@StringRes val titleRes: Int) {
    SEARCH(R.string.search),
    PLAYLISTS(R.string.playlists),
    FAVORITES(R.string.favorites),
    SETTINGS(R.string.settings)
}
