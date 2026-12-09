package com.buildkt.lint

import com.android.tools.lint.checks.infrastructure.LintDetectorTest.kotlin
import com.android.tools.lint.checks.infrastructure.TestLintTask.lint
import kotlin.test.Test

class PaneInlineIoDetectorTest {

    @Test
    fun `flags withContext and stream reads in a Pane`() {
        lint()
            .allowMissingSdk()
            .files(
                Stubs.coroutines,
                Stubs.compose,
                kotlin(
                    "src/com/example/ProfilePane.kt",
                    """
                    package com.example

                    import androidx.compose.runtime.Composable
                    import java.io.File
                    import kotlinx.coroutines.Dispatchers
                    import kotlinx.coroutines.withContext

                    @Composable
                    fun ProfilePane(file: File) {
                        val bytes = file.readBytes()
                    }

                    suspend fun load(io: kotlinx.coroutines.CoroutineDispatcher) = withContext(io) { 1 }
                    """,
                ).indented(),
            )
            .issues(PaneInlineIoDetector.ISSUE)
            .run()
            .expectErrorCount(2)
            .expectContains("Move readBytes out of the Pane")
            .expectContains("Move withContext out of the Pane")
    }

    @Test
    fun `allows the same calls outside a Pane`() {
        lint()
            .allowMissingSdk()
            .files(
                Stubs.coroutines,
                kotlin(
                    "src/com/example/ProfileSideEffects.kt",
                    """
                    package com.example

                    import java.io.File
                    import kotlinx.coroutines.CoroutineDispatcher
                    import kotlinx.coroutines.withContext

                    class ProfileSideEffects(private val io: CoroutineDispatcher) {
                        suspend fun read(file: File) = withContext(io) { file.readBytes() }
                    }
                    """,
                ).indented(),
            )
            .issues(PaneInlineIoDetector.ISSUE)
            .run()
            .expectClean()
    }
}
