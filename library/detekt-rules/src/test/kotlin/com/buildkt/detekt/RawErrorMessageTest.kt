package com.buildkt.detekt

import dev.detekt.api.Config
import kotlin.test.Test
import kotlin.test.assertEquals

class RawErrorMessageTest {

    private val rule = RawErrorMessage(Config.empty)

    @Test
    fun `flags exception and AppError messages in a Pane`() {
        val findings = rule.lint(
            "ProfilePane.kt",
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
            Stubs.COMPOSE,
            Stubs.MATERIAL,
            Stubs.APP_ERROR,
        )

        assertEquals(listOf("message", "localizedMessage", "message"), findings.flagged)
        assertEquals(
            "Don't show raw error messages: map the error type to a string resource",
            findings.first().message,
        )
    }

    @Test
    fun `flags the messages of subclasses`() {
        val findings = rule.lint(
            "ProfilePane.kt",
            """
            package com.example

            import com.example.domain.AppError
            import java.io.IOException

            class SyncException(override val message: String) : IOException(message)

            fun messages(auth: AppError.Auth, io: IOException, sync: SyncException) =
                listOf(auth.message, io.message, io.localizedMessage, sync.message)
            """,
            Stubs.APP_ERROR,
        )

        assertEquals(listOf("message", "message", "localizedMessage", "message"), findings.flagged)
    }

    @Test
    fun `allows an error mapped to a multiplatform string resource`() {
        val findings = rule.lint(
            "ProfilePane.kt",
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
            Stubs.COMPOSE,
            Stubs.MATERIAL,
            Stubs.APP_ERROR,
            Stubs.MULTIPLATFORM_RESOURCES,
            Stubs.GENERATED_RES,
        )

        assertEquals(emptyList(), findings.flagged)
    }

    @Test
    fun `allows other messages`() {
        val findings = rule.lint(
            "ProfilePane.kt",
            """
            package com.example

            class Snackbar(val message: Int)

            fun ProfilePane(snackbar: Snackbar) = snackbar.message
            """,
            Stubs.APP_ERROR,
        )

        assertEquals(emptyList(), findings.flagged)
    }

    @Test
    fun `allows error messages outside a Pane`() {
        val findings = rule.lint(
            "ProfileSideEffects.kt",
            """
            package com.example

            import com.example.domain.AppError

            fun log(error: AppError, throwable: Throwable) = error.message + throwable.message
            """,
            Stubs.APP_ERROR,
        )

        assertEquals(emptyList(), findings.flagged)
    }
}
