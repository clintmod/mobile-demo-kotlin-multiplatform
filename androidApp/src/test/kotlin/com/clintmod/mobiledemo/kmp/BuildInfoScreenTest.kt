package com.clintmod.mobiledemo.kmp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import java.util.TimeZone
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BuildInfoScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val timeZone = TimeZone.getDefault()

    @Before
    fun useOneTimeZone() = TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"))

    @After
    fun restoreTimeZone() = TimeZone.setDefault(timeZone)

    @Test
    fun showsWhichBuildItIs() {
        compose.setContent { BuildInfoScreen(BuildInfo("1.2.3", 1790000000, "abcdef1234567890")) }
        assertRow("Version", "1.2.3")
        assertRow("Build number", "1790000000")
        assertRow("Built at", "21 Sep 2026, 19:43 (UTC+05:30)")
        assertRow("Commit", "abcdef1")
        compose.onNodeWithText("Local build").assertDoesNotExist()
    }

    @Test
    fun saysSoWhenTheBuildNumberIsNoTime() {
        compose.setContent { BuildInfoScreen(BuildInfo("1.2.3", 42, "abcdef1234567890")) }
        assertRow("Build number", "42")
        assertRow("Built at", "Unknown")
    }

    @Test
    fun aLocalBuildShowsNoDetails() {
        compose.setContent { BuildInfoScreen(BuildInfo("0.0.0", 1, "")) }
        compose.onNodeWithText("Local build").assertIsDisplayed()
        compose.onNodeWithText("Version").assertDoesNotExist()
        compose.onNodeWithText("Built at").assertDoesNotExist()
    }

    /** A row is one item to a screen reader: the label, then the value. */
    private fun assertRow(label: String, value: String) {
        compose.onNodeWithText(label).assertIsDisplayed().assertTextEquals(label, value)
    }
}
