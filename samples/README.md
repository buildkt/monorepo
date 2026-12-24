# Samples

Applications and reference implementations demonstrating MVI patterns and Clean Architecture.

## Purpose

These samples serve as:
- Reference implementations for common UI patterns
- Test beds for the MVI framework
- Starting points for new features

## Available Samples

| Sample | Description | Screens | Data Layer |
|-----|-------------|---------|------------|
| habittrack | Offline habit tracker (in progress) | 1 | None yet (Room DB planned) |
| pricetrack | Grocery price tracker (Full app) | 12+ | Room DB + Remote |

## Structure

Samples follow the standard multi-module structure:

```
samples/{name}/
├── app/          # Launcher / Application module
├── composition/  # Composition root (DI, Navigation graph)
├── domain/       # Business logic & Repository interfaces
├── data/         # Repository implementations & Data sources
└── feature/      # UI features (MVI screens)
```

## Creating New Samples

1. Follow patterns in `docs/guides/feature-generation.md`
2. Add module to `settings.gradle.kts`
