package com.worldline.devview.sample

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.waitUntilDoesNotExist
import androidx.compose.ui.test.waitUntilExactlyOneExists
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.worldline.devview.sample.onetimeflags.OneTimeFlag
import com.worldline.devview.test.FakePreferencesDataStore
import kotlin.test.Test
import kotlinx.coroutines.runBlocking
import okio.IOException

class SampleRatingPromptTest {
    @Test
    fun failedDismissalCanBeRetriedAndReset() = runComposeUiTest {
        val preferences = FakePreferencesDataStore()
        val store = object : DataStore<Preferences> by preferences {
            private var failNextWrite = true

            override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences {
                if (failNextWrite) {
                    failNextWrite = false
                    throw IOException("Simulated write failure")
                }
                return preferences.updateData(transform)
            }
        }
        val title = hasText("Enjoying the app?")
        val error = hasText("Couldn’t save your choice. Try again.")

        setContent {
            MaterialTheme {
                SampleRatingPrompt(dataStore = store, devViewOpen = false)
            }
        }
        waitUntilExactlyOneExists(title)
        onNodeWithText("Not now").performClick()
        waitUntilExactlyOneExists(error)
        onNodeWithText("Not now").assertIsEnabled().performClick()
        waitUntilDoesNotExist(title)

        runBlocking { store.edit { it.remove(OneTimeFlag.RATING_PROMPT_SHOWN.key) } }
        waitUntilExactlyOneExists(title)
    }
}
