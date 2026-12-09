package com.buildkt.lint

import com.android.tools.lint.checks.infrastructure.LintDetectorTest.kotlin
import com.android.tools.lint.checks.infrastructure.TestLintTask.lint
import kotlin.test.Test

class InjectedDispatcherDetectorTest {

    @Test
    fun `flags IO, Main and Default`() {
        lint()
            .allowMissingSdk()
            .files(
                Stubs.coroutines,
                kotlin(
                    """
                    package com.example

                    import kotlinx.coroutines.Dispatchers

                    class Repository {
                        val io = Dispatchers.IO
                        val main = Dispatchers.Main.immediate
                        val default = Dispatchers.Default
                    }
                    """,
                ).indented(),
            )
            .issues(InjectedDispatcherDetector.ISSUE)
            .run()
            .expectErrorCount(3)
            .expectContains("Use an injected @IoDispatcher CoroutineDispatcher instead of Dispatchers.IO")
            .expectContains("Use an injected @MainDispatcher CoroutineDispatcher instead of Dispatchers.Main")
            .expectContains("Use an injected @DefaultDispatcher CoroutineDispatcher instead of Dispatchers.Default")
    }

    @Test
    fun `flags a static import`() {
        lint()
            .allowMissingSdk()
            .files(
                Stubs.coroutines,
                kotlin(
                    """
                    package com.example

                    import kotlinx.coroutines.Dispatchers.IO

                    class Repository {
                        val io = IO
                    }
                    """,
                ).indented(),
            )
            .issues(InjectedDispatcherDetector.ISSUE)
            .run()
            .expectErrorCount(1)
    }

    @Test
    fun `allows injected dispatchers, Unconfined and a suppressed provider`() {
        lint()
            .allowMissingSdk()
            .files(
                Stubs.coroutines,
                kotlin(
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
                    """,
                ).indented(),
            )
            .issues(InjectedDispatcherDetector.ISSUE)
            .run()
            .expectClean()
    }
}
