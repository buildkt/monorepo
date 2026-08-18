package com.buildkt.coroutines

import javax.inject.Qualifier

/**
 * Qualifier for a [kotlinx.coroutines.CoroutineDispatcher] that is optimized for I/O operations,
 * such as network calls or disk access.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

/**
 * Qualifier for a [kotlinx.coroutines.CoroutineDispatcher] that runs on the main thread.
 * Should be used for UI interactions and lightweight tasks.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class MainDispatcher

/**
 * Qualifier for a [kotlinx.coroutines.CoroutineDispatcher] that runs on the main thread
 * and executes immediately if called from the main thread.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class MainImmediateDispatcher

/**
 * Qualifier for a [kotlinx.coroutines.CoroutineDispatcher] that is optimized for CPU-intensive
 * work, such as sorting large lists or parsing complex data structures.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DefaultDispatcher

/**
 * Qualifier for a [kotlinx.coroutines.CoroutineScope] that is tied to the application's lifecycle.
 * Tasks launched in this scope will continue running until the application process is killed.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope
