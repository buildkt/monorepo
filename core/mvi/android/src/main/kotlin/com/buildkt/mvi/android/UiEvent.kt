package com.buildkt.mvi.android

import android.widget.Toast
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.buildkt.mvi.SideEffect
import com.buildkt.mvi.SideEffectResult
import kotlinx.coroutines.flow.Flow

/**
 * Defines a hierarchy of one-off UI events that are not part of the main screen state.
 * These are used for transient events like showing a Snackbar, Toast, or Dialog.
 */
sealed interface UiEvent {
    data class ShowSnackbar(
        val message: String,
        val actionLabel: String? = null,
    ) : UiEvent

    data class ShowToast(
        val message: String,
    ) : UiEvent
}

/**
 * A helper function to easily create a side effect that shows a Snackbar.
 */
fun <S, I> snackbarSideEffect(
    message: String,
    actionLabel: String? = null,
): SideEffect<S, I> =
    SideEffect { _, _ ->
        SideEffectResult.ShowUiEvent(event = UiEvent.ShowSnackbar(message, actionLabel))
    }

/**
 * A helper function to easily create a side effect that shows a Toast.
 */
fun <S, I> toastSideEffect(message: String): SideEffect<S, I> =
    SideEffect { _, _ ->
        SideEffectResult.ShowUiEvent(event = UiEvent.ShowToast(message))
    }

@Composable
fun CollectUiEvents(
    uiEvents: Flow<UiEvent>,
    snackbarHostState: SnackbarHostState,
) {
    val context = LocalContext.current

    LaunchedEffect(uiEvents, snackbarHostState) {
        uiEvents.collect { event ->
            when (event) {
                is UiEvent.ShowSnackbar ->
                    snackbarHostState
                        .showSnackbar(message = event.message, actionLabel = event.actionLabel)

                is UiEvent.ShowToast ->
                    Toast
                        .makeText(context, event.message, Toast.LENGTH_SHORT)
                        .show()
            }
        }
    }
}
