package com.buildkt.detekt

import org.intellij.lang.annotations.Language

/** Minimal stand-ins for the libraries the rules resolve against, so tests don't need the real artifacts. */
internal object Stubs {

    @Language("kotlin")
    const val COROUTINES = """
        package kotlinx.coroutines

        abstract class CoroutineDispatcher {
            open val immediate: CoroutineDispatcher get() = this
        }

        object Dispatchers {
            val IO: CoroutineDispatcher = object : CoroutineDispatcher() {}
            val Main: CoroutineDispatcher = object : CoroutineDispatcher() {}
            val Default: CoroutineDispatcher = object : CoroutineDispatcher() {}
            val Unconfined: CoroutineDispatcher = object : CoroutineDispatcher() {}
        }

        suspend fun <T> withContext(context: CoroutineDispatcher, block: suspend () -> T): T = block()
    """

    @Language("kotlin")
    const val COMPOSE = """
        package androidx.compose.runtime

        annotation class Composable
    """

    @Language("kotlin")
    const val MATERIAL = """
        package androidx.compose.material3

        import androidx.compose.runtime.Composable

        @Composable fun Text(text: String, maxLines: Int = 1) {}

        @Composable fun Icon(imageVector: Any?, contentDescription: String?) {}

        @Composable fun TextField(value: String, onValueChange: (String) -> Unit, label: String? = null) {}

        @Composable fun Box(contentKey: String = "") {}
    """

    @Language("kotlin")
    const val PREVIEW = """
        package androidx.compose.ui.tooling.preview

        annotation class Preview
        annotation class PreviewLightDark
    """

    @Language("kotlin")
    const val RESOURCES = """
        package androidx.compose.ui.res

        import androidx.compose.runtime.Composable

        @Composable fun stringResource(id: Int): String = ""
    """

    /** Compose Multiplatform's resources library. */
    @Language("kotlin")
    const val MULTIPLATFORM_RESOURCES = """
        package org.jetbrains.compose.resources

        import androidx.compose.runtime.Composable

        class StringResource(val key: String)

        @Composable fun stringResource(resource: StringResource): String = resource.key
    """

    /** A module's `Res` class, as Compose Multiplatform generates it. */
    @Language("kotlin")
    const val GENERATED_RES = """
        package com.example.resources

        import org.jetbrains.compose.resources.StringResource

        object Res {
            object string
        }

        val Res.string.login_title: StringResource get() = StringResource("login_title")
        val Res.string.login_error: StringResource get() = StringResource("login_error")
    """

    @Language("kotlin")
    const val APP_ERROR = """
        package com.example.domain

        sealed interface AppError {
            val message: String?
            class Unknown(val throwable: Throwable, override val message: String? = null) : AppError
            class Auth(override val message: String?) : AppError
        }
    """
}
