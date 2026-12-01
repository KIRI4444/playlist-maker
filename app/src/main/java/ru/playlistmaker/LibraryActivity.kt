package ru.playlistmaker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.res.stringResource

class LibraryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val title = if (intent.getBooleanExtra("show_favorites", false)) R.string.favorites else R.string.playlists
        setContent { MaterialTheme { Text(stringResource(title)) } }
    }
}
