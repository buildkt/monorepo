# Build Logic

Gradle convention plugins that give every module in the monorepo the same build configuration.
Each layer of a sample app has its own plugin, so a module's `plugins { }` block states what the module *is*.

Plugin sources live in `convention/src/main/kotlin/com/buildkt/conventions/`; IDs are registered in
`convention/build.gradle.kts` and exposed through the version catalog (`libs.plugins.convention.*`).

## Shared configuration

Every Android plugin sets the values in `internal/AndroidConfiguration.kt`:

| Setting | Value |
|---------|-------|
| `compileSdk` | 37 (minor API level 2) |
| `minSdk` | 26 |
| `targetSdk` (applications) | 37 |
| JDK toolchain | 17 |

Unit tests run on the JUnit Platform with Android resources available. Modules with no handwritten tests
don't fail on "no tests discovered" (see `internal/UnitTestDiscovery.kt`).

## Plugins

| Plugin ID | Use for | Applies | Adds dependencies |
|-----------|---------|---------|-------------------|
| `convention.android.application` | `samples/*/app` launcher, showcase apps | Android application, Compose, Hilt, KSP, ktlint | `activity-provider`, `coroutines:di`, `design-system:compose`, `mvi:android` |
| `convention.android.composition` | `samples/*/composition` (DI modules, nav graph) | Android library, Compose, Hilt, KSP, ktlint, Roborazzi | `coroutines:core`, `design-system:compose`, `mvi:android`; `ksp(mvi:annotation-processor)` |
| `convention.android.feature` | `samples/*/feature/*` (MVI screens) | Android library, Compose, Hilt, KSP, ktlint, Roborazzi | `activity-provider`, `coroutines:core`, `design-system:compose`, `mvi:android`, Hilt + Hilt Navigation Compose; `ksp(mvi:annotation-processor)`, `ksp(hilt-android-compiler)` |
| `convention.android.data` | `samples/*/data` (Room, remote, sync) | Android library, KSP, Kotlin serialization, Dokka, ktlint | `coroutines:core` |
| `convention.android.library` | Android libraries under `library/` | Android library, KSP, Dokka, ktlint | — |
| `convention.kotlin.library` | Pure Kotlin modules (`samples/*/domain`, `coroutines:core`, `architecture-rules`) | Kotlin JVM, Dokka, ktlint | — |

The composition and feature plugins also generate Roborazzi screenshot tests from every `@Preview` in the
module's namespace package (including private previews), with snapshots in the module's `snapshots/` folder.
The generated tests are JUnit 4, so they only run once the JUnit Vintage engine is on the test runtime
classpath; until then they compile but are not executed.

## Module recipes

Copy the pattern of a sibling module in `samples/pricetrack`. Use the version catalog for every plugin and
dependency; don't hardcode versions.

### Feature module (`samples/<app>/feature/<screen>`)

```kotlin
plugins {
    alias(libs.plugins.convention.android.feature)
    alias(libs.plugins.kotlin.parcelize) // if the screen has saved-state results
}

android {
    namespace = "com.buildkt.<app>.feature.<screen>"
}

dependencies {
    implementation(libs.bundles.android.feature)
    implementation(projects.samples.<app>.domain)
    debugImplementation(libs.androidx.ui.tooling)
    testImplementation(libs.bundles.test.unit)
}
```

Don't re-declare MVI, design system, coroutines or Hilt dependencies: the plugin adds them.
A feature module depends on `domain` only, never on `data` or another feature.

### Domain module (`samples/<app>/domain`)

Pure Kotlin, no `android { }` block:

```kotlin
plugins {
    alias(libs.plugins.convention.kotlin.library)
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
    testImplementation(libs.bundles.test.unit)
}
```

### Data module (`samples/<app>/data`)

```kotlin
plugins {
    alias(libs.plugins.convention.android.data)
}

android {
    namespace = "com.buildkt.<app>.data"
}

dependencies {
    implementation(libs.bundles.android.data)
    implementation(libs.hilt.android)
    implementation(projects.samples.<app>.domain)
    ksp(libs.room.compiler)
    ksp(libs.hilt.compiler)
    testImplementation(libs.bundles.test.unit)
}
```

### Composition module (`samples/<app>/composition`)

Owns the Hilt modules and the navigation graph, and is the only module that sees `data` and every feature:

```kotlin
plugins {
    alias(libs.plugins.convention.android.composition)
}

android {
    namespace = "com.buildkt.<app>.composition"
}

dependencies {
    implementation(libs.bundles.android.composition)
    implementation(projects.samples.<app>.data)
    implementation(projects.samples.<app>.domain)
    implementation(projects.samples.<app>.feature.<screen>)
    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)
}
```

### App module (`samples/<app>/app`)

A thin launcher that depends on `composition`:

```kotlin
plugins {
    alias(libs.plugins.convention.android.application)
}

android {
    namespace = "com.buildkt.<app>"
    defaultConfig {
        applicationId = "com.buildkt.<app>"
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation(libs.bundles.android.app)
    implementation(projects.samples.<app>.composition)
    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler) // androidx.hilt, needed for @HiltWorker (WorkManager sync)
}
```

Register every new module in `settings.gradle.kts`.

## Creating a new convention plugin

1. Add a `Plugin<Project>` class in `convention/src/main/kotlin/com/buildkt/conventions/`.
2. Register it in `convention/build.gradle.kts`:

   ```kotlin
   gradlePlugin {
       plugins {
           register("androidMyPlugin") {
               id = libs.plugins.convention.android.myplugin.get().pluginId
               implementationClass = "com.buildkt.conventions.AndroidMyPlugin"
           }
       }
   }
   ```

3. Add it to `gradle/libs.versions.toml`:

   ```toml
   [plugins]
   convention-android-myplugin = { id = "convention.android.myplugin" }
   ```

4. Run `./gradlew help` (or assemble one module that uses it) to check it loads.
