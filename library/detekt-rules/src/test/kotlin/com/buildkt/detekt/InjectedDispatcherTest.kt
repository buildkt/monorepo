package com.buildkt.detekt

import dev.detekt.api.Config
import dev.detekt.test.lintWithContext
import dev.detekt.test.utils.KotlinEnvironmentContainer
import kotlin.test.Test
import kotlin.test.assertEquals

class InjectedDispatcherTest {

    private val rule = InjectedDispatcher(Config.empty)

    @Test
    fun `flags IO, Main and Default`() {
        val findings = rule.lint(
            "Repository.kt",
            """
            package com.example

            import kotlinx.coroutines.Dispatchers

            class Repository {
                val io = Dispatchers.IO
                val main = Dispatchers.Main.immediate
                val default = Dispatchers.Default
            }
            """,
            Stubs.COROUTINES,
        )

        assertEquals(
            listOf(
                "Use an injected `@IoDispatcher CoroutineDispatcher` instead of `Dispatchers.IO`",
                "Use an injected `@MainDispatcher CoroutineDispatcher` instead of `Dispatchers.Main`",
                "Use an injected `@DefaultDispatcher CoroutineDispatcher` instead of `Dispatchers.Default`",
            ),
            findings.map { it.message },
        )
    }

    @Test
    fun `flags a static import`() {
        val findings = rule.lint(
            "Repository.kt",
            """
            package com.example

            import kotlinx.coroutines.Dispatchers.IO

            class Repository {
                val io = IO
            }
            """,
            Stubs.COROUTINES,
        )

        assertEquals(listOf("IO"), findings.flagged)
    }

    @Test
    fun `allows other declarations with the same names`() {
        val findings = rule.lint(
            "Repository.kt",
            """
            package com.example

            object Dispatchers {
                val IO = 1
            }

            enum class Mode { Main, Default }

            val values = listOf(Dispatchers.IO, Mode.Main, Mode.Default)
            """,
            Stubs.COROUTINES,
        )

        assertEquals(emptyList(), findings.flagged)
    }

    @Test
    fun `allows injected dispatchers, Unconfined and a suppressed provider`() {
        // Detekt's own tester, which applies @Suppress
        val findings = rule.lintWithContext(
            KotlinEnvironmentContainer(javaSourceRoots = emptyList(), jvmClasspathRoots = listOf(stdlib)),
            """
            package com.example

            import kotlinx.coroutines.CoroutineDispatcher
            import kotlinx.coroutines.Dispatchers

            class Repository(private val io: CoroutineDispatcher) {
                val unconfined = Dispatchers.Unconfined
            }

            object DispatchersModule {
                @Suppress("InjectedDispatcher")
                fun provideIo(): CoroutineDispatcher = Dispatchers.IO
            }
            """.trimIndent(),
            Stubs.COROUTINES.trimIndent(),
        )

        assertEquals(emptyList(), findings.map { it.message })
    }
}
