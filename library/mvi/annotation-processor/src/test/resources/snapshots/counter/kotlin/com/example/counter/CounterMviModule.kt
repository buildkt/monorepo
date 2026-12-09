package com.example.counter

import dagger.Binds
import dagger.Module
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
public abstract class CounterMviModule {
  @Binds
  public abstract fun bindSideEffectMap(`impl`: CounterSideEffectsImpl): CounterSideEffectMap
}

@EntryPoint
@InstallIn(SingletonComponent::class)
public interface CounterEntryPoint {
  public fun getCounterSideEffectMap(): CounterSideEffectMap
}
