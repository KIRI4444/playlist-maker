package ru.playlistmaker

import android.app.Activity
import android.app.Instrumentation
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.matcher.IntentMatchers.anyIntent
import androidx.test.espresso.intent.matcher.IntentMatchers.hasAction
import androidx.test.espresso.intent.matcher.IntentMatchers.hasData
import androidx.test.espresso.intent.matcher.IntentMatchers.hasExtra
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.hamcrest.CoreMatchers.allOf
import org.hamcrest.CoreMatchers.anything
import org.junit.Assert.assertEquals
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsIntentsTest {
    @get:Rule val compose = createComposeRule()
    private val context: Context = ApplicationProvider.getApplicationContext()
    @Before fun setup() {
        Intents.init()
        Intents.intending(anyIntent()).respondWith(Instrumentation.ActivityResult(Activity.RESULT_OK, null))
        compose.setContent { MaterialTheme { SettingsScreen {} } }
    }
    @After fun cleanup() { Intents.release() }
    @Test fun shareUsesSystemChooser() {
        compose.onNodeWithText(context.getString(R.string.share_app)).performClick()
        Intents.intended(allOf(hasAction(Intent.ACTION_CHOOSER), hasExtra(Intent.EXTRA_TITLE, context.getString(R.string.share_chooser))))
        val chooser = Intents.getIntents().single { it.action == Intent.ACTION_CHOOSER }
        @Suppress("DEPRECATION") val send = chooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)!!
        assertEquals(Intent.ACTION_SEND, send.action)
        assertEquals(context.getString(R.string.share_text), send.getStringExtra(Intent.EXTRA_TEXT))
    }
    @Test fun emailHasRecipientSubjectAndBody() {
        compose.onNodeWithText(context.getString(R.string.write_developers)).performClick()
        Intents.intended(allOf(hasAction(Intent.ACTION_SENDTO), hasData(Uri.parse("mailto:${Uri.encode(context.getString(R.string.developer_email))}")), hasExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.email_subject)), hasExtra(Intent.EXTRA_TEXT, context.getString(R.string.email_body))))
    }
    @Test fun agreementOpensBrowserWithResourceUrl() {
        compose.onNodeWithText(context.getString(R.string.user_agreement)).performClick()
        Intents.intended(allOf(hasAction(Intent.ACTION_VIEW), hasData(Uri.parse(context.getString(R.string.agreement_url)))))
    }
}
