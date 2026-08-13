package com.buildkt.mvi

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * A strategy for persisting and retrieving time-travel debugging history.
 *
 * Implementations of this interface are responsible for handling the serialization
 * and deserialization of the UI state and intents. This allows debugging sessions
 * to be saved across app restarts or exported for bug reports.
 *
 * ### Implementation Notes:
 * - Since `S` and `I` are generic, implementations should verify that the types are
 *   actually serializable by the chosen library (e.g., `kotlinx.serialization`).
 * - For disk-based storage, it is recommended to catch serialization errors and provide
 *   descriptive feedback to the developer.
 */
interface StateHistoryStorage<S, I> {
    /**
     * Persists the provided history snapshots to permanent storage.
     *
     * @param history The list of [StateSnapshot]s to be saved.
     * @throws IllegalStateException If the state or intent types cannot be serialized.
     */
    suspend fun saveHistory(history: List<StateSnapshot<S, I>>)

    /**
     * Retrieves the persisted history from permanent storage.
     *
     * @return A list of [StateSnapshot]s, or an empty list if no history is found.
     */
    suspend fun loadHistory(): List<StateSnapshot<S, I>>

    /**
     * Permanently deletes all persisted history.
     */
    suspend fun clearHistory()
}

/**
 * An in-memory implementation of [StateHistoryStorage] that stores state history in memory.
 *
 * This implementation is useful for:
 * - Testing and development
 * - Scenarios where persistence across app restarts is not needed
 * - Temporary debugging sessions
 *
 * **Note**: The history is stored in memory and will be lost when the instance is garbage collected
 * or the application process is terminated.
 *
 * **Thread Safety**: This implementation is thread-safe and can be used from multiple coroutines.
 *
 * @param S The type of the state.
 * @param I The type of the intent.
 */
class InMemoryStateHistoryStorage<S, I> : StateHistoryStorage<S, I> {
    private val mutex = Mutex()
    private var storedHistory: List<StateSnapshot<S, I>> = emptyList()

    /**
     * Saves the history to memory.
     *
     * @param history The list of state snapshots to save.
     */
    override suspend fun saveHistory(history: List<StateSnapshot<S, I>>) {
        mutex.withLock {
            storedHistory = history.toList() // Create a copy to prevent external modifications
        }
    }

    /**
     * Loads the history from memory.
     *
     * @return The list of state snapshots, or empty list if none exists.
     */
    override suspend fun loadHistory(): List<StateSnapshot<S, I>> =
        mutex.withLock {
            storedHistory.toList() // Return a copy to prevent external modifications
        }

    /**
     * Clears the stored history from memory.
     */
    override suspend fun clearHistory() {
        mutex.withLock {
            storedHistory = emptyList()
        }
    }
}
