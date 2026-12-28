package com.buildkt.material3.accessibility

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription

/**
 * Marks this composable as a heading for screen readers.
 * Use for section titles and important structural elements.
 */
fun Modifier.accessibilityHeading(): Modifier = semantics { heading() }

/**
 * Sets a content description that overrides child content descriptions.
 * Use for composite elements where individual parts shouldn't be read separately.
 */
fun Modifier.accessibilityDescription(description: String): Modifier = semantics(mergeDescendants = true) {
    contentDescription = description
}

/**
 * Announces content changes politely (waits for current speech to finish).
 * Use for non-critical updates like list changes.
 */
fun Modifier.accessibilityLivePolite(): Modifier = semantics {
    liveRegion = LiveRegionMode.Polite
}

/**
 * Announces content changes immediately, interrupting current speech.
 * Use for critical updates like errors.
 */
fun Modifier.accessibilityLiveAssertive(): Modifier = semantics {
    liveRegion = LiveRegionMode.Assertive
}

/**
 * Sets an error message for screen readers.
 * Use on form fields with validation errors.
 */
fun Modifier.accessibilityError(errorMessage: String): Modifier = semantics {
    error(errorMessage)
    liveRegion = LiveRegionMode.Assertive
}

/**
 * Sets a custom state description.
 * Use for custom toggle or selection states.
 */
fun Modifier.accessibilityState(state: String): Modifier = semantics {
    stateDescription = state
}
