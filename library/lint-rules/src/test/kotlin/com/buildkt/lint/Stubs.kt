package com.buildkt.lint

import com.android.tools.lint.checks.infrastructure.LintDetectorTest.kotlin
import com.android.tools.lint.checks.infrastructure.TestFile

/** Minimal stand-ins for the libraries the checks resolve against, so tests don't need the real artifacts. */
internal object Stubs {

    val coroutines: TestFile = kotlin(
        """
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
        """,
    ).indented()

    val compose: TestFile = kotlin(
        """
        package androidx.compose.runtime

        annotation class Composable
        """,
    ).indented()

    val material: TestFile = kotlin(
        """
        package androidx.compose.material3

        import androidx.compose.runtime.Composable

        @Composable fun Text(text: String, maxLines: Int = 1) {}

        @Composable fun Icon(imageVector: Any?, contentDescription: String?) {}

        @Composable fun TextField(value: String, onValueChange: (String) -> Unit, label: String? = null) {}

        @Composable fun Box(contentKey: String = "") {}
        """,
    ).indented()

    val preview: TestFile = kotlin(
        """
        package androidx.compose.ui.tooling.preview

        annotation class Preview
        annotation class PreviewLightDark
        """,
    ).indented()

    val resources: TestFile = kotlin(
        """
        package androidx.compose.ui.res

        import androidx.compose.runtime.Composable

        @Composable fun stringResource(id: Int): String = ""
        """,
    ).indented()

    /** Compose Multiplatform resources: the library, and a module's generated `Res` class. */
    val multiplatformResources: Array<TestFile> = arrayOf(
        kotlin(
            """
            package org.jetbrains.compose.resources

            import androidx.compose.runtime.Composable

            class StringResource(val key: String)

            @Composable fun stringResource(resource: StringResource): String = resource.key
            """,
        ).indented(),
        kotlin(
            """
            package com.example.resources

            import org.jetbrains.compose.resources.StringResource

            object Res {
                object string
            }

            val Res.string.login_title: StringResource get() = StringResource("login_title")
            val Res.string.login_error: StringResource get() = StringResource("login_error")
            """,
        ).indented(),
    )

    val appError: TestFile = kotlin(
        """
        package com.example.domain

        sealed interface AppError {
            val message: String?
            class Unknown(val throwable: Throwable, override val message: String? = null) : AppError
            class Auth(override val message: String?) : AppError
        }
        """,
    ).indented()
}
