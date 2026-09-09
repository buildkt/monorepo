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
| electronics | E-commerce reference app | 6 | Remote |
| supermarket | Grocery shopping app | 7 | Room DB |

## Structure

Samples follow the full app structure:

```
samples/{name}/
├── app/
├── domain/
├── data/
└── feature/
```

## Creating New Samples

1. Follow patterns in `template/FEATURE_GENERATION.md`
2. Add module to `settings.gradle.kts`
