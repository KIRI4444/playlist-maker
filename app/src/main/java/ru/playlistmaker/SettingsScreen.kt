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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(onBack: () -> Unit) {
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
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        ScreenHeader(R.string.settings, onBack)
        SettingsRow(R.string.share_app) {
            val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, shareText)
            launch(Intent.createChooser(send, shareTitle))
        }
        SettingsRow(R.string.write_developers) {
            val mail = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${Uri.encode(email)}")).apply {
                putExtra(Intent.EXTRA_EMAIL, arrayOf(email))
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, body)
            }
            launch(mail)
        }
        SettingsRow(R.string.user_agreement) { launch(Intent(Intent.ACTION_VIEW, Uri.parse(agreement))) }
    }
}

@Composable
private fun SettingsRow(label: Int, onClick: () -> Unit) {
    Text(stringResource(label), modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 20.dp),
        style = MaterialTheme.typography.bodyLarge)
}
