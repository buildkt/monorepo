package com.example.counter

import com.buildkt.mvi.Middleware
import com.buildkt.mvi.Reducer
import com.buildkt.mvi.TimeTravelDebuggerConfig
import kotlin.Unit
import kotlin.collections.MutableList

public class CounterConfig {
  public var reducer: Reducer<CounterUiState, CounterIntent> = Reducer { state, _ -> state }

  public var initialState: CounterUiState? = null

  public val middlewares: MutableList<Middleware<CounterUiState, CounterIntent>> = mutableListOf()

  public var timeTravelDebugging: TimeTravelDebuggerConfig<CounterUiState, CounterIntent>? = null

  private lateinit var dslSideEffects: CounterDslSideEffectMap

  public fun initialState(state: CounterUiState) {
    this.initialState = state
  }

  public fun sideEffects(block: CounterSideEffectBuilder.() -> Unit) {
    val builder = CounterSideEffectBuilder()
    builder.block()
    this.dslSideEffects = CounterDslSideEffectMap(add = builder.add, increment = builder.increment, loaded = builder.loaded, resetToValue = builder.resetToValue, resetToZero = builder.resetToZero)
  }

  public fun timeTravelDebugging(block: TimeTravelDebuggerConfig<CounterUiState, CounterIntent>.() -> Unit) {
    timeTravelDebugging = TimeTravelDebuggerConfig<CounterUiState, CounterIntent>().apply(block)
    timeTravelDebugging?.createMiddleware()?.let { middleware -> middlewares += middleware }
  }

  public fun getSideEffects(): CounterDslSideEffectMap? = if (::dslSideEffects.isInitialized) dslSideEffects else null
}
