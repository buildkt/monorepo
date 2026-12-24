package com.buildkt.detekt

import dev.detekt.api.Config
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class HardcodedUiTextTest {

    private val rule = HardcodedUiText(Config.empty)
    private val stubs = arrayOf(Stubs.COMPOSE, Stubs.MATERIAL, Stubs.PREVIEW, Stubs.RESOURCES)

    @Test
    fun `flags literals passed to text parameters in a Pane`() {
        val findings = rule.lint(
            "LoginPane.kt",
            """
            package com.example

            import androidx.compose.material3.Icon
            import androidx.compose.material3.Text
            import androidx.compose.material3.TextField
            import androidx.compose.runtime.Composable

            @Composable
            fun LoginPane(name: String) {
                Text("Welcome back")
                Text(text = "Hello ${'$'}name")
                Text(("Bye " + name))
                Text("${'$'}{"Nested"} ${'$'}name")
                TextField(value = name, onValueChange = {}, label = "Email")
                Icon(null, "Close")
            }
            """,
            *stubs,
        )

        assertEquals(
            listOf(
                "\"Welcome back\"",
                "\"Hello ${'$'}name\"",
                "\"Bye \"",
                "\"Nested\"",
                "\"Email\"",
                "\"Close\"",
            ),
            findings.flagged,
        )
        assertContains(findings.first().message, "Panes must not hard-code user-facing text")
    }

    @Test
    fun `allows resources, previews, keys and non-text literals in a Pane`() {
        val findings = rule.lint(
            "LoginPane.kt",
            """
            package com.example

            import androidx.compose.material3.Box
            import androidx.compose.material3.Text
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.res.stringResource
            import androidx.compose.ui.tooling.preview.Preview
            import androidx.compose.ui.tooling.preview.PreviewLightDark

            @Composable
            fun LoginPane(price: Double) {
                Text(stringResource(1))
                Text("€%.2f".format(price))
                Text(text = "")
                Text("${'$'}price €")
                Box(contentKey = "product")
                Box("product")
            }

            @Preview
            @Composable
            fun LoginPanePreview() {
                Text("Sample user")
            }

            @PreviewLightDark
            @Composable
            private fun LoginPaneDarkPreview() {
                Text(text = "Sample user")
            }
            """,
            *stubs,
        )

        assertEquals(emptyList(), findings.flagged)
    }

    @Test
    fun `allows multiplatform resources in a Pane and points to them`() {
        val findings = rule.lint(
            "LoginPane.kt",
            """
            package com.example

            import androidx.compose.material3.Text
            import androidx.compose.runtime.Composable
            import com.example.resources.Res
            import com.example.resources.login_title
            import org.jetbrains.compose.resources.stringResource

            @Composable
            fun LoginPane() {
                Text(stringResource(Res.string.login_title))
                Text("Welcome back")
            }
            """,
            *stubs,
            Stubs.MULTIPLATFORM_RESOURCES,
            Stubs.GENERATED_RES,
        )

        assertEquals(listOf("\"Welcome back\""), findings.flagged)
        assertContains(findings.single().message, "`Res.string.…` in multiplatform code")
    }

    @Test
    fun `flags text literals in a Reducer but not developer messages`() {
        val findings = rule.lint(
            "LoginReducer.kt",
            """
            package com.example

            data class LoginUiState(val title: String = "", val error: String? = null)

            @Suppress("UnusedParameter")
            class LoginReducer {
                fun reduce(state: LoginUiState, failed: Boolean): LoginUiState {
                    require(!failed || state.title.isEmpty()) { "Title must be cleared before failing" }
                    if (failed && state.error != null) error("Unexpected state ${'$'}state")
                    return if (failed) state.copy(error = "Login failed") else state.copy(title = "")
                }
            }
            """,
        )

        assertEquals(listOf("\"Login failed\""), findings.flagged)
        assertContains(findings.single().message, "Reducers must not hard-code user-facing text")
    }

    @Test
    fun `ignores other files`() {
        val findings = rule.lint(
            "LoginSideEffects.kt",
            """
            package com.example

            class LoginSideEffects {
                val emailPattern = "[a-z]+@[a-z]+"
            }
            """,
        )

        assertEquals(emptyList(), findings.flagged)
    }
}
