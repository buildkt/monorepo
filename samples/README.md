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
| railguide | Help articles with Cache + Mock API | 2 | Cache + Remote |
| habit | Multi-module offline-first habit tracker | 6 | Room DB |
| pricetrack | Grocery price tracker | 6 | Room DB |
| electronics | E-commerce reference app | 6 | Remote |
| habit | Multi-module offline-first habit tracker | 6 | Room DB |
| supermarket | Grocery shopping app | 7 | Room DB |
| restaurants | Restaurant discovery with paging | 1 | Remote |
| account | User profile management | 1 | Memory |
| address | Address CRUD operations | 3 | Room DB |
| auth | Authentication flow | 1 | Memory |
| checkout | Checkout process | 1 | Memory |
| credit-card | Multi-step card entry | 4 | Memory |
| product | Product CRUD with API | 4 | Remote |
| review | Multi-step review flow | 3 | Memory |
| user-info | User info with address | 1 | Room DB |

## Structure

Samples can be single-module feature libraries or multi-module reference apps.

### Single-module Samples (e.g., `account`, `address`)
Each sample follows the MVI pattern with 5 files per screen:

```
samples/{name}/src/main/kotlin/com/buildkt/feature/{name}/
```

### Multi-module Samples (e.g., `railguide`, `pricetrack`, `electronics`, `habit`, `supermarket`)
These follow the full app structure:

```
samples/{name}/
├── app/
├── domain/
├── data/
└── feature/
```

## Running Samples

Samples are library modules and run within the showcase or playground apps:

```bash
# Run playground app
./gradlew :apps:playground:installDebug
```

## Building Samples

```bash
# Build all samples
./gradlew :samples:account:assemble \
          :samples:address:assemble \
          :samples:auth:assemble \
          :samples:checkout:assemble \
          :samples:credit-card:assemble \
          :samples:product:assemble \
          :samples:review:assemble \
          :samples:user-info:assemble

# Run lint checks
./gradlew :samples:account:ktlintCheck \
          :samples:address:ktlintCheck \
          :samples:auth:ktlintCheck \
          :samples:checkout:ktlintCheck \
          :samples:credit-card:ktlintCheck \
          :samples:product:ktlintCheck \
          :samples:review:ktlintCheck \
          :samples:user-info:ktlintCheck
```

## Creating New Samples

1. Copy the structure from an existing sample (e.g., `account` for simple, `address` for CRUD with Room)
2. Follow patterns in `template/FEATURE_GENERATION.md`
3. Add module to `settings.gradle.kts`
4. Wire into showcase app navigation
