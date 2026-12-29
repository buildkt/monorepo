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
| JDK toolchain | 21 |

Gradle itself also runs on Java 21 (`gradle/gradle-daemon-jvm.properties`), because it loads the Detekt rules and the KSP
processor this build compiles. It finds or downloads that JDK, whatever `JAVA_HOME` is. To move to another version, change
`JDK_VERSION`, run `./gradlew updateDaemonJvm --jvm-version=<version>` and update the workflows.

Unit tests run on the JUnit Platform with Android resources available. Modules with no handwritten tests
don't fail on "no tests discovered" (see `internal/UnitTestDiscovery.kt`).

Robolectric's Android runtime (`org.robolectric:android-all-instrumented`) is resolved by Gradle, so it comes from the
Gradle cache and test JVMs never download it (`internal/RobolectricRuntime.kt`). This covers every Android module with
Robolectric in `testImplementation`, or `androidHostTest` in a multiplatform one. The versions are listed there per SDK level: update them when you upgrade
Robolectric, and add one before using a new level in `@Config(sdk = [...])`. If one is missing, the test fails with
`no artifacts found for org.robolectric:android-all-instrumented:<version>`, which is the version to add.

Every module runs [Detekt](https://detekt.dev) with the architecture rules from `:library:detekt-rules`, and no other
rules (`internal/DetektConventions.kt`). `./gradlew detekt` fails on a violation; reports go to `build/reports/detekt/`.
The rules are listed in the root `AGENTS.md` ("Machine-Verifiable Architecture Rules").

- Most of the rules need resolved types, which Detekt has only in its task for one compilation: `detektDebug` in an
  Android module, `detektMain` in a JVM one, `detektMainAndroid` and `detektMainDesktop` in a multiplatform one. Its own
  `detekt` task skips such rules without a word, so here `detekt` runs those tasks instead. Main sources only, as with
  lint.
- **Detekt resolves types for JVM and Android compilations only.** `commonMain` is covered through them, but a source set
  that only a web or iOS target uses is not. Settle that when adding such a target.
- To turn a rule off for a whole module, give it a config file: see `library/design-system/showcase/detekt.yml`.
- Detekt is a 2.0 alpha, because 1.23 can't resolve types with our Kotlin version. Its release notes say which Kotlin
  version it analyses with; that must not be older than ours by more than one minor version. When upgrading Detekt, set
  `detektKotlin` in the version catalog to match.

Android and multiplatform modules also run Android Lint for its built-in checks (`internal/LintConventions.kt`);
reports go to `build/reports/lint-results-*.{html,sarif}`. Pure Kotlin modules, backend modules and desktop
applications don't: they have no Android code, and their `lint` task is an empty one for CI to call.

- **Warnings fail too** (`warningsAsErrors`). Findings that predate this live in the module's `lint-baseline.xml`
  (only a few modules have one) and aren't reported again. To fix one, delete its entry or refresh the baseline with
  `./gradlew :module:updateLintBaseline`. Don't add new findings to a baseline to get a PR through.
- The checks that look up newer library versions online (`GradleDependency`, `NewerVersionAvailable`,
  `AndroidGradlePluginVersion`) are off: Dependabot proposes updates, and a build shouldn't start failing because a
  library shipped.

Applications build their release variant with R8 (`isMinifyEnabled`, `isShrinkResources`), using the app's
`proguard-rules.pro` and the libraries' `consumer-rules.pro`. CI's `assemble` builds it, so R8 errors fail the PR.
After adding a library that uses reflection or serialization, also run the release build on a device: a missing keep
rule usually shows only at runtime.

Every module also gets the [Dependency Analysis Gradle Plugin](https://github.com/autonomousapps/dependency-analysis-gradle-plugin)
(applied with the module graph; it's on build-logic's classpath because it must share a class loader with AGP).
`./gradlew buildHealth` writes `build/reports/dependency-analysis/build-health-report.txt`;
`./gradlew :module:projectHealth` prints one module's advice. CI prints the affected modules' advice but doesn't fail
on it yet: most of it comes from the convention plugins' shared bundles (for example biometric and credentials in
every feature).

## Plugins

| Plugin ID | Use for | Applies | Adds dependencies |
|-----------|---------|---------|-------------------|
| `convention.android.application` | `samples/*/app` launcher, showcase apps | Android application, Compose, Hilt, KSP, ktlint, Detekt | the app's `composition`; `activity-provider`, `coroutines:di`, `design-system:compose`, `mvi:android`, Hilt; `debugImplementation(ui-tooling)` |
| `convention.android.composition` | `samples/*/composition` (DI modules, nav graph) | Android library, Compose, Hilt, KSP, ktlint, Detekt, Roborazzi | the app's `domain` and `data`; `activity-provider`, `coroutines:core`, `design-system:compose`, `mvi:android`, `bundles.android.composition`; Hilt + androidx.hilt compilers; unit and screenshot test bundles |
| `convention.android.feature` | `samples/*/feature/*` (MVI screens) | Android library, Compose, Hilt, KSP, ktlint, Detekt, Roborazzi | the app's `domain`; `activity-provider`, `coroutines:core`, `design-system:compose`, `mvi:android`, `bundles.android.feature`, Hilt + Hilt Navigation Compose; `debugImplementation(ui-tooling)`; unit and screenshot test bundles |
| `convention.android.data` | `samples/*/data` (Room, remote, sync) | Android library, KSP, Kotlin serialization, Dokka, ktlint, Detekt | the app's `domain`; `coroutines:core`, `bundles.android.data`, Hilt; Room + androidx.hilt compilers; unit test bundle |
| `convention.android.library` | Android libraries under `library/` | Android library, KSP, Dokka, ktlint, Detekt | unit test bundle |
| `convention.kotlin.library` | Pure Kotlin modules (`samples/*/domain`, `coroutines:core`, `mvi:core`, `mvi:annotation*`, `detekt-rules`) | Kotlin JVM, Dokka, ktlint, Detekt | unit test bundle |
| `convention.backend.library` | `library/backend/*` (server libraries) | Kotlin JVM, Kotlin serialization, ktlint, Detekt, JUnit Platform | `kotlinx.coroutines.core`; `kotlin.test.junit5` and `kotlinx.coroutines.test` for tests |
| `convention.backend.application` | `samples/*/server` (runnable Ktor servers) | `convention.backend.library` plus `application` | the app's `api-contract`; `backend:core`, Logback at runtime; `backend:testing`, Ktor test host and client for tests |
| `convention.kmp.compose.library` | Compose Multiplatform libraries under `library/` (Android + desktop), such as the design system | Kotlin Multiplatform, AGP's `com.android.kotlin.multiplatform.library`, Compose compiler, Compose Multiplatform, Dokka, ktlint, Detekt, Android Lint, Roborazzi | `commonMain`: Compose Multiplatform runtime, foundation, UI, Material 3, resources, tooling preview; `androidMain`: Compose BOM; `commonTest`: kotlin-test, coroutines-test; `androidHostTest`: unit and screenshot test bundles |
| `convention.kmp.data` | Multiplatform `samples/*/data`, for apps with a desktop app: the Room database and Ktor client in `commonMain`, code that needs Android in `androidMain` | Kotlin Multiplatform, AGP's `com.android.kotlin.multiplatform.library`, Room, KSP, Kotlin serialization, Dokka, ktlint, Detekt, Android Lint | `commonMain`: the app's `domain` and `api-contract`; `coroutines:core`, Room, Room Paging, Paging, DataStore, Ktor client (OkHttp), `javax.inject`. `androidMain`: `bundles.android.data`, Hilt. `desktopMain`: bundled SQLite. Room compiler for each target, androidx.hilt and Hilt compilers for Android; Room testing and unit test bundle |
| `convention.kmp.feature` | Multiplatform `samples/*/feature/*`: the screen in `commonMain`, the `@MviSideEffects` class in `androidMain` | everything `convention.kmp.compose.library` applies, plus KSP (Android target only), Kotlin serialization, Roborazzi | `commonMain`: the app's `domain`; `coroutines:core`, `design-system:compose`, `mvi:annotation`, `mvi:core`, Material icons, Coil, `javax.inject`. `androidMain`: `activity-provider`, `mvi:android`, `bundles.android.feature`, Hilt + Hilt Navigation Compose. `kspAndroid`: MVI processor and Hilt compiler |
| `convention.desktop.application` | `samples/*/desktop`, the desktop showcase: the desktop (JVM) entry point and composition root | Kotlin JVM, Compose compiler, Compose Multiplatform, ktlint, Detekt | the app's `domain`; `coroutines:core`, `design-system:compose`, `mvi:core`, Compose Desktop for the current OS, Compose resources, Coil, coroutines-swing (`Dispatchers.Main`); kotlin-test, coroutines-test |
| `convention.publishing` | Libraries published to Maven Central (`mvi:*`), applied next to a library plugin | vanniktech Maven Publish: Maven Central, signing, shared POM; coordinates from the `GROUP` / `VERSION_NAME` Gradle properties, artifact ID = module name | — |
| `convention.module.graph` | The root project only | Renders the sample apps' module graph into `README.md` (`generateModuleGraph`, `checkModuleGraph`) and lists the modules a change affects (`affectedModules`); see [Module graph](#module-graph) | — |

The design system and its `showcase:shared` use `convention.kmp.compose.library`; `showcase:desktop` and
`samples/pricetrack/desktop` use `convention.desktop.application`; pricetrack's `data` uses `convention.kmp.data`. No module uses
`convention.kmp.feature` yet; see [the desktop support plan](../docs/plans/2026-12-10-desktop-support-plan.md).

- `./gradlew :module:lint` checks every source set, once per target, and so does `detekt`: `lintAndroidMain`
  covers `commonMain` and `androidMain`, `lintJvm` covers `commonMain` and `desktopMain`. A finding in shared code is
  therefore reported twice. This needs `com.android.lint` next to AGP's multiplatform plugin, which has no `lint` task
  of its own: Gradle would expand `lint` to `lintAnalyzeAndroidHostTest` and pass without checking the main sources.
- Both targets run on a JVM, so `commonMain` may still use JVM-only libraries (`javax.inject`, the plain Kotlin
  modules). That ends when a web or iOS target is added.
- `convention.desktop.application` generates a `BuildConfig` from the constants a module gives `generateBuildConfig`, as
  AGP does for Android. Read their values with `localSetting(property, environmentVariable)`, which any build script can
  use.

- `./gradlew :module:test` runs both targets' tests: `testAndroidHostTest` (with the screenshot tests) and
  `desktopTest`. The convention registers it, because CI runs `test` in every module and the multiplatform plugin only
  has `allTests`.

Compose resources (`src/commonMain/composeResources/`) generate an internal `Res` class in `<namespace>.resources`,
for example `com.buildkt.pricetrack.feature.supermarketlist.resources.Res`. Without that convention, Compose would name
the package after the checkout folder. ktlint skips `build/generated/`, where `Res` and its helpers are generated.

The composition, feature and multiplatform library plugins also generate Roborazzi screenshot tests from every `@Preview` in the
module's namespace package (including private previews), with snapshots in the module's `snapshots/` folder.
The generated tests are JUnit 4, so the plugins add the JUnit Vintage engine; without it they compile but are not executed.

## Module graph

Every convention plugin registers an `assertModuleGraph` task (part of `check`). It fails if the module declares a
project dependency, in any configuration including tests and KSP, that breaks the layer rules. A module's layer comes
from its path (`internal/ModuleGraphRules.kt`):

| Layer | Path | May depend on |
|-------|------|---------------|
| app | `:samples:<app>:app` | composition, library |
| composition | `:samples:<app>:composition`, `:samples:<app>:desktop` (the desktop app is its own composition root) | feature, data, domain, library |
| feature | `:samples:<app>:feature:<screen>` | domain, library |
| data | `:samples:<app>:data` | domain, api-contract, library |
| domain | `:samples:<app>:domain` | library |
| api-contract | `:samples:<app>:api-contract` | nothing (it is a leaf) |
| server | `:samples:<app>:server` | api-contract, backend library |
| library | `:library:…` (Android and Kotlin) | library |
| backend library | `:library:backend:<name>` | backend library |

Android and backend libraries never depend on each other, and no module depends on a server. Every module runs
`:library:detekt-rules` through `detektPlugins`, which is a build tool and not a dependency of its code.

Sample modules may only depend on modules of their own app, and a module outside these paths is rejected.
Each module checks only its own dependencies, so there's no cross-project configuration.

`convention.module.graph` (applied by the root project) collects the verified edges and renders the sample apps'
graph as Mermaid into the root `README.md`:

- `./gradlew generateModuleGraph` rewrites the graph between the README's `module-graph` markers.
- `./gradlew checkModuleGraph` fails if that graph is stale. CI runs it together with `assertModuleGraph`.
- `./gradlew affectedModules [-PaffectedBase=origin/main]` writes the modules changed since the merge base with
  that ref (uncommitted and untracked files included), plus every module that depends on them, to
  `build/affected-modules.txt`. A change to the build itself (`build-logic/`, `gradle/`, the root build files,
  `.github/workflows/build.yml`) writes `ALL`; files outside every module, such as docs, affect nothing.
  Pull-request CI runs ktlint, Detekt, lint, tests and assemble only in those modules
  (`.github/scripts/affected-gradle.sh`); pushes to `main` check everything.

The rules, the renderer and the affected-module mapping are unit-tested: `./gradlew :build-logic:convention:test`.

## Module recipes

Copy the pattern of a sibling module in `samples/pricetrack`. Use the version catalog for every plugin and
dependency; don't hardcode versions.

The layer plugins wire a sample app's own modules by convention, walking up from the module to the app folder
(`samples/<app>`):

| Module | Gets automatically |
|--------|--------------------|
| `feature/<screen>` | `domain` |
| `data` | `domain` |
| `composition` | `domain`, `data` |
| `app` | `composition` |

So a module's build file only states what is specific to it. Don't re-declare anything from the plugin table
above.

### Feature module (`samples/<app>/feature/<screen>`)

```kotlin
plugins {
    alias(libs.plugins.convention.android.feature)
    alias(libs.plugins.kotlin.parcelize) // only if the screen has saved-state results
}

android {
    namespace = "com.buildkt.<app>.feature.<screen>"
}
```

Add a `dependencies { }` block only for libraries this one screen needs (for example a chart library).
A feature module depends on `domain` only, never on `data` or another feature.

### Domain module (`samples/<app>/domain`)

Pure Kotlin, no `android { }` block:

```kotlin
plugins {
    alias(libs.plugins.convention.kotlin.library)
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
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
```

### Composition module (`samples/<app>/composition`)

Owns the Hilt modules and the navigation graph, and is the only module that sees `data` and every feature.
Features are listed explicitly, so this file reads as the list of screens the app is made of:

```kotlin
plugins {
    alias(libs.plugins.convention.android.composition)
}

android {
    namespace = "com.buildkt.<app>.composition"
}

dependencies {
    implementation(projects.samples.<app>.feature.<screen>)
}
```

### App module (`samples/<app>/app`)

A thin launcher; the plugin adds `composition`, Hilt and the release build type defaults:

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
    ksp(libs.hilt.compiler) // androidx.hilt, needed for HiltWorkerFactory (WorkManager sync)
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
