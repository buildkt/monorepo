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
