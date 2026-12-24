package com.buildkt.habittrack

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Starts the real app (the Hilt graph, the MVI screens and the navigation graph) on Robolectric, the way a fresh
 * install opens it. It catches what unit tests can't: a missing Hilt binding, a broken navigation graph or a screen
 * that crashes when composed.
 *
 * The texts are the screens' English strings.
 */
@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@Config(application = HiltTestApplication::class, sdk = [35]) // Robolectric needs Java 21 for 36; the toolchain is 17
class AppSmokeTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `the app opens on an empty Today screen`() {
        composeRule.waitUntilExactlyOneExists(hasText("Today"), timeoutMillis = 10_000)

        composeRule.onNodeWithText("No habits yet").assertIsDisplayed()
    }
}
