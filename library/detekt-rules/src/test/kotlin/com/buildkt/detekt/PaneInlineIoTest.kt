package com.buildkt.detekt

import dev.detekt.api.Config
import kotlin.test.Test
import kotlin.test.assertEquals

class PaneInlineIoTest {

    private val rule = PaneInlineIo(Config.empty)

    @Test
    fun `flags withContext and stream reads in a Pane`() {
        val findings = rule.lint(
            "ProfilePane.kt",
            """
            package com.example

            import androidx.compose.runtime.Composable
            import java.io.File
            import kotlinx.coroutines.withContext

            @Composable
            fun ProfilePane(file: File) {
                val bytes = file.readBytes()
            }

            suspend fun load(io: kotlinx.coroutines.CoroutineDispatcher) = withContext(io) { 1 }
            """,
            Stubs.COROUTINES,
            Stubs.COMPOSE,
        )

        assertEquals(
            listOf(
                "Move `readBytes` out of the Pane: do I/O and thread switching in the screen's SideEffects",
                "Move `withContext` out of the Pane: do I/O and thread switching in the screen's SideEffects",
            ),
            findings.map { it.message },
        )
    }

    @Test
    fun `allows the same calls outside a Pane`() {
        val findings = rule.lint(
            "ProfileSideEffects.kt",
            """
            package com.example

            import java.io.File
            import kotlinx.coroutines.CoroutineDispatcher
            import kotlinx.coroutines.withContext

            class ProfileSideEffects(private val io: CoroutineDispatcher) {
                suspend fun read(file: File) = withContext(io) { file.readBytes() }
            }
            """,
            Stubs.COROUTINES,
        )

        assertEquals(emptyList(), findings.flagged)
    }

    @Test
    fun `allows the same calls in a preview`() {
        val findings = rule.lint(
            "ProfilePane.kt",
            """
            package com.example

            import androidx.compose.runtime.Composable
            import androidx.compose.ui.tooling.preview.Preview
            import java.io.File

            @Preview
            @Composable
            fun ProfilePanePreview() {
                File("sample.txt").readText()
            }
            """,
            Stubs.COMPOSE,
            Stubs.PREVIEW,
        )

        assertEquals(emptyList(), findings.flagged)
    }
}
