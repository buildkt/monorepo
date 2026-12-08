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
├── samples/                 # Android applications and reference samples
│   └── pricetrack/          # Grocery price tracker (Golden Example)
│       ├── app/             # Launcher module
│       ├── composition/     # Composition root (DI, Navigation)
│       ├── domain/          # Business logic & Repository interfaces
│       ├── data/            # Repository implementations & Data sources
│       └── feature/         # UI features (MVI screens)
├── library/                 # Shared libraries
│   ├── coroutines/         # Standard dispatchers and scopes
│   │   ├── core/          # Qualifiers and annotations
│   │   └── di/            # Hilt module
│   ├── mvi/                # MVI framework (publishable)
│   │   ├── core/          # Platform-agnostic core
│   │   ├── android/       # Android extensions
│   │   ├── annotation/    # KSP annotations
│   │   └── annotation-processor/
│   ├── design-system/      # Material 3 Expressive components
│   ├── activity-provider/  # Activity context provider for DI
│   └── barcode-scanner/    # ML Kit based barcode scanning
├── docs/                    # Documentation and guides
│   ├── guides/              # Architecture and feature generation guides
│   └── specs/               # Product and feature specifications
├── build-logic/             # Gradle convention plugins
└── gradle/                  # Version catalog
```

## Getting Started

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
│                app / composition (Composition Root)             │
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
    uiState = ProductListUiState::class,
    intent = ProductListIntent::class,
)
fun ProductListPane(
    state: ProductListUiState,
    onIntent: (ProductListIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    // UI implementation
}
```

## Creating New Features

Use the guides in `docs/guides/` directory:

1. Optional: write a short spec (and add UI screenshots) under [`docs/specs/`](docs/specs/README.md) so agents can `@`-reference one folder
2. Copy `app-specification-template.md` for a full app, or a feature spec template from `docs/specs/`, and fill it out
3. Follow `feature-generation.md` for implementation patterns
4. Point AI tools at [`AGENTS.md`](AGENTS.md) plus your spec paths for consistent results

See [feature-generation.md](docs/guides/feature-generation.md) for detailed instructions.

## Convention Plugins

The project uses custom Gradle convention plugins for consistent configuration:

| Plugin | Description |
|--------|-------------|
| `convention.android.application` | Launcher app: Compose, Hilt, KSP, shared library modules |
| `convention.android.composition` | Composition root: DI modules, navigation graph, MVI codegen |
| `convention.android.data` | Data layer: KSP (Room), Kotlin serialization |
| `convention.android.feature` | Feature module: Compose, Hilt, MVI + design system, preview screenshot tests |
| `convention.android.library` | Plain Android library |
| `convention.kotlin.library` | Pure Kotlin/JVM module (e.g. `domain`) |

See [build-logic/README.md](build-logic/README.md) for what each plugin applies.

## Testing

```bash
# Unit tests
./gradlew test

# Screenshot tests (Roborazzi)
./gradlew :library:design-system:compose:recordRoborazziDebug  # Record baselines
./gradlew :library:design-system:compose:verifyRoborazziDebug  # Verify against baselines

# Lint
./gradlew ktlintCheck
```

## Publishing Libraries

The MVI modules apply the `convention.publishing` plugin, which publishes them signed to Maven Central with a
shared POM. Group and version live in `library/mvi/gradle.properties` (`GROUP`, `VERSION_NAME`); bump the
version there once per release.

```bash
# Publish to Maven Local for testing (signing key required, see the publish workflow's dry run)
./gradlew :library:mvi:core:publishToMavenLocal
```

Releases go through `.github/workflows/publish-to-maven-central.yml`, triggered by a GitHub release.

## Reference Samples

The `samples/` directory contains standalone feature implementations and reference apps:

- **pricetrack** - Full-stack grocery price tracker with multi-feature navigation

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
