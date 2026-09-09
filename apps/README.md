# Apps

Applications and reference implementations demonstrating MVI patterns and Clean Architecture.

## Purpose

These apps serve as:
- Reference implementations for common UI patterns
- Test beds for the MVI framework
- Starting points for new features

## Available Apps

| App | Description | Screens | Data Layer |
|-----|-------------|---------|------------|
| electronics | E-commerce reference app | 6 | Remote |
| supermarket | Grocery shopping app | 7 | Room DB |
| pricetrack | Grocery price tracker (Full app) | 12+ | Room DB + Remote |

## Structure

Apps follow the standard multi-module structure:

```
apps/{name}/
├── app/          # Launcher / Application module
├── composition/  # Composition root (DI, Navigation graph)
├── domain/       # Business logic & Repository interfaces
├── data/         # Repository implementations & Data sources
└── feature/      # UI features (MVI screens)
```

## Creating New Apps

1. Follow patterns in `docs/guides/feature-generation.md`
2. Add module to `settings.gradle.kts`
