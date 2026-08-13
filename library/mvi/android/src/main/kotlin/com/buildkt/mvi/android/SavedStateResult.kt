package com.buildkt.mvi.android

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.SavedStateHandle

/**
 * A Composable utility that receives results from a previously visited screen.
 *
 * In Android Navigation, screens often need to return data to their caller (e.g., a
 * "Select Contact" screen returning a phone number). This function automates the
 * retrieval of that data from the `SavedStateHandle`.
 *
 * ### How it works:
 * 1. The returning screen calls `NavigationEvent.PopBackWithResult`.
 * 2. This helper observes the `SavedStateHandle` for a matching type [R].
 * 3. When the result arrives, [onResult] is invoked, and the value is automatically
 *    cleared to prevent duplicate processing.
 *
 * @param savedStateHandle The handle from the current screen's ViewModel or `NavBackStackEntry`.
 * @param onResult Callback invoked when the result is received.
 */
@Composable
inline fun <reified R> CollectSavedStateResults(
    savedStateHandle: SavedStateHandle,
    crossinline onResult: (R) -> Unit,
) {
    val key = R::class.qualifiedName!!

    val result by savedStateHandle
        .getStateFlow<R?>(key, initialValue = null)
        .collectAsState()

    LaunchedEffect(result) {
        result?.let {
            onResult(it)
            savedStateHandle.remove<R>(key)
        }
    }
}
