package com.fabrik.di;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import kotlinx.coroutines.MainCoroutineDispatcher;

@ScopeMetadata
@QualifierMetadata("com.fabrik.di.MainDispatcher")
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class DispatchersModule_ProvideMainDispatcherFactory implements Factory<MainCoroutineDispatcher> {
  private final DispatchersModule module;

  public DispatchersModule_ProvideMainDispatcherFactory(DispatchersModule module) {
    this.module = module;
  }

  @Override
  public MainCoroutineDispatcher get() {
    return provideMainDispatcher(module);
  }

  public static DispatchersModule_ProvideMainDispatcherFactory create(DispatchersModule module) {
    return new DispatchersModule_ProvideMainDispatcherFactory(module);
  }

  public static MainCoroutineDispatcher provideMainDispatcher(DispatchersModule instance) {
    return Preconditions.checkNotNullFromProvides(instance.provideMainDispatcher());
  }
}
