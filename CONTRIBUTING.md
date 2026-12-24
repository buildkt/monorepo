# Contributing to BuildKT Monorepo

Thank you for your interest in contributing! This document provides guidelines and instructions for contributing to the project.

## Code of Conduct

Please be respectful and constructive in all interactions. We're building something together.

## Getting Started

1. Fork the repository
2. Clone your fork locally
3. Set up the development environment (see README.md)
4. Create a feature branch from `main`

## Development Workflow

### Branch Naming

Use descriptive branch names:

- `feature/add-payment-screen` - New features
- `fix/cart-calculation-bug` - Bug fixes
- `refactor/extract-validation-logic` - Refactoring
- `docs/update-readme` - Documentation
- `chore/update-dependencies` - Maintenance

### Commit Messages

Follow conventional commit format:

```
type(scope): description

[optional body]

[optional footer]
```

Types:
- `feat` - New feature
- `fix` - Bug fix
- `refactor` - Code refactoring
- `docs` - Documentation
- `test` - Adding tests
- `chore` - Maintenance tasks

Examples:
```
feat(pricetrack): add streak calculation to product list
fix(cart): correct total calculation with promotions
refactor(mvi): extract parallel side effect logic
docs: update architecture diagram in README
```

### Code Style

This project uses **ktlint** for code formatting. Before committing:

```bash
# Check formatting
./gradlew ktlintCheck

# Auto-fix formatting issues
./gradlew ktlintFormat
```

### Architecture Guidelines

#### Clean Architecture Principles

1. **Domain layer** must have no Android dependencies (pure Kotlin)
2. **Data layer** implements domain repository interfaces
3. **Presentation layer** uses MVI pattern exclusively

#### MVI Pattern

Each feature screen requires 5 files:

| File | Responsibility |
|------|----------------|
| `{Screen}UiState.kt` | Immutable state with derived properties |
| `{Screen}Intent.kt` | Sealed interface of user actions |
| `{Screen}Reducer.kt` | Pure state transformation |
| `SideEffects.kt` | Async operations and business logic |
| `{Screen}Pane.kt` | Composable UI |

Key rules:
- **NO business logic in Pane** - Only UI rendering
- **Reducer must be pure** - No side effects, no I/O
- **SideEffects handle async** - API calls, DB access, validation

#### Package Naming

```
com.buildkt.{appname}.domain         # Domain layer
com.buildkt.{appname}.data           # Data layer
com.buildkt.{appname}.data.local     # Room database
com.buildkt.{appname}.data.remote    # API clients
com.buildkt.{appname}.app            # App composition root
com.buildkt.{appname}.app.di         # Hilt modules
com.buildkt.{appname}.feature.{name} # Feature modules
```

### Adding a New Feature

1. **Define the specification** using `docs/guides/app-specification-template.md`
2. **Follow the patterns** in `docs/guides/feature-generation.md`
3. **Create the module structure**:
   ```
   feature/{feature-name}/
   ├── build.gradle.kts
   └── src/main/kotlin/com/buildkt/{app}/feature/{featurename}/
       ├── {Feature}Pane.kt
       ├── {Feature}UiState.kt
       ├── {Feature}Intent.kt
       ├── {Feature}Reducer.kt
       └── SideEffects.kt
   ```
4. **Add to settings.gradle.kts**
5. **Wire in Navigation** (app module)
6. **Add DI bindings** (if needed)

### Testing Requirements

- **Unit tests** for Reducers (pure functions, easy to test)
- **Unit tests** for Repository implementations
- **Screenshot tests** for Design System components (Roborazzi)

```bash
# Run all tests
./gradlew test

# Run specific module tests
./gradlew :samples:pricetrack:feature:product-list:test

# Record screenshot baselines
./gradlew :library:design-system:compose:verifyAndRecordRoborazzi
```

## Pull Request Process

1. **Create a focused PR** - One feature/fix per PR
2. **Write a clear description** - What changed and why
3. **Ensure CI passes** - Tests, lint, build
4. **Request review** - Tag relevant maintainers
5. **Address feedback** - Make requested changes

### PR Checklist

- [ ] Code follows project style guidelines
- [ ] ktlint passes (`./gradlew ktlintCheck`)
- [ ] Unit tests added for new functionality
- [ ] All tests pass (`./gradlew test`)
- [ ] Documentation updated if needed
- [ ] Commit messages follow conventions
- [ ] No hardcoded strings (use string resources)
- [ ] Accessibility considered (content descriptions)

## Reporting Issues

When reporting bugs, include:

1. **Description** - What happened?
2. **Expected behavior** - What should happen?
3. **Steps to reproduce** - How can we recreate it?
4. **Environment** - Android version, device, app version
5. **Logs** - Relevant stack traces or error messages

## Feature Requests

For feature requests:

1. **Problem statement** - What problem does this solve?
2. **Proposed solution** - How should it work?
3. **Alternatives considered** - Other approaches?
4. **Additional context** - Mockups, examples, etc.

## Questions?

- Open a GitHub Discussion for general questions
- Check existing issues before creating new ones
- Review the documentation in `/template` for architecture guidance

## License

By contributing, you agree that your contributions will be licensed under the Apache License 2.0.
