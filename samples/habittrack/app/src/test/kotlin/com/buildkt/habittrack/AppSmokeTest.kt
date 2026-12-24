package com.buildkt.habittrack

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.core.view.WindowCompat
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Starts the real app (the Hilt graph, the database, the MVI screens and the navigation graph) on Robolectric, the way
 * a fresh install opens it. It catches what unit tests can't: a missing Hilt binding, a broken navigation graph or a
 * screen that crashes when composed.
 *
 * The texts are the screens' English strings.
 */
@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@Config(application = HiltTestApplication::class, sdk = [36]) // The newest SDK Robolectric 4.16 emulates
class AppSmokeTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun waitForText(text: String) =
        composeRule.waitUntilExactlyOneExists(hasText(text), timeoutMillis = 10_000)

    @Test
    fun `a fresh install opens on the ready-made habits, which can be logged and undone`() {
        waitForText("0 ml of 2 L")
        waitForText("0 min of 10 min")

        composeRule.onNodeWithContentDescription("Add 250 ml to Water").performClick()
        waitForText("250 ml of 2 L")
        waitForText("Added 250 ml to Water")

        composeRule.onNodeWithText("Undo").performClick()
        waitForText("0 ml of 2 L")

        // Below the fold on the small test screen
        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("0 of 3 pieces"))
    }

    @Test
    fun `another amount can be typed`() {
        waitForText("0 min of 10 min")

        composeRule.onNodeWithContentDescription("Add another amount to Meditation").performClick()
        waitForText("Add to Meditation")
        composeRule.onNode(hasSetTextAction()).performTextInput("12")
        composeRule.onNodeWithText("Save").performClick()

        waitForText("12 min of 10 min")
    }

    @Test
    fun `the mode and the color theme chosen in Settings apply to the open app`() {
        waitForText("0 ml of 2 L")
        assertEquals(true, hasDarkSystemBarIcons())

        composeRule.onNodeWithContentDescription("Settings").performClick()
        waitForText("Same as phone")
        composeRule.onNodeWithText("Dark").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) { !hasDarkSystemBarIcons() }

        // Wallpaper colors come from elsewhere than the other themes, but the open screen stays
        composeRule.onNodeWithText("Wallpaper colors").performScrollTo().performClick()
        composeRule.waitUntilExactlyOneExists(hasText("Wallpaper colors") and isSelected(), timeoutMillis = 10_000)
        composeRule.onNodeWithText("Dark").assertIsSelected()

        composeRule.onNodeWithContentDescription("Back").performClick()
        waitForText("0 ml of 2 L")
    }

    /** Dark icons are for light backgrounds. */
    private fun hasDarkSystemBarIcons(): Boolean = composeRule.runOnIdle {
        val window = composeRule.activity.window
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars
    }
}
