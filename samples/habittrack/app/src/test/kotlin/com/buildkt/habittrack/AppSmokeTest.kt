package com.buildkt.habittrack

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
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
        composeRule.onNodeWithContentDescription("Add 1 to Fruit").performScrollTo().performClick()
        waitForText("1 of 3 pieces")
        waitForText("Added 1 to Fruit")
    }

    @Test
    fun `another amount can be typed`() {
        waitForText("0 min of 10 min")

        composeRule.onNodeWithContentDescription("Add another amount to Meditation").performScrollTo().performClick()
        waitForText("Add to Meditation")
        composeRule.onNode(hasSetTextAction()).performTextInput("12")
        composeRule.onNodeWithText("Save").performClick()

        waitForText("12 min of 10 min")
    }

    @Test
    fun `a habit the user adds works like the ready-made ones, until it's deleted`() {
        waitForText("0 ml of 2 L")
        composeRule.onNodeWithContentDescription("Add habit").performClick()
        waitForText("What do you track?")
        type(field = "Name", text = "Reading")
        type(field = "Unit", text = "pages")
        type(field = "Daily goal in pages", text = "20")
        composeRule.onNodeWithContentDescription("Quick add amount 1").performScrollTo().performTextInput("5")
        composeRule.onNodeWithText("Save").performScrollTo().performClick()

        // Last in the list, below the fold
        composeRule.waitUntilExactlyOneExists(hasScrollToNodeAction(), timeoutMillis = 10_000)
        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("0 of 20 pages"))
        composeRule.onNodeWithContentDescription("Add 5 pages to Reading").performClick()
        waitForText("5 of 20 pages")

        // At the top of the card, away from its buttons and the message at the bottom of the screen
        composeRule.onNode(hasText("Reading") and hasClickAction())
            .performTouchInput { click(position = topCenter + Offset(x = 0f, y = 20f)) }
        waitForText("Current streak")
        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("5 pages"))
        composeRule.onNodeWithText("5 pages").performClick()
        waitForText("Edit entry")
        composeRule.onNode(hasSetTextAction()).performTextReplacement("20")
        composeRule.onNodeWithText("Save").performClick()
        waitForText("20 pages")

        composeRule.onNodeWithContentDescription("Delete habit").performClick()
        waitForText("Delete Reading?")
        composeRule.onNodeWithText("Delete").performClick()
        waitForText("0 of 3 pieces")
        composeRule.onAllNodesWithText("Reading").assertCountEquals(0)
    }

    private fun type(field: String, text: String) =
        composeRule.onNode(hasText(field) and hasSetTextAction()).performScrollTo().performTextInput(text)

    @Test
    fun `a timed session goes on after leaving its screen, and is logged when it finishes`() {
        waitForText("0 min of 10 min")
        composeRule.onNodeWithContentDescription("Start timer for Meditation").performScrollTo().performClick()
        composeRule.waitUntilExactlyOneExists(hasText("Finish") and isEnabled(), timeoutMillis = 10_000)

        composeRule.onNodeWithContentDescription("Back").performClick()
        waitForText("Timer running")
        composeRule.onNodeWithContentDescription("Open the running timer for Meditation").performClick()

        composeRule.waitUntilExactlyOneExists(hasText("Finish") and isEnabled(), timeoutMillis = 10_000)
        composeRule.onNodeWithText("Finish").performClick()
        waitForText("Start timer")
        composeRule.onAllNodesWithText("0 min of 10 min").assertCountEquals(0)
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

    @Test
    fun `habits reordered and archived in Habits change on the other tabs too`() {
        waitForText("0 ml of 2 L")
        composeRule.onNodeWithContentDescription("Add 250 ml to Water").performClick()
        waitForText("Added 250 ml to Water")
        openTab("Habits")
        waitForContentDescription("Archive Water")

        // Meditation, the second one, dropped above Water
        composeRule.onNodeWithTag("drag-Meditation", useUnmergedTree = true).performTouchInput {
            down(center)
            repeat(times = 10) { moveBy(Offset(x = 0f, y = -height / 5f)) }
            up()
        }
        composeRule.waitUntil(timeoutMillis = 10_000) { top("Archive Meditation") < top("Archive Water") }

        composeRule.onNodeWithContentDescription("Archive Water").performClick()
        waitForContentDescription("Restore Water")

        openTab("Progress")
        waitForText("This week")
        waitForText("Meditation")
        composeRule.onAllNodesWithText("Water").assertCountEquals(0)

        // Back leads to Today from the other tabs, and the bar follows
        composeRule.runOnUiThread { composeRule.activity.onBackPressedDispatcher.onBackPressed() }
        waitForText("0 min of 10 min")
        composeRule.onNode(tab("Today")).assertIsSelected()
        composeRule.onAllNodesWithText("Water", substring = true).assertCountEquals(0) // Nor the message from before

        // Screens above the tabs have no bar
        composeRule.onNodeWithContentDescription("Settings").performClick()
        waitForText("Same as phone")
        composeRule.onAllNodes(tab("Habits")).assertCountEquals(0)
    }

    private fun tab(label: String) = hasText(label) and isSelectable()

    private fun openTab(label: String) = composeRule.onNode(tab(label)).performClick()

    private fun waitForContentDescription(text: String) =
        composeRule.waitUntilExactlyOneExists(hasContentDescription(text), timeoutMillis = 10_000)

    private fun top(contentDescription: String): Float =
        composeRule.onNodeWithContentDescription(contentDescription).fetchSemanticsNode().positionInRoot.y

    /** Dark icons are for light backgrounds. */
    private fun hasDarkSystemBarIcons(): Boolean = composeRule.runOnIdle {
        val window = composeRule.activity.window
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars
    }
}
