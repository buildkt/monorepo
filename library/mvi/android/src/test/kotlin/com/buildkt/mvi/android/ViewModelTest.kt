package com.buildkt.mvi.android

import com.buildkt.mvi.Reducer
import com.buildkt.mvi.SideEffectMap
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    data class TestState(val count: Int = 0)
    sealed class TestIntent {
        object Increment : TestIntent()
    }

    class TestViewModel(initialState: TestState) :
        ViewModel<TestState, TestIntent>(
            initialState = initialState,
            reducer = Reducer { state, intent ->
                when (intent) {
                    TestIntent.Increment -> state.copy(count = state.count + 1)
                }
            },
            sideEffects = SideEffectMap { null }
        )

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is correct`() = runTest {
        val viewModel = TestViewModel(TestState(5))
        assertEquals(TestState(5), viewModel.uiState.value)
    }

    @Test
    fun `onIntent updates state`() = runTest {
        val viewModel = TestViewModel(TestState(0))
        viewModel.onIntent(TestIntent.Increment)

        // Wait for coroutine in stateHolder to finish
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(TestState(1), viewModel.uiState.value)
    }
}
