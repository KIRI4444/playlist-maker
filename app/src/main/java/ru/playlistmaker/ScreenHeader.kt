package ru.playlistmaker

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.*
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.playlistmaker.ui.theme.FigmaIcon
import ru.playlistmaker.ui.theme.LocalPlaylistDark

@Composable
fun ScreenHeader(@StringRes title: Int, onBack: () -> Unit, showTitle: Boolean = true) {
    val backLabel = stringResource(R.string.back)
    val dark = LocalPlaylistDark.current
    Row(Modifier.fillMaxWidth().statusBarsPadding().height(56.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack, modifier = Modifier.size(48.dp).semantics { contentDescription = backLabel }) {
            FigmaIcon(if (dark) "back_dark" else "back", Modifier.size(24.dp))
        }
        if (showTitle) Text(stringResource(title), color = MaterialTheme.colorScheme.onBackground, fontSize = 22.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(start = 12.dp))
    }
}

@Composable
fun LibraryScreen(@StringRes title: Int, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) { ScreenHeader(title, onBack) }
}
