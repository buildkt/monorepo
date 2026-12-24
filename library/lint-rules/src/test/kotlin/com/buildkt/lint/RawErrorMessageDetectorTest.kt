package com.buildkt.lint

import com.android.tools.lint.checks.infrastructure.LintDetectorTest.kotlin
import com.android.tools.lint.checks.infrastructure.TestLintTask.lint
import kotlin.test.Test

class RawErrorMessageDetectorTest {

    @Test
    fun `flags exception and AppError messages in a Pane`() {
        lint()
            .allowMissingSdk()
            .files(
                Stubs.compose,
                Stubs.material,
                Stubs.appError,
                kotlin(
                    "src/com/example/ProfilePane.kt",
                    """
                    package com.example

                    import androidx.compose.material3.Text
                    import androidx.compose.runtime.Composable
                    import com.example.domain.AppError

                    @Composable
                    fun ProfilePane(error: AppError, throwable: Throwable) {
                        Text(error.message ?: "")
                        Text(throwable.localizedMessage ?: "")
                        Text(throwable.message.orEmpty())
                    }
                    """,
                ).indented(),
            )
            .issues(RawErrorMessageDetector.ISSUE)
            .run()
            .expectErrorCount(3)
            .expectContains("Don't show raw error messages")
    }

    @Test
    fun `allows an error mapped to a multiplatform string resource`() {
        lint()
            .allowMissingSdk()
            .files(
                Stubs.compose,
                Stubs.material,
                Stubs.appError,
                *Stubs.multiplatformResources,
                kotlin(
                    "src/com/example/ProfilePane.kt",
                    """
                    package com.example

                    import androidx.compose.material3.Text
                    import androidx.compose.runtime.Composable
                    import com.example.domain.AppError
                    import com.example.resources.Res
                    import com.example.resources.login_error
                    import com.example.resources.login_title
                    import org.jetbrains.compose.resources.stringResource

                    @Composable
                    fun ProfilePane(error: AppError) {
                        Text(error.text())
                    }

                    @Composable
                    private fun AppError.text(): String =
                        when (this) {
                            is AppError.Auth -> stringResource(Res.string.login_error)
                            is AppError.Unknown -> stringResource(Res.string.login_title)
                        }
                    """,
                ).indented(),
            )
            .issues(RawErrorMessageDetector.ISSUE)
            .run()
            .expectClean()
    }

    @Test
    fun `allows other messages and error messages outside a Pane`() {
        lint()
            .allowMissingSdk()
            .files(
                Stubs.appError,
                kotlin(
                    "src/com/example/ProfilePane.kt",
                    """
                    package com.example

                    class Snackbar(val message: Int)

                    fun ProfilePane(snackbar: Snackbar) = snackbar.message
                    """,
                ).indented(),
                kotlin(
                    "src/com/example/ProfileSideEffects.kt",
                    """
                    package com.example

                    import com.example.domain.AppError

                    fun log(error: AppError, throwable: Throwable) = error.message + throwable.message
                    """,
                ).indented(),
            )
            .issues(RawErrorMessageDetector.ISSUE)
            .run()
            .expectClean()
    }
}
