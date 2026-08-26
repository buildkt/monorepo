# BuildKT Monorepo

A modern Android monorepo demonstrating Clean Architecture, MVI pattern, and AI-assisted code generation.

## Features

- **Clean Architecture** - Clear separation between domain, data, and presentation layers
- **Custom MVI Framework** - Type-safe, annotation-driven state management with KSP code generation
- **Material 3 Expressive** - Modern design language with bold typography and adaptive components
- **AI-Ready Templates** - Structured templates for generating new apps and features with AI assistance
- **Modern Stack** - Kotlin 2.2.x, Jetpack Compose, Hilt, Room, Coroutines
- **Screenshot Testing** - Roborazzi integration for visual regression testing
- **Publishable Libraries** - MVI framework and Design System ready for Maven Central

## Project Structure

```
monorepo/
├── apps/                    # Android applications
│   ├── app-{compositionName}/       # Launcher of a specific composition
│   └── playground/         # Experimentation
├── library/                 # Shared libraries
│   ├── coroutines/         # Standard dispatchers and scopes
│   │   ├── core/          # Qualifiers and annotations
│   │   └── di/            # Hilt module (auto-applied to apps)
│   ├── mvi/                # MVI framework (publishable)
│   │   ├── core/          # Platform-agnostic core
│   │   ├── android/       # Android extensions
│   │   ├── annotation/    # KSP annotations
│   │   └── annotation-processor/
│   ├── design-system/      # Material 3 components
│   └── design-system-bootstrap/
├── samples/                 # Standalone feature samples (8 modules)
├── template/                # Templates for new apps
├── build-logic/             # Gradle convention plugins
└── gradle/                  # Version catalog
```

## Getting Started

### Prerequisites

- Android Studio Ladybug (2024.2.1) or newer
- JDK 17
- Android SDK 36

### Setup

```bash
# Clone the repository
git clone https://github.com/buildkt/monorepo.git
cd monorepo

# Build all modules
./gradlew assemble

# Run tests
./gradlew test

# Run lint checks
./gradlew ktlintCheck
```

## Architecture

Each app follows Clean Architecture with MVI pattern:

```
┌─────────────────────────────────────────────────────────────────┐
│                    app (Composition Root)                       │
│  - Hilt DI module: provides Database, DAOs, Repositories       │
│  - Navigation graph: wires screens with reducers/side effects  │
└─────────────────────────────────────────────────────────────────┘
                                │
        ┌───────────────────────┼───────────────────────┐
        ▼                       ▼                       ▼
┌─────────────────┐   ┌─────────────────┐   ┌─────────────────┐
│  feature/screen │   │  feature/screen │   │  feature/screen │
│  (Presentation) │   │  (Presentation) │   │  (Presentation) │
│  MVI: Pane,     │   │  MVI: Pane,     │   │  MVI: Pane,     │
│  State, Intent, │   │  State, Intent, │   │  State, Intent, │
│  Reducer,       │   │  Reducer,       │   │  Reducer,       │
│  SideEffects    │   │  SideEffects    │   │  SideEffects    │
└────────┬────────┘   └────────┬────────┘   └────────┬────────┘
         │                     │                     │
         └─────────────────────┼─────────────────────┘
                               ▼
                 ┌─────────────────────────┐
                 │        domain           │
                 │  - Repository interfaces│
                 │  - Domain models        │
                 │  - Pure Kotlin          │
                 └────────────┬────────────┘
                              ▲
                              │ implements
                 ┌────────────┴────────────┐
                 │         data            │
                 │  - Repository impl      │
                 │  - Room DB (local/)     │
                 │  - API clients (remote/)│
                 └─────────────────────────┘
```

## MVI Framework

The custom MVI framework provides:

- **Reducer** - Pure state transformation
- **SideEffect** - Async operations (API calls, DB access)
- **Middleware** - Cross-cutting concerns (logging, analytics)
- **@MviScreen** - KSP annotation for boilerplate generation

Example:

```kotlin
@Composable
@MviScreen(
    uiState = HabitListUiState::class,
    intent = HabitListIntent::class,
)
fun HabitListPane(
    state: HabitListUiState,
    onIntent: (HabitListIntent) -> Unit,
    uiEvents: Flow<UiEvent>,
    modifier: Modifier = Modifier,
) {
    // UI implementation
}
```

## Creating New Features

Use the templates in `/template` directory:

1. Optional: write a short spec (and add UI screenshots) under [`docs/specs/`](docs/specs/README.md) so agents can `@`-reference one folder
2. Copy `APP_SPECIFICATION_TEMPLATE.md` for a full app, or a feature spec template from `docs/specs/`, and fill it out
3. Follow `FEATURE_GENERATION.md` for implementation patterns
4. Point AI tools at [`AGENTS.md`](AGENTS.md) plus your spec paths for consistent results

See [FEATURE_GENERATION.md](template/FEATURE_GENERATION.md) for detailed instructions.

## Convention Plugins

The project uses custom Gradle convention plugins for consistent configuration:

| Plugin | Description |
|--------|-------------|
| `convention.android.application` | Android app configuration with R8, signing |
| `convention.android.feature` | Feature module with Compose, MVI dependencies |
| `convention.android.library` | Standard Android library configuration |

## Testing

```bash
# Unit tests
./gradlew test

# Screenshot tests (Roborazzi)
./gradlew :library:design-system:recordRoborazziDebug  # Record baselines
./gradlew :library:design-system:verifyRoborazziDebug  # Verify against baselines

# Lint
./gradlew ktlintCheck
```

## Publishing Libraries

The MVI library is configured for Maven Central publishing:

```bash
# Publish to Maven Local for testing
./gradlew :library:mvi:core:publishToMavenLocal

# Publish to Maven Central (requires signing configuration)
./gradlew :library:mvi:core:publish
```

## Samples

The `samples/` directory contains standalone feature implementations and reference apps:

- **railguide** - Article help system with cache-first data loading and mock API
- **pricetrack** - Grocery price tracker (offline-first with Room; use `:samples:pricetrack:app` as a template for new apps)
- **electronics** - E-commerce app with product listing, detail, and checkout
- **habit** - Canonical multi-module offline-first habit tracker
- **supermarket** - Grocery shopping app with cart and orders
- **restaurants** - Restaurant discovery app with Paging and MVI
- **account** - User profile management
- **address** - Address CRUD operations
- **auth** - Authentication/signup flow
- **checkout** - Checkout process
- **credit-card** - Credit card form wizard
- **product** - Product display
- **review** - Multi-step review flow
- **user-info** - User information form

These serve as reference implementations for common UI patterns and can be composed into larger applications.

## Tech Stack

| Category | Technology |
|----------|------------|
| Language | Kotlin 2.2.x |
| UI | Jetpack Compose (Material 3 Expressive) |
| Architecture | Clean Architecture + MVI |
| DI | Hilt |
| Database | Room |
| Navigation | Navigation Compose |
| Image Loading | Coil 3 |
| Build | Gradle 8.x with Version Catalogs |
| Testing | JUnit 5, Roborazzi, Coroutines Test |
| Code Quality | ktlint, Dokka |

## Troubleshooting

### Build Issues

```bash
# Clear Gradle cache
./gradlew clean

# Force dependency refresh
./gradlew build --refresh-dependencies
```

If builds fail after changing MVI annotations, rebuild the affected module:

```bash
./gradlew :module:kspDebugKotlin
```

### Android Studio Issues

- **Unresolved references after refactoring:** Invalidate Caches and Restart
- **KSP generated code not recognized:** Sync Gradle and rebuild

## License

```
Copyright 2025 BuildKT

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines.
