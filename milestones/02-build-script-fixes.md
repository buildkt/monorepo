# Milestone 2: Build Script Fixes

## Objective
Fix build.gradle.kts issues across samples: incorrect roborazzi package names and redundant nested `android` blocks.

## Context
Several samples have typos in their roborazzi configuration and some have redundant nested `android {}` blocks that were likely copy-paste errors.

---

## Task 2.1: Fix Roborazzi Package in credit-card

### File
`samples/credit-card/build.gradle.kts`

### Problem
The roborazzi configuration has a typo: `form` instead of `feature`:
```kotlin
roborazzi {
    outputDir = file("src/test/snapshots")
    generateComposePreviewRobolectricTests {
        enable = true
        packages = listOf("com.buildkt.form.card.presentation")  // WRONG
    }
}
```

### Action
Change `com.buildkt.form.card.presentation` to `com.buildkt.feature.card.presentation`

### Verification
```bash
./gradlew :samples:credit-card:assemble
```

---

## Task 2.2: Fix Roborazzi Package in user-info

### File
`samples/user-info/build.gradle.kts`

### Problem
Same typo: `form` instead of `feature`:
```kotlin
packages = listOf("com.buildkt.form.userinfo.presentation")  // WRONG
```

### Action
Change `com.buildkt.form.userinfo.presentation` to `com.buildkt.feature.userinfo.presentation`

### Verification
```bash
./gradlew :samples:user-info:assemble
```

---

## Task 2.3: Fix Roborazzi Package in review

### File
`samples/review/build.gradle.kts`

### Problem
Wrong module reference in roborazzi config:
```kotlin
packages = listOf("com.buildkt.feature.account")  // WRONG - should be review
```

### Action
Change `com.buildkt.feature.account` to `com.buildkt.feature.review`

### Verification
```bash
./gradlew :samples:review:assemble
```

---

## Task 2.4: Remove Nested android Block in checkout

### File
`samples/checkout/build.gradle.kts`

### Problem
There's a redundant nested `android {}` block inside the outer `android {}` block:
```kotlin
android {
    namespace = "..."
    android {  // <-- REDUNDANT
        testOptions { ... }
    }
}
```

### Action
1. Read the file to understand the structure
2. Remove the inner `android {` and its closing `}`
3. Keep the `testOptions { ... }` content at the same level as `namespace`

### Expected Structure After
```kotlin
android {
    namespace = "..."
    testOptions {
        unitTests {
            // ...
        }
    }
}
```

### Verification
```bash
./gradlew :samples:checkout:assemble
```

---

## Task 2.5: Remove Nested android Block in product

### File
`samples/product/build.gradle.kts`

### Problem
Same issue as checkout - redundant nested `android {}` block.

### Action
Same fix as Task 2.4 - remove the redundant nesting while keeping the `testOptions` content.

### Verification
```bash
./gradlew :samples:product:assemble
```

---

## Summary of Files to Modify

| File | Issue | Fix |
|------|-------|-----|
| `samples/credit-card/build.gradle.kts` | `form` → `feature` in roborazzi | String replacement |
| `samples/user-info/build.gradle.kts` | `form` → `feature` in roborazzi | String replacement |
| `samples/review/build.gradle.kts` | `account` → `review` in roborazzi | String replacement |
| `samples/checkout/build.gradle.kts` | Nested `android {}` | Remove redundant nesting |
| `samples/product/build.gradle.kts` | Nested `android {}` | Remove redundant nesting |

## Final Verification

After all changes:
```bash
./gradlew :samples:credit-card:assemble :samples:user-info:assemble :samples:review:assemble :samples:checkout:assemble :samples:product:assemble
```

All builds should succeed.
