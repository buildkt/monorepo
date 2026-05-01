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

## Module configuration guide

Use the **version catalog** (`gradle/libs.versions.toml`) for plugins and dependencies (`libs.plugins.*`, `libs.*`). Do not hardcode dependency versions in module scripts.

### Standalone application (`apps/showcase-app`, `apps/playground`)

Ships as an APK. Use `convention.android.application`, then declare anything the convention does not apply for you (Compose, Hilt, KSP, etc.):

```kotlin
plugins {
    alias(libs.plugins.convention.android.application)
    alias(libs.plugins.hilt)          // if needed
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "com.example.app"
    defaultConfig {
        applicationId = "com.example.app"
        versionCode = 1
        versionName = "1.0"
    }
    buildTypes {
        release {
            // Convention enables minify + shrink for release; turn off here if this APK is a dev aggregator.
            isMinifyEnabled = false
            isShrinkResources = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
    buildFeatures { compose = true }
}
```

Point `proguardFiles` at a `proguard-rules.pro` in the module (see `apps/showcase-app/proguard-rules.pro` for a baseline: line numbers, Room, Hilt, MVI).

### Composable app graph (`apps/*/app/` — habit, electronics, supermarket, railguide)

These modules are **Android libraries** wired into showcase/playground, not standalone applications. They correctly use `convention.android.library` (not `convention.android.application`).

Add a **`consumer-rules.pro`** in the same directory as `build.gradle.kts`. `convention.android.library` already registers `consumerProguardFiles("consumer-rules.pro")`; the file must exist so R8 picks up rules when a minified app depends on the module. Use the same keep rules you would put in an app `proguard-rules.pro` (Room, Hilt, MVI, etc.).

### Feature module (`apps/*/feature/*`, `apps/restaurants`, `template/feature/*`)

Presentation / Compose / MVI screens:

```kotlin
plugins {
    alias(libs.plugins.convention.android.feature)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.roborazzi)   // optional, for preview snapshot tests
}
```

Do **not** re-declare `implementation(projects.library.mvi.android)`, `implementation(projects.library.designSystem)`, or `ksp(projects.library.mvi.annotationProcessor)`; the feature convention adds them. Keep extra deps (e.g. `design-system-bootstrap`, Room, Coil) as needed.

### Domain module (`apps/*/domain`, `template/domain`)

Pure Kotlin only — **no** Android plugin or `android { }` block:

```kotlin
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.ktlint)
}

dependencies {
    implementation(libs.kotlinx.coroutines.core) // example
}
```

Domain keep rules for R8, if needed, should live in a **dependent Android module’s** `consumer-rules.pro` (e.g. `:template:data` carries rules for `com.buildkt.feature.domain.**`).

### Data module (`apps/*/data`, `template/data`)

```kotlin
plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.ksp)   // Room, etc.
    alias(libs.plugins.ktlint)
}
```

### Samples (`samples/*`)

Typically `convention.android.library` + Compose + KSP + ktlint + Roborazzi (see existing modules). They are not feature-convention modules unless you intentionally add `convention.android.feature`.

### Roborazzi

- Set **`packages`** to the package(s) that contain `@Preview` composables you want generated tests for.
- Set **`outputDir`** to `file("src/test/snapshots")` so outputs stay under `src/test/` (ignored or committed per team policy).

### Test dependencies

Prefer catalog coordinates, for example:

- `testImplementation(libs.junit)`
- `testImplementation(libs.kotlin.test.junit5)` with `testOptions { unitTests.all { it.useJUnitPlatform() } }` for reducer-style tests
- `testImplementation(libs.kotlinx.coroutines.test)` when testing coroutines
- `testImplementation(libs.mockk)` when mocking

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
