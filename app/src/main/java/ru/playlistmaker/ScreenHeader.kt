package ru.playlistmaker

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

@Composable
fun ScreenHeader(@StringRes title: Int, onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
        Text(stringResource(title), style = MaterialTheme.typography.headlineSmall)
    }
}

@Composable
fun LibraryScreen(@StringRes title: Int, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) { ScreenHeader(title, onBack) }
}
