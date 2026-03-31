# Milestone 8: Build Cleanup

## Objective
Audit convention plugin usage, verify consistent build configuration, and add missing proguard rules.

## Context
The project uses custom Gradle convention plugins for consistent configuration. This milestone ensures all modules use the appropriate plugins and have necessary build configurations.

---

## Task 8.1: Audit Convention Plugin Usage

### Available Plugins
From `build-logic/convention/`:
- `convention.android.application` - For app modules
- `convention.android.feature` - For feature modules (Compose, MVI deps)
- `convention.android.library` - For library modules

### Expected Usage

| Module Type | Expected Plugin |
|-------------|-----------------|
| `apps/*/app/` | `convention.android.application` |
| `apps/*/feature/*/` | `convention.android.feature` |
| `apps/*/domain/` | `convention.android.library` or pure Kotlin |
| `apps/*/data/` | `convention.android.library` |
| `library/*/` | `convention.android.library` |
| `samples/*/` | `convention.android.library` + compose + ksp |

### Action
1. List all `build.gradle.kts` files
2. Check each module uses the appropriate plugin
3. Document any intentional deviations

### Files to Check
```bash
# Find all build.gradle.kts files
find . -name "build.gradle.kts" -not -path "./build/*"
```

### Verification
```bash
./gradlew assemble
```

---

## Task 8.2: Verify Domain Modules Are Pure Kotlin

### Context
Domain modules should have no Android dependencies (pure Kotlin).

### Files to Check
- `apps/habit/domain/build.gradle.kts`
- `apps/electronics/domain/build.gradle.kts`
- `apps/supermarket/domain/build.gradle.kts`
- `apps/railguide/domain/build.gradle.kts`

### Expected Pattern
```kotlin
plugins {
    alias(libs.plugins.kotlin.jvm)  // NOT android
}

dependencies {
    // Only Kotlin stdlib and pure JVM libraries
    // NO android.* imports
}
```

### Action
1. Check each domain module's plugin
2. If using Android plugin, consider if it can be converted to pure Kotlin
3. Document if Android is required (e.g., for Parcelable)

---

## Task 8.3: Add Proguard Rules to Apps

### Context
Only `apps/showcase-app/proguard-rules.pro` exists. Other apps may need proguard rules for release builds.

### Files to Check/Create
- `apps/playground/proguard-rules.pro` - Likely not needed (dev only)
- `apps/habit/app/proguard-rules.pro`
- `apps/electronics/app/proguard-rules.pro`
- `apps/supermarket/app/proguard-rules.pro`
- `apps/railguide/app/proguard-rules.pro`

### Action
1. Check if each app is configured for release builds
2. If yes, add proguard-rules.pro:

```proguard
# Keep line numbers for crash reports
-keepattributes SourceFile,LineNumberTable

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *

# Hilt
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ComponentSupplier { *; }

# Kotlin serialization (if used)
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.SerializationKt

# MVI Framework
-keep class com.buildkt.mvi.** { *; }
-keep @com.buildkt.mvi.MviScreen class *
```

3. Reference in `build.gradle.kts`:
```kotlin
buildTypes {
    release {
        isMinifyEnabled = true
        proguardFiles(
            getDefaultProguardFile("proguard-android-optimize.txt"),
            "proguard-rules.pro"
        )
    }
}
```

### Verification
```bash
./gradlew :apps:habit:app:assembleRelease
```

---

## Task 8.4: Verify Roborazzi Configuration Consistency

### Context
After Milestone 2 fixes, verify all roborazzi configurations are correct.

### Files to Audit
All modules with roborazzi plugin:
- `samples/*/build.gradle.kts`
- `library/design-system/build.gradle.kts`

### Expected Pattern
```kotlin
roborazzi {
    outputDir = file("src/test/snapshots")
    generateComposePreviewRobolectricTests {
        enable = true
        packages = listOf("com.buildkt.{correct.package.path}")
    }
}
```

### Action
1. Read each file with roborazzi configuration
2. Verify package name matches actual source package
3. Fix any remaining mismatches

### Verification
```bash
./gradlew recordRoborazziDebug
```

---

## Task 8.5: Audit Test Dependencies

### Context
Ensure consistent test dependency configuration across modules.

### Expected Test Dependencies
```kotlin
dependencies {
    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockk) // if mocking needed
}
```

### Action
1. Check `gradle/libs.versions.toml` for test library versions
2. Verify modules use version catalog references (not hardcoded versions)
3. Standardize test dependency declarations

---

## Task 8.6: Document Build Configuration

### File to Update
`build-logic/README.md` (created in Milestone 5)

### Add Section
```markdown
## Module Configuration Guide

### Application Module (apps/*/app/)
```kotlin
plugins {
    alias(libs.plugins.convention.android.application)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
    alias(libs.plugins.ktlint)
}
```

### Feature Module (apps/*/feature/*/)
```kotlin
plugins {
    alias(libs.plugins.convention.android.feature)
    alias(libs.plugins.ksp)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.roborazzi)
}
```

### Domain Module (apps/*/domain/)
```kotlin
plugins {
    alias(libs.plugins.kotlin.jvm)  // Pure Kotlin, no Android
    alias(libs.plugins.ktlint)
}
```

### Data Module (apps/*/data/)
```kotlin
plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.ksp)  // For Room
    alias(libs.plugins.ktlint)
}
```
```

---

## Summary of Files

| Action | File |
|--------|------|
| Audit | All `build.gradle.kts` files |
| Check | `apps/*/domain/build.gradle.kts` |
| Create | `apps/*/app/proguard-rules.pro` (as needed) |
| Audit | All roborazzi configurations |
| Update | `build-logic/README.md` |

## Final Verification

```bash
# Full build
./gradlew assemble

# All tests pass
./gradlew test

# Release builds work
./gradlew assembleRelease

# ktlint passes
./gradlew ktlintCheck
```
