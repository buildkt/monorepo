# Milestone 4: Apps Consistency

## Objective
Standardize ktlint plugin usage and design system dependencies across all apps.

## Context
Some apps are missing the ktlint plugin, and design system dependency usage is inconsistent (some use `designSystem` only, others use both `designSystem` and `designSystemBootstrap`).

---

## Task 4.1: Add ktlint Plugin to playground

### File
`apps/playground/build.gradle.kts`

### Current State
Missing ktlint plugin in the plugins block.

### Action
Add the ktlint plugin alias to the plugins block:
```kotlin
plugins {
    // ... existing plugins
    alias(libs.plugins.ktlint)
}
```

### Verification
```bash
./gradlew :apps:playground:ktlintCheck
```

---

## Task 4.2: Add ktlint Plugin to showcase-app

### File
`apps/showcase-app/build.gradle.kts`

### Current State
Missing ktlint plugin in the plugins block.

### Action
Add the ktlint plugin alias to the plugins block:
```kotlin
plugins {
    // ... existing plugins
    alias(libs.plugins.ktlint)
}
```

### Verification
```bash
./gradlew :apps:showcase-app:ktlintCheck
```

---

## Task 4.3: Run ktlint Format on All Apps

### Action
After adding ktlint to playground and showcase-app, run ktlintFormat to fix any formatting issues:

```bash
./gradlew ktlintFormat
```

### Verification
```bash
./gradlew ktlintCheck
```

Should pass without errors.

---

## Task 4.4: Audit Design System Dependencies

### Context
There are two design system libraries:
- `projects.library.designSystem` - Main design system with Material 3 components
- `projects.library.designSystemBootstrap` - Bootstrap/base for design system

### Current State
- `electronics` features: use only `designSystem`
- `habit` and `supermarket` features: use both `designSystem` AND `designSystemBootstrap`

### Action
1. Read `library/design-system/build.gradle.kts` to check if it depends on `design-system-bootstrap`
2. Read `library/design-system-bootstrap/` to understand its purpose
3. Determine the correct pattern:
   - If `designSystem` already includes `designSystemBootstrap` transitively → remove explicit `designSystemBootstrap` dependencies from features
   - If they should be separate → document when each should be used

### Files to Audit
Search for `designSystemBootstrap` usage:
- `apps/habit/feature/*/build.gradle.kts`
- `apps/supermarket/feature/*/build.gradle.kts`

### Expected Outcome
Either:
- Remove redundant `designSystemBootstrap` dependencies if transitive
- OR document the pattern in `template/FEATURE_GENERATION.md`

### Verification
```bash
./gradlew :apps:habit:app:assemble :apps:supermarket:app:assemble :apps:electronics:app:assemble
```

---

## Task 4.5: Document Design System Usage

### File
`template/FEATURE_GENERATION.md`

### Action
Add a section explaining design system dependencies:

```markdown
### Design System Dependencies

Feature modules should depend on the design system:

```kotlin
dependencies {
    implementation(projects.library.designSystem)
}
```

The `designSystem` module provides:
- Material 3 themed components (ScreenScaffold, etc.)
- Custom theme tokens (spacers, etc.)
- Reusable UI components

Note: `design-system-bootstrap` is [explain purpose - only needed for X scenarios].
```

### Verification
- Documentation is clear
- Pattern is consistent with actual usage

---

## Summary of Files to Modify

| File | Change |
|------|--------|
| `apps/playground/build.gradle.kts` | Add ktlint plugin |
| `apps/showcase-app/build.gradle.kts` | Add ktlint plugin |
| `apps/habit/feature/*/build.gradle.kts` | Possibly remove designSystemBootstrap |
| `apps/supermarket/feature/*/build.gradle.kts` | Possibly remove designSystemBootstrap |
| `template/FEATURE_GENERATION.md` | Add design system documentation |

## Final Verification

```bash
# Verify ktlint is configured everywhere
./gradlew ktlintCheck

# Verify all apps build
./gradlew :apps:playground:assemble \
          :apps:showcase-app:assemble \
          :apps:habit:app:assemble \
          :apps:supermarket:app:assemble \
          :apps:electronics:app:assemble
```
