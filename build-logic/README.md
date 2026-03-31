# Build Logic

This module contains Gradle convention plugins that provide consistent build configuration across all modules in the monorepo. Convention plugins reduce duplication and ensure all modules follow the same standards.

## Available Plugins

### `convention.android.application`

Configures Android application modules with production-ready defaults.

**Applies:**
- `com.android.application`
- `org.jetbrains.kotlin.android`

**Configures:**
- `compileSdk`: 36
- `minSdk`: 26
- `targetSdk`: 36
- JDK toolchain: 17
- Vector drawable support library
- R8 minification and resource shrinking for release builds
- ProGuard optimization rules
- META-INF resource exclusions for packaging

**Usage:**
```kotlin
plugins {
    alias(libs.plugins.convention.android.application)
}
```

### `convention.android.library`

Configures standard Android library modules.

**Applies:**
- `com.android.library`
- `org.jetbrains.kotlin.android`
- `org.jetbrains.dokka` (documentation generation)

**Configures:**
- `compileSdk`: 36
- `minSdk`: 26
- JDK toolchain: 17
- Consumer ProGuard rules
- Standard test instrumentation runner

**Usage:**
```kotlin
plugins {
    alias(libs.plugins.convention.android.library)
}
```

### `convention.android.feature`

Configures feature modules with MVI architecture support. This is the recommended plugin for presentation-layer modules.

**Applies:**
- `com.android.library`
- `org.jetbrains.kotlin.android`
- `org.jetbrains.kotlin.plugin.compose`
- `com.google.devtools.ksp`

**Configures:**
- `compileSdk`: 36
- `minSdk`: 26
- JDK toolchain: 17
- Jetpack Compose enabled
- Android resources for unit tests

**Auto-added Dependencies:**
- `implementation(projects.library.mvi.android)` - MVI framework
- `implementation(projects.library.designSystem)` - Design system components
- `ksp(projects.library.mvi.annotationProcessor)` - MVI code generation

**Usage:**
```kotlin
plugins {
    alias(libs.plugins.convention.android.feature)
}

// No need to manually add MVI or design system dependencies!
```

## SDK Versions

All plugins use consistent SDK versions defined in `AndroidLibraryPlugin`:

| Setting | Value |
|---------|-------|
| `compileSdk` | 36 |
| `minSdk` | 26 |
| `targetSdk` | 36 |
| JDK Version | 17 |

## Module Structure

```
build-logic/
├── convention/
│   ├── build.gradle.kts
│   └── src/main/kotlin/com/buildkt/conventions/
│       ├── AndroidApplicationPlugin.kt
│       ├── AndroidLibraryPlugin.kt
│       └── AndroidFeaturePlugin.kt
├── settings.gradle.kts
└── gradle.properties
```

## Creating New Convention Plugins

1. Create a new plugin class in `convention/src/main/kotlin/com/buildkt/conventions/`
2. Implement the `Plugin<Project>` interface
3. Register the plugin in `convention/build.gradle.kts`:

```kotlin
gradlePlugin {
    plugins {
        register("androidMyPlugin") {
            id = "convention.android.myplugin"
            implementationClass = "com.buildkt.conventions.AndroidMyPlugin"
        }
    }
}
```

4. Add to version catalog in `gradle/libs.versions.toml`:

```toml
[plugins]
convention-android-myplugin = { id = "convention.android.myplugin" }
```
