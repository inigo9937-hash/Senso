package com.example

import android.content.Context
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.NexoRepository
import com.example.model.NexoPersistedState
import com.example.model.SensoryAutoprofile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `app name matches NEXO Sensorial`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("NEXO Sensorial", appName)
    }

    @Test
    fun `repository json export and import roundtrip preserves registration data`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = NexoRepository(context)
        val state = NexoPersistedState(
            activeProfileId = "transito",
            hasCompletedOnboarding = true,
            autoprofile = SensoryAutoprofile(
                displayName = "Lucía",
                schoolOrGroup = "Aula 2B",
                referenceContact = "Profe Marta",
                preferredCommunication = "Pictogramas",
                auditorySensitivity = 5
            )
        )

        val json = repo.exportToJson(state)
        val imported = repo.importFromJson(json)
        assertTrue(imported.isSuccess)
        val restored = imported.getOrThrow()
        assertEquals("transito", restored.activeProfileId)
        assertEquals("Lucía", restored.autoprofile.displayName)
        assertEquals("Aula 2B", restored.autoprofile.schoolOrGroup)
        assertEquals("Pictogramas", restored.autoprofile.preferredCommunication)
        assertEquals(5, restored.autoprofile.auditorySensitivity)
    }

    @Test
    fun `first launch opens Ajustes registration and navigates to Control with contextual support buttons`() {
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithTag("initial_registration_banner").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("initial_registration_banner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("skip_initial_setup_button").performScrollTo().performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithTag("support_need_selector").fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onNodeWithTag("support_need_selector").performScrollTo().assertIsDisplayed()
        composeTestRule.onAllNodesWithTag("open_breathing_button").assertCountEquals(0)
        composeTestRule.onNodeWithTag("profile_card_enfoque").performScrollTo().assertIsDisplayed()

        // Selecting a non-breathing option displays specific action buttons without showing breathing card
        composeTestRule.onNodeWithTag("support_need_selector").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Bajar estímulos").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("btn_support_down_profile").performScrollTo().assertIsDisplayed()
        composeTestRule.onAllNodesWithTag("open_breathing_button").assertCountEquals(0)
    }
}
