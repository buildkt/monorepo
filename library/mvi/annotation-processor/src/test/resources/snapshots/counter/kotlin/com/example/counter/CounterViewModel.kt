package com.example.counter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.buildkt.mvi.Middleware
import com.buildkt.mvi.Reducer
import com.buildkt.mvi.SideEffectMap
import com.buildkt.mvi.android.NavigationEvent
import java.lang.Class
import kotlin.Suppress
import kotlin.collections.List
import com.buildkt.mvi.android.ViewModel as AndroidViewModel

public class CounterViewModel(
  initialState: CounterUiState,
  reducer: Reducer<CounterUiState, CounterIntent>,
  sideEffects: SideEffectMap<CounterUiState, CounterIntent, NavigationEvent>,
  middlewares: List<Middleware<CounterUiState, CounterIntent>>,
) : AndroidViewModel<CounterUiState, CounterIntent>(initialState = initialState, reducer = reducer, sideEffects = sideEffects, middlewares = middlewares)

public class CounterViewModelFactory(
  private val initialState: CounterUiState,
  private val reducer: Reducer<CounterUiState, CounterIntent> = CounterReducer,
  private val sideEffects: SideEffectMap<CounterUiState, CounterIntent, NavigationEvent>,
  private val middlewares: List<Middleware<CounterUiState, CounterIntent>>,
) : ViewModelProvider.Factory {
  @Suppress("UNCHECKED_CAST")
  override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T = CounterViewModel(initialState = initialState, reducer = reducer, sideEffects = sideEffects, middlewares = middlewares) as T
}
