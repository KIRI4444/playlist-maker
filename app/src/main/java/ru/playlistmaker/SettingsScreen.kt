package ru.playlistmaker

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import ru.playlistmaker.ui.theme.FigmaIcon
import ru.playlistmaker.ui.theme.LocalPlaylistDark
import ru.playlistmaker.ui.theme.PlaylistBlue
import ru.playlistmaker.ui.theme.PlaylistGray

@Composable
fun SettingsScreen(darkTheme: Boolean = false, onDarkThemeChange: (Boolean) -> Unit = {}, onBack: () -> Unit) {
    val context = LocalContext.current
    val shareText = stringResource(R.string.share_text)
    val shareTitle = stringResource(R.string.share_chooser)
    val email = stringResource(R.string.developer_email)
    val subject = stringResource(R.string.email_subject)
    val body = stringResource(R.string.email_body)
    val agreement = stringResource(R.string.agreement_url)
    val notFound = stringResource(R.string.no_app_found)
    fun launch(intent: Intent) {
        try { context.startActivity(intent) }
        catch (_: ActivityNotFoundException) { Toast.makeText(context, notFound, Toast.LENGTH_SHORT).show() }
    }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(R.string.settings, onBack)
        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth().height(61.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.dark_theme), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            Switch(checked = darkTheme, onCheckedChange = onDarkThemeChange, modifier = Modifier.scale(0.7f), colors = SwitchDefaults.colors(checkedThumbColor = PlaylistBlue, checkedTrackColor = PlaylistBlue.copy(alpha = 0.45f), checkedBorderColor = Color.Transparent, uncheckedThumbColor = PlaylistGray, uncheckedTrackColor = PlaylistGray.copy(alpha = 0.25f), uncheckedBorderColor = Color.Transparent))
        }
        SettingsRow(R.string.share_app, "share") {
            val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, shareText)
            launch(Intent.createChooser(send, shareTitle))
        }
        SettingsRow(R.string.write_developers, "support") {
            val mail = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${Uri.encode(email)}")).apply {
                putExtra(Intent.EXTRA_EMAIL, arrayOf(email))
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, body)
            }
            launch(mail)
        }
        SettingsRow(R.string.user_agreement, "forward") { launch(Intent(Intent.ACTION_VIEW, Uri.parse(agreement))) }
    }
}

@Composable
private fun SettingsRow(label: Int, icon: String, onClick: () -> Unit) {
    val dark = LocalPlaylistDark.current
    Row(Modifier.fillMaxWidth().height(61.dp).clickable(onClick = onClick).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(label), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        FigmaIcon(icon + if (dark) "_dark" else "", Modifier.size(24.dp))
    }
}
