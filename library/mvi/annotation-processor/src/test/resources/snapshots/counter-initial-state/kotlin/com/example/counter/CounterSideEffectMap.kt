package com.example.counter

import com.buildkt.mvi.IntentSideEffect
import com.buildkt.mvi.SideEffect
import com.buildkt.mvi.SideEffectMap
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.boundTo
import kotlin.Suppress

public abstract class CounterSideEffectMap : SideEffectMap<CounterUiState, CounterIntent, NavigationEvent> {
  public open val add:
      IntentSideEffect<CounterUiState, CounterIntent.Add, CounterIntent, NavigationEvent>? = null

  public open val increment:
      IntentSideEffect<CounterUiState, CounterIntent.Increment, CounterIntent, NavigationEvent>? =
      null

  public open val loaded:
      IntentSideEffect<CounterUiState, CounterIntent.Loaded, CounterIntent, NavigationEvent>? = null

  public open val resetToValue:
      IntentSideEffect<CounterUiState, CounterIntent.Reset.ToValue, CounterIntent, NavigationEvent>?
      = null

  public open val resetToZero:
      IntentSideEffect<CounterUiState, CounterIntent.Reset.ToZero, CounterIntent, NavigationEvent>?
      = null

  @Suppress("REDUNDANT_ELSE_IN_WHEN")
  override fun `get`(intent: CounterIntent): SideEffect<CounterUiState, CounterIntent, NavigationEvent>? = when (intent) {
    is CounterIntent.Add -> add?.boundTo(intent)
    is CounterIntent.Increment -> increment?.boundTo(intent)
    is CounterIntent.Loaded -> loaded?.boundTo(intent)
    is CounterIntent.Reset.ToValue -> resetToValue?.boundTo(intent)
    is CounterIntent.Reset.ToZero -> resetToZero?.boundTo(intent)
    else -> null
  }
}
