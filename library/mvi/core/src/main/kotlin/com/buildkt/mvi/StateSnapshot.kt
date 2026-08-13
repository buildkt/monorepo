package com.buildkt.mvi

/**
 * Captures a complete picture of the UI state at a specific moment in time.
 *
 * This data class is the core building block for **Time-Travel Debugging**. It tracks not
 * only the state itself but also the contextual information needed to reconstruct the
 * screen's history.
 *
 * @param state The immutable UI state at this point in time.
 * @param intent The intent that triggered the transition to this state. Will be `null`
 * for the initial state.
 * @param timestamp The system time (in milliseconds) when this snapshot was created.
 * @param index The sequential position of this snapshot in the history (0-based).
 */
data class StateSnapshot<S, I>(
    val state: S,
    val intent: I?,
    val timestamp: Long = System.currentTimeMillis(),
    val index: Int = -1,
) {
    init {
        require(index >= -1) { "Index must be >= -1, but was $index" }
    }
}
