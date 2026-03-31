# Milestone 3: Samples Standardization

## Objective
Align samples with the patterns defined in `template/FEATURE_GENERATION.md`: package naming, file naming, SideEffect naming, and reducer definition style.

## Context
The template at `template/FEATURE_GENERATION.md` defines standard patterns, but samples evolved independently and don't all follow these patterns consistently.

### Reference Pattern (from template)
- Package: `com.buildkt.{featureName}.feature.{screenname}`
- Files: `{ScreenName}Pane.kt`, `{ScreenName}UiState.kt`, `{ScreenName}Intent.kt`, `{ScreenName}Reducer.kt`, `SideEffect.kt`
- Reducer: `val {ScreenName}Reducer: Reducer<...> = Reducer { ... }`

---

## Task 3.1: Rename Package in account Sample

### Current State
Package: `com.buildkt.flow.account`

### Target State  
Package: `com.buildkt.feature.account`

### Files to Modify
All files in `samples/account/src/main/kotlin/com/buildkt/flow/account/`

### Action
1. Move directory: `samples/account/src/main/kotlin/com/buildkt/flow/` → `samples/account/src/main/kotlin/com/buildkt/feature/`
2. Update package declarations in all Kotlin files from `com.buildkt.flow.account` to `com.buildkt.feature.account`
3. Update imports in any files that reference this package (check `samples/` and `apps/` directories)
4. Update namespace in `samples/account/build.gradle.kts` if present

### Verification
```bash
./gradlew :samples:account:assemble
```

---

## Task 3.2: Rename Files in account Sample

### Current State
```
samples/account/src/main/kotlin/com/buildkt/feature/account/
├── Pane.kt
├── Intent.kt
├── UiState.kt
├── Reducer.kt
└── SideEffect.kt (or similar)
```

### Target State
```
samples/account/src/main/kotlin/com/buildkt/feature/account/
├── ProfilePane.kt
├── ProfileIntent.kt
├── ProfileUiState.kt
├── ProfileReducer.kt
└── SideEffect.kt
```

### Action
1. Rename files with `Profile` prefix
2. Update class/interface/function names inside files to match (e.g., `ProfileIntent`, `ProfileUiState`)
3. Update imports in Navigation files and any dependent code

### Verification
```bash
./gradlew :samples:account:assemble
```

---

## Task 3.3: Rename Files in auth Sample

### Current State
Generic file names: `Pane.kt`, `Intent.kt`, etc.

### Target State
Prefixed names: `SignupPane.kt`, `SignupIntent.kt`, `SignupUiState.kt`, `SignupReducer.kt`, `SideEffect.kt`

### Action
1. Read current files to understand the screen name (likely "Signup" based on package `com.buildkt.feature.signup`)
2. Rename files with appropriate prefix
3. Update class/interface names inside files
4. Update imports

### Verification
```bash
./gradlew :samples:auth:assemble
```

---

## Task 3.4: Rename Files in checkout Sample

### Current State
Generic file names

### Target State
Prefixed names: `CheckoutPane.kt`, `CheckoutIntent.kt`, `CheckoutUiState.kt`, `CheckoutReducer.kt`, `SideEffect.kt`

### Action
Same pattern as Task 3.3

### Verification
```bash
./gradlew :samples:checkout:assemble
```

---

## Task 3.5: Rename Files in review Sample

### Current State
Review sample has 3 screens. Check current file naming.

### Target State
Each screen should have prefixed files:
- `ItemPane.kt`, `ItemIntent.kt`, etc.
- `RatingPane.kt`, `RatingIntent.kt`, etc.
- `SummaryPane.kt`, `SummaryIntent.kt`, etc.

### Action
1. Read the current structure to understand screen names
2. Rename files appropriately for each screen
3. Update class names and imports

### Verification
```bash
./gradlew :samples:review:assemble
```

---

## Task 3.6: Rename SideEffect Files (Plural to Singular)

### Files to Change
- `samples/address/src/.../create/SideEffects.kt` → `SideEffect.kt`
- `samples/address/src/.../edit/SideEffects.kt` → `SideEffect.kt`

### Action
1. Rename files from `SideEffects.kt` to `SideEffect.kt`
2. No internal changes needed unless there are self-references

### Verification
```bash
./gradlew :samples:address:assemble
```

---

## Task 3.7: Standardize Reducer Style in address Sample

### Current State (Function Style)
```kotlin
fun addressListReducer(): Reducer<AddressListUiState, AddressListIntent> = Reducer { state, intent ->
    // ...
}
```

### Target State (Property Style - per template)
```kotlin
val AddressListReducer: Reducer<AddressListUiState, AddressListIntent> = Reducer { state, intent ->
    // ...
}
```

### Files to Modify
All `*Reducer.kt` files in `samples/address/`:
- `samples/address/src/.../listing/Reducer.kt` (or similar path)
- `samples/address/src/.../create/Reducer.kt`
- `samples/address/src/.../edit/Reducer.kt`

### Action
1. Change from `fun {name}Reducer() = Reducer { ... }` to `val {Name}Reducer = Reducer { ... }`
2. Update any call sites that invoke the function (remove parentheses)
3. Use PascalCase for the property name

### Verification
```bash
./gradlew :samples:address:assemble
```

---

## Task 3.8: Standardize Reducer Style in checkout Sample

### Current State
Function style reducers

### Target State
Property style reducers

### Action
Same pattern as Task 3.7

### Verification
```bash
./gradlew :samples:checkout:assemble
```

---

## Summary of Changes

| Sample | Package Change | File Rename | SideEffect Rename | Reducer Style |
|--------|---------------|-------------|-------------------|---------------|
| account | `flow` → `feature` | Yes | Check | Check |
| auth | No | Yes | Check | Check |
| checkout | No | Yes | Check | Yes |
| review | No | Yes | Check | Check |
| address | No | No | Yes | Yes |
| credit-card | No | No | Check | Check |
| product | No | No | Check | Check |
| user-info | No | No | Check | Check |

## Final Verification

After all changes:
```bash
./gradlew :samples:account:assemble \
          :samples:auth:assemble \
          :samples:checkout:assemble \
          :samples:review:assemble \
          :samples:address:assemble
```

All builds should succeed.

## Notes for Agent
- When renaming files, ensure all imports are updated
- When renaming classes/interfaces, use IDE refactoring or search-and-replace carefully
- Check Navigation.kt files for references to renamed types
- The `@MviScreen` annotation parameters must match the new class names
