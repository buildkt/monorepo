package com.example.counter

import com.buildkt.mvi.IntentSideEffect
import com.buildkt.mvi.android.NavigationEvent

public class CounterSideEffectBuilder {
  public var add:
      IntentSideEffect<CounterUiState, CounterIntent.Add, CounterIntent, NavigationEvent>? = null

  public var increment:
      IntentSideEffect<CounterUiState, CounterIntent.Increment, CounterIntent, NavigationEvent>? =
      null

  public var loaded:
      IntentSideEffect<CounterUiState, CounterIntent.Loaded, CounterIntent, NavigationEvent>? = null

  public var resetToValue:
      IntentSideEffect<CounterUiState, CounterIntent.Reset.ToValue, CounterIntent, NavigationEvent>?
      = null

  public var resetToZero:
      IntentSideEffect<CounterUiState, CounterIntent.Reset.ToZero, CounterIntent, NavigationEvent>?
      = null
}
