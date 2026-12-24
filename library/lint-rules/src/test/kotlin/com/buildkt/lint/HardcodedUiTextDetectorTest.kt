package com.buildkt.lint

import com.android.tools.lint.checks.infrastructure.LintDetectorTest.kotlin
import com.android.tools.lint.checks.infrastructure.TestFile
import com.android.tools.lint.checks.infrastructure.TestLintTask.lint
import kotlin.test.Test

class HardcodedUiTextDetectorTest {

    private val stubs: Array<TestFile> = arrayOf(Stubs.compose, Stubs.material, Stubs.preview, Stubs.resources)

    @Test
    fun `flags literals passed to text parameters in a Pane`() {
        lint()
            .allowMissingSdk()
            .files(
                *stubs,
                kotlin(
                    "src/com/example/LoginPane.kt",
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
                        TextField(value = name, onValueChange = {}, label = "Email")
                        Icon(imageVector = null, contentDescription = "Close")
                    }
                    """,
                ).indented(),
            )
            .issues(HardcodedUiTextDetector.ISSUE)
            .run()
            .expectErrorCount(4)
            .expectContains("Panes must not hard-code user-facing text")
    }

    @Test
    fun `allows resources, previews, keys and non-text literals in a Pane`() {
        lint()
            .allowMissingSdk()
            .files(
                *stubs,
                kotlin(
                    "src/com/example/LoginPane.kt",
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
                        Box(contentKey = "product")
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
                ).indented(),
            )
            .issues(HardcodedUiTextDetector.ISSUE)
            .run()
            .expectClean()
    }

    @Test
    fun `allows multiplatform resources in a Pane and points to them`() {
        lint()
            .allowMissingSdk()
            .files(
                *stubs,
                *Stubs.multiplatformResources,
                kotlin(
                    "src/com/example/LoginPane.kt",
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
                ).indented(),
            )
            .issues(HardcodedUiTextDetector.ISSUE)
            .run()
            .expectErrorCount(1)
            .expectContains("\"Welcome back\"")
            .expectContains("Res.string.… in multiplatform code")
    }

    @Test
    fun `flags text literals in a Reducer but not developer messages`() {
        lint()
            .allowMissingSdk()
            .files(
                kotlin(
                    "src/com/example/LoginReducer.kt",
                    """
                    package com.example

                    data class LoginUiState(val title: String = "", val error: String? = null)

                    class LoginReducer {
                        fun reduce(state: LoginUiState, failed: Boolean): LoginUiState {
                            require(!failed || state.title.isEmpty()) { "Title must be cleared before failing" }
                            if (failed && state.error != null) error("Unexpected state ${'$'}state")
                            return if (failed) state.copy(error = "Login failed") else state.copy(title = "")
                        }
                    }
                    """,
                ).indented(),
            )
            .issues(HardcodedUiTextDetector.ISSUE)
            .run()
            .expectErrorCount(1)
            .expectContains("Reducers must not hard-code user-facing text")
            .expectContains("\"Login failed\"")
    }

    @Test
    fun `ignores other files`() {
        lint()
            .allowMissingSdk()
            .files(
                *stubs,
                kotlin(
                    "src/com/example/LoginSideEffects.kt",
                    """
                    package com.example

                    class LoginSideEffects {
                        val emailPattern = "[a-z]+@[a-z]+"
                    }
                    """,
                ).indented(),
            )
            .issues(HardcodedUiTextDetector.ISSUE)
            .run()
            .expectClean()
    }
}
