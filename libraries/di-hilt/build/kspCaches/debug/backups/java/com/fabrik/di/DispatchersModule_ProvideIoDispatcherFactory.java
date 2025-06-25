package com.fabrik.di;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import kotlinx.coroutines.CoroutineDispatcher;

@ScopeMetadata
@QualifierMetadata("com.fabrik.di.IoDispatcher")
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
public final class DispatchersModule_ProvideIoDispatcherFactory implements Factory<CoroutineDispatcher> {
  private final DispatchersModule module;

  public DispatchersModule_ProvideIoDispatcherFactory(DispatchersModule module) {
    this.module = module;
  }

  @Override
  public CoroutineDispatcher get() {
    return provideIoDispatcher(module);
  }

  public static DispatchersModule_ProvideIoDispatcherFactory create(DispatchersModule module) {
    return new DispatchersModule_ProvideIoDispatcherFactory(module);
  }

  public static CoroutineDispatcher provideIoDispatcher(DispatchersModule instance) {
    return Preconditions.checkNotNullFromProvides(instance.provideIoDispatcher());
  }
}
