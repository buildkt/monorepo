# Milestone 6: Samples Polish

## Objective
Complete samples standardization: add ktlint plugin consistently, document navigation patterns, and create README files for each sample.

## Context
After the core standardization (Milestone 3), samples need final polish to be exemplary reference implementations.

---

## Task 6.1: Add ktlint Plugin to All Samples

### Files to Modify
Check and add ktlint plugin if missing:
- `samples/account/build.gradle.kts`
- `samples/auth/build.gradle.kts`
- `samples/checkout/build.gradle.kts`
- `samples/credit-card/build.gradle.kts`
- `samples/review/build.gradle.kts`
- `samples/user-info/build.gradle.kts`

Note: `samples/address` and `samples/product` already have ktlint.

### Action
For each file missing ktlint, add:
```kotlin
plugins {
    // ... existing plugins
    alias(libs.plugins.ktlint)
}
```

### Verification
```bash
./gradlew :samples:account:ktlintCheck \
          :samples:auth:ktlintCheck \
          :samples:checkout:ktlintCheck \
          :samples:credit-card:ktlintCheck \
          :samples:review:ktlintCheck \
          :samples:user-info:ktlintCheck
```

---

## Task 6.2: Run ktlint Format on All Samples

### Action
```bash
./gradlew :samples:account:ktlintFormat \
          :samples:auth:ktlintFormat \
          :samples:checkout:ktlintFormat \
          :samples:credit-card:ktlintFormat \
          :samples:review:ktlintFormat \
          :samples:user-info:ktlintFormat \
          :samples:address:ktlintFormat \
          :samples:product:ktlintFormat
```

### Verification
```bash
./gradlew ktlintCheck
```

---

## Task 6.3: Document Navigation Pattern Decision

### Context
Currently samples use different navigation patterns:
- `address`, `checkout`, `credit-card`: String constants
- `product`: Sealed interface with data objects

### File to Update
`template/FEATURE_GENERATION.md`

### Action
Add a section clarifying the recommended pattern:

```markdown
### Navigation Routes

**Recommended Pattern: String Constants**

```kotlin
object FeatureRoutes {
    const val GRAPH = "feature"
    const val LIST = "feature/list"
    const val DETAIL = "feature/detail/{id}"
}
```

This is preferred because:
- Simpler to understand
- Less boilerplate
- Consistent with Navigation Compose documentation

**Alternative: Sealed Interface**

For complex apps with type-safe route arguments:

```kotlin
sealed interface FeatureRoutes {
    val route: String
    
    data object List : FeatureRoutes {
        override val route = "feature/list"
    }
    
    data class Detail(val id: String) : FeatureRoutes {
        override val route = "feature/detail/$id"
    }
}
```
```

### Verification
- Documentation is clear
- One pattern is marked as recommended

---

## Task 6.4: Create samples/README.md

### File to Create
`samples/README.md`

### Content
```markdown
# Samples

Standalone feature implementations demonstrating MVI patterns and Clean Architecture.

## Purpose

These samples serve as:
- Reference implementations for common UI patterns
- Test beds for the MVI framework
- Starting points for new features

## Available Samples

| Sample | Description | Screens | Data Layer |
|--------|-------------|---------|------------|
| account | User profile management | 1 | Memory |
| address | Address CRUD operations | 3 | Room DB |
| auth | Authentication flow | 1 | Memory |
| checkout | Checkout process | 1 | Memory |
| credit-card | Multi-step card entry | 4 | Memory |
| product | Product CRUD with API | 4 | Remote |
| review | Multi-step review flow | 3 | Memory |
| user-info | User info with address | 1 | Room DB |

## Structure

Each sample follows the MVI pattern with 5 files per screen:

```
samples/{name}/src/main/kotlin/com/buildkt/feature/{name}/
├── {Screen}Pane.kt      # Composable UI
├── {Screen}UiState.kt   # Immutable state
├── {Screen}Intent.kt    # User actions
├── {Screen}Reducer.kt   # State transformation
└── SideEffect.kt        # Async operations
```

## Running Samples

Samples are library modules and run within the showcase app:

```bash
./gradlew :apps:showcase-app:installDebug
```

## Creating New Samples

1. Copy the structure from an existing sample
2. Follow patterns in `template/FEATURE_GENERATION.md`
3. Add module to `settings.gradle.kts`
4. Wire into showcase app navigation
```

### Verification
- File exists at `samples/README.md`
- Content is accurate

---

## Task 6.5: Create Individual Sample READMEs

### Files to Create
- `samples/account/README.md`
- `samples/address/README.md`
- `samples/auth/README.md`
- `samples/checkout/README.md`
- `samples/credit-card/README.md`
- `samples/product/README.md`
- `samples/review/README.md`
- `samples/user-info/README.md`

### Template for Each
```markdown
# {Sample Name} Sample

{Brief description of what this sample demonstrates}

## Screens

| Screen | Route | Description |
|--------|-------|-------------|
| {Name} | `{route}` | {What it does} |

## Architecture

- **Domain:** {Describe domain models if any}
- **Data:** {Describe data layer - Room/Remote/Memory}
- **Presentation:** {Number of screens, MVI pattern}

## Key Patterns Demonstrated

- {Pattern 1}
- {Pattern 2}

## Dependencies

- Uses: `library/design-system`, `library/mvi`
- Data: {Room / Retrofit / In-memory}

## Usage

This sample is wired into the showcase app. To run:

```bash
./gradlew :apps:showcase-app:installDebug
```
```

### Action
1. Read each sample's source code
2. Create README with accurate details for each

### Verification
- Each sample has a README
- Information matches actual implementation

---

## Summary of Files

| Action | File |
|--------|------|
| Modify | `samples/*/build.gradle.kts` (add ktlint) |
| Update | `template/FEATURE_GENERATION.md` |
| Create | `samples/README.md` |
| Create | `samples/account/README.md` |
| Create | `samples/address/README.md` |
| Create | `samples/auth/README.md` |
| Create | `samples/checkout/README.md` |
| Create | `samples/credit-card/README.md` |
| Create | `samples/product/README.md` |
| Create | `samples/review/README.md` |
| Create | `samples/user-info/README.md` |

## Final Verification

```bash
# All ktlint checks pass
./gradlew ktlintCheck

# All samples build
./gradlew :samples:account:assemble \
          :samples:address:assemble \
          :samples:auth:assemble \
          :samples:checkout:assemble \
          :samples:credit-card:assemble \
          :samples:product:assemble \
          :samples:review:assemble \
          :samples:user-info:assemble
```
