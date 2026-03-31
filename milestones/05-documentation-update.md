# Milestone 5: Documentation Update

## Objective
Review and update all existing documentation to ensure accuracy, and create missing documentation.

## Context
Documentation has not kept pace with codebase evolution. Some README files may reference outdated patterns, versions, or structures.

---

## Task 5.1: Update Root README.md

### File
`README.md`

### Items to Verify and Update

1. **Prerequisites Section**
   - Android Studio version (currently: Ladybug 2024.2.1)
   - JDK version (currently: JDK 17)
   - Android SDK version (currently: SDK 36)
   
   **Action:** Check `gradle/libs.versions.toml` for actual versions and update README accordingly.

2. **Tech Stack Table**
   - Verify Kotlin version matches `libs.versions.toml`
   - Verify other versions are current

3. **Copyright Year**
   - Currently shows 2025
   - Update if needed

4. **Project Structure Section**
   - Verify all listed apps exist
   - Verify module counts are accurate

5. **Add Samples Section**
   Add a brief mention of the samples module:
   ```markdown
   ### Samples
   
   The `samples/` directory contains standalone feature implementations demonstrating MVI patterns:
   - account, address, auth, checkout, credit-card, product, review, user-info
   
   These serve as reference implementations for common UI patterns.
   ```

6. **Add Troubleshooting Section** (optional)
   ```markdown
   ## Troubleshooting
   
   ### Build Issues
   - Clear Gradle cache: `./gradlew clean`
   - Invalidate caches in Android Studio
   
   ### KSP Issues
   - Rebuild after changing annotations: `./gradlew :module:kspDebugKotlin`
   ```

### Verification
- All versions match `gradle/libs.versions.toml`
- All referenced directories exist
- Commands in README actually work

---

## Task 5.2: Review template/FEATURE_GENERATION.md

### File
`template/FEATURE_GENERATION.md`

### Items to Verify and Update

1. **Reference Implementation**
   - Currently says: "Reference implementation: `apps/habit`"
   - Verify `apps/habit` is still the best example of the patterns

2. **Package Naming Convention**
   - Verify the documented pattern matches actual implementations
   - Check if samples follow the documented pattern (see Milestone 3)

3. **Navigation Pattern**
   - Document the chosen approach (string constants vs sealed classes)
   - Currently the template shows string constants:
     ```kotlin
     object {FeatureName}Routes {
         const val GRAPH = "{featureName}"
         const val SCREEN_1 = "{featureName}/screen1"
     }
     ```
   - Add note if sealed class approach is also acceptable

4. **File Naming Convention**
   - Clarify when to use generic names (`Pane.kt`) vs prefixed names (`ProfilePane.kt`)
   - Recommendation: Always use prefixed names for clarity

5. **Add Section: Design System Usage**
   (If not added in Milestone 4)

### Action
Read the file, compare against actual implementations in `apps/habit`, and update any inconsistencies.

### Verification
- Documentation matches `apps/habit` implementation
- Patterns are clear and unambiguous

---

## Task 5.3: Review MVI Library Documentation

### Files to Review
- `library/mvi/README.md`
- `library/mvi/core/README.md`
- `library/mvi/android/README.md`
- `library/mvi/annotation/README.md`
- `library/mvi/annotation-processor/README.md`

### For Each File, Verify

1. **API Documentation**
   - Do documented APIs match actual code?
   - Are there new APIs not documented?

2. **Usage Examples**
   - Do examples compile?
   - Do they reflect current best practices?

3. **Version Information**
   - Are version numbers current?

4. **Installation Instructions**
   - Are Maven coordinates correct?

### Action
1. Read each README
2. Cross-reference with actual source code in each module
3. Update any outdated sections

### Verification
- Code examples in documentation are valid
- No deprecated APIs are documented as current

---

## Task 5.4: Review Design System Documentation

### File
`library/design-system/README.md`

### Items to Verify

1. **Component List**
   - Are all components documented?
   - Are there undocumented components?

2. **Usage Examples**
   - Do examples use current API?

3. **Theme Documentation**
   - Are custom tokens (spacers, etc.) documented?

### Verification
- Documentation reflects actual components in the library

---

## Task 5.5: Create design-system-bootstrap README

### File to Create
`library/design-system-bootstrap/README.md`

### Action
1. Read the source code to understand the module's purpose
2. Create a README explaining:
   - Purpose of the module
   - When to use it vs `design-system`
   - Dependencies
   - Basic usage

### Template
```markdown
# Design System Bootstrap

[Description of what this module provides]

## Purpose

[Explain relationship to design-system module]

## Usage

```kotlin
dependencies {
    implementation(projects.library.designSystemBootstrap)
}
```

## Components

[List key components/utilities provided]
```

### Verification
- README explains the module's purpose clearly
- Relationship to `design-system` is clear

---

## Task 5.6: Create build-logic README

### File to Create
`build-logic/README.md`

### Action
Read the convention plugins and document:
- `convention.android.application` - what it configures
- `convention.android.feature` - what it configures
- `convention.android.library` - what it configures

### Template
```markdown
# Build Logic

This module contains Gradle convention plugins for consistent build configuration.

## Available Plugins

### convention.android.application

Configures Android application modules with:
- [List configurations]

### convention.android.feature

Configures feature modules with:
- Compose support
- MVI dependencies
- [Other configurations]

### convention.android.library

Configures library modules with:
- [List configurations]

## Usage

```kotlin
plugins {
    alias(libs.plugins.convention.android.feature)
}
```
```

### Verification
- Each plugin's purpose is documented
- Usage is clear

---

## Summary of Files

| Action | File |
|--------|------|
| Update | `README.md` |
| Update | `template/FEATURE_GENERATION.md` |
| Review | `library/mvi/README.md` |
| Review | `library/mvi/core/README.md` |
| Review | `library/mvi/android/README.md` |
| Review | `library/mvi/annotation/README.md` |
| Review | `library/mvi/annotation-processor/README.md` |
| Review | `library/design-system/README.md` |
| Create | `library/design-system-bootstrap/README.md` |
| Create | `build-logic/README.md` |

## Final Verification

- All README files exist
- No broken links
- Code examples are valid
- Versions are current
