package com.buildkt.mvi.android

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.NavBackStackEntry

/**
 * Collects a result of type [R] from the [NavBackStackEntry.savedStateHandle].
 *
 * This is useful for receiving results back from a destination that was navigated to,
 * commonly referred to as "returning a result from the back stack".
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
