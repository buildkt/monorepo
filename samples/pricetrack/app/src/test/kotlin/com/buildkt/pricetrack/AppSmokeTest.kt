package com.buildkt.pricetrack

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performFirstLinkClick
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Starts the real app (the Hilt graph, Room, the MVI screens and the navigation graph) on Robolectric, the way a fresh
 * install opens it: signed out, it lands on login, and login leads to creating an account. It catches what unit tests
 * can't: a missing Hilt binding, a broken navigation graph or a screen that crashes when composed.
 *
 * The texts are the screens' English strings. `HiltTestApplication` stands in for the app's `Application`, so nothing
 * syncs in the background.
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
    fun `signed out, the app opens on login and leads to creating an account`() {
        composeRule.waitUntilExactlyOneExists(hasText("Welcome back!"), timeoutMillis = 10_000)

        // "Create one" is a link inside the "Don't have an account?" text
        composeRule.onNodeWithText("Create one", substring = true).performFirstLinkClick()

        composeRule.waitUntilExactlyOneExists(hasText("Welcome!"), timeoutMillis = 10_000)
    }
}
