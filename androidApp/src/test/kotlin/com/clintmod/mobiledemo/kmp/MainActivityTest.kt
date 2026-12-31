package com.clintmod.mobiledemo.kmp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MainActivityTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    /** The pipeline sets a commit when it runs this test. A laptop doesn't. */
    @Test
    fun opensOnTheBuildThatGradleMade() {
        compose.onNodeWithText("KMP Pipeline Demo").assertIsDisplayed()
        compose.onNodeWithText(BuildConfig.GIT_SHA.take(7).ifEmpty { "Local build" }).assertIsDisplayed()
    }
}
