package com.buildkt.mvi

import com.tschuchort.compiletesting.JvmCompilationResult
import com.tschuchort.compiletesting.KotlinCompilation
import com.tschuchort.compiletesting.SourceFile
import com.tschuchort.compiletesting.configureKsp
import com.tschuchort.compiletesting.kspSourcesDir
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi

/**
 * Runs the processor on small `@MviScreen` sources and compares every generated file with its snapshot under
 * `src/test/resources/snapshots/<case>/`. When a generator change is intended, rewrite the snapshots with
 * `./gradlew :library:mvi:annotation-processor:test -PupdateSnapshots` and review their diff like any other code.
 *
 * Only the processor's own errors count. The generated code needs Android, Compose and Hilt, which this JVM module
 * doesn't have, so the compilation that follows KSP fails here; the samples compile that code for real.
 */
@OptIn(ExperimentalCompilerApi::class)
class MviGeneratorSnapshotTest {

    private val counterModel = SourceFile.kotlin(
        "CounterModel.kt",
        """
        package com.example.counter

        data class CounterUiState(val count: Int = 0)

        sealed interface CounterIntent {
            data object Increment : CounterIntent
            data class Add(val amount: Int) : CounterIntent
            data class Loaded(val count: Int) : CounterIntent

            sealed interface Reset : CounterIntent {
                data object ToZero : Reset
                data class ToValue(val value: Int) : Reset
            }
        }
        """.trimIndent(),
    )

    @Test
    fun `screen with navigation, nav arguments, a reducer, side effects and a stream`() = assertSnapshot(
        case = "counter",
        counterModel,
        SourceFile.kotlin(
            "CounterPane.kt",
            """
            package com.example.counter

            import com.buildkt.mvi.MviScreen
            import com.buildkt.mvi.MviReducer
            import com.buildkt.mvi.MviSideEffects
            import com.buildkt.mvi.MviStream
            import com.buildkt.mvi.NavArgument
            import com.buildkt.mvi.Reducer
            import com.buildkt.mvi.StateStream
            import kotlinx.coroutines.flow.Flow
            import kotlinx.coroutines.CoroutineScope
            import kotlinx.coroutines.flow.StateFlow
            import kotlinx.coroutines.flow.map

            @MviScreen(uiState = CounterUiState::class, intent = CounterIntent::class)
            fun CounterPane(
                state: CounterUiState,
                onIntent: (CounterIntent) -> Unit,
                @NavArgument counterId: String,
                @NavArgument label: String? = null,
                @MviStream(CounterTicks::class) ticks: Flow<Int>,
            ) = Unit

            @MviSideEffects(uiState = CounterUiState::class)
            class CounterSideEffectsImpl

            @MviReducer
            val CounterReducer: Reducer<CounterUiState, CounterIntent> = Reducer { state, _ -> state }

            class CounterTicks : StateStream<CounterUiState, Int> {
                override fun open(state: StateFlow<CounterUiState>, scope: CoroutineScope) = state.map { it.hashCode() }
            }
            """.trimIndent(),
        ),
    )

    @Test
    fun `screen with a required initial state and no navigation`() = assertSnapshot(
        case = "counter-initial-state",
        counterModel,
        SourceFile.kotlin(
            "CounterPane.kt",
            """
            package com.example.counter

            import com.buildkt.mvi.MviScreen

            @MviScreen(
                uiState = CounterUiState::class,
                intent = CounterIntent::class,
                requiresInitialState = true,
                generateNavigation = false,
            )
            fun CounterPane(state: CounterUiState, onIntent: (CounterIntent) -> Unit) = Unit
            """.trimIndent(),
        ),
    )

    @Test
    fun `a pane without a state parameter is an error`() {
        val (result, _) = runProcessor(
            counterModel,
            SourceFile.kotlin(
                "CounterPane.kt",
                """
                package com.example.counter

                import com.buildkt.mvi.MviScreen

                @MviScreen(uiState = CounterUiState::class, intent = CounterIntent::class)
                fun CounterPane(onIntent: (CounterIntent) -> Unit) = Unit
                """.trimIndent(),
            ),
        )

        assertTrue(
            result.kspErrors().any { "must have a 'state' parameter" in it },
            "Expected the missing-state error, got:\n${result.kspErrors()}",
        )
    }

    @Test
    fun `a nav argument a route can't carry is an error`() {
        val (result, _) = runProcessor(
            counterModel,
            SourceFile.kotlin(
                "CounterPane.kt",
                """
                package com.example.counter

                import com.buildkt.mvi.MviScreen
                import com.buildkt.mvi.NavArgument

                @MviScreen(uiState = CounterUiState::class, intent = CounterIntent::class)
                fun CounterPane(state: CounterUiState, onIntent: (CounterIntent) -> Unit, @NavArgument state2: CounterUiState) = Unit
                """.trimIndent(),
            ),
        )

        assertTrue(
            result.kspErrors().any {
                "@NavArgument 'state2'" in it &&
                    "must be a String, Int, Long, Float or Boolean" in it
            },
            "Expected the unsupported-argument error, got:\n${result.kspErrors()}",
        )
    }

    @Test
    fun `a stream class that isn't a StateStream is an error`() {
        val (result, _) = runProcessor(
            counterModel,
            SourceFile.kotlin(
                "CounterPane.kt",
                """
                package com.example.counter

                import com.buildkt.mvi.MviScreen
                import com.buildkt.mvi.MviStream
                import kotlinx.coroutines.flow.Flow

                @MviScreen(uiState = CounterUiState::class, intent = CounterIntent::class)
                fun CounterPane(
                    state: CounterUiState,
                    onIntent: (CounterIntent) -> Unit,
                    @MviStream(NotAStream::class) ticks: Flow<Int>,
                ) = Unit

                class NotAStream
                """.trimIndent(),
            ),
        )

        assertTrue(
            result.kspErrors().any { "@MviStream 'ticks'" in it && "doesn't implement StateStream" in it },
            "Expected the not-a-StateStream error, got:\n${result.kspErrors()}",
        )
    }

    @Test
    fun `two reducers for one screen is an error`() {
        val (result, _) = runProcessor(
            counterModel,
            SourceFile.kotlin(
                "CounterPane.kt",
                """
                package com.example.counter

                import com.buildkt.mvi.MviReducer
                import com.buildkt.mvi.MviScreen
                import com.buildkt.mvi.Reducer

                @MviScreen(uiState = CounterUiState::class, intent = CounterIntent::class)
                fun CounterPane(state: CounterUiState, onIntent: (CounterIntent) -> Unit) = Unit

                @MviReducer
                val CounterReducer: Reducer<CounterUiState, CounterIntent> = Reducer { state, _ -> state }

                @MviReducer
                val OtherCounterReducer: Reducer<CounterUiState, CounterIntent> = Reducer { state, _ -> state }
                """.trimIndent(),
            ),
        )

        assertTrue(
            result.kspErrors().any { "More than one @MviReducer" in it && "OtherCounterReducer" in it },
            "Expected the duplicate-reducer error, got:\n${result.kspErrors()}",
        )
    }

    private fun runProcessor(vararg sources: SourceFile): Pair<JvmCompilationResult, File> {
        val compilation = KotlinCompilation().apply {
            this.sources = sources.toList()
            inheritClassPath = true
            configureKsp {
                symbolProcessorProviders += MviScaffoldingProcessorProvider()
            }
        }
        return compilation.compile() to compilation.kspSourcesDir
    }

    /** The errors the processor logged. KSP prefixes them with `[ksp]`, unlike the compiler's own errors. */
    private fun JvmCompilationResult.kspErrors(): List<String> =
        messages.lines().filter { it.startsWith("e: [ksp]") }

    private fun assertSnapshot(case: String, vararg sources: SourceFile) {
        val (result, generatedDir) = runProcessor(*sources)
        assertEquals(emptyList(), result.kspErrors(), "The processor reported errors")

        val generated = generatedDir.readTree()
        assertTrue(generated.isNotEmpty(), "The processor generated nothing")
        val snapshotDir = File(SNAPSHOTS, case)

        if (System.getProperty("mvi.updateSnapshots").toBoolean()) {
            snapshotDir.deleteRecursively()
            generated.forEach { (path, text) -> File(snapshotDir, path).apply { parentFile.mkdirs() }.writeText(text) }
            return
        }

        val expected = snapshotDir.readTree()
        if (expected.isEmpty()) fail("No snapshot for '$case'; run the tests with -PupdateSnapshots to record one")
        assertEquals(expected.keys, generated.keys, "Generated files differ from the snapshot of '$case'")
        expected.forEach { (path, text) ->
            assertEquals(text, generated.getValue(path), "$path differs from its snapshot; see the class KDoc")
        }
    }

    /** Every file under this directory, by path relative to it, with line endings normalized for Windows checkouts. */
    private fun File.readTree(): Map<String, String> =
        walkTopDown()
            .filter { it.isFile }
            .associate { it.relativeTo(this).invariantSeparatorsPath to it.readText().replace("\r\n", "\n") }
            .toSortedMap()

    private companion object {
        val SNAPSHOTS = File("src/test/resources/snapshots")
    }
}
