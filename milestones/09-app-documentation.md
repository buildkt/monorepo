# Milestone 9: App Documentation

## Objective
Create comprehensive README documentation for each app in the `apps/` directory.

## Context
Currently, apps have no README documentation explaining their purpose, architecture, or how to run them.

---

## Task 9.1: Create apps/README.md

### File to Create
`apps/README.md`

### Content
```markdown
# Applications

This directory contains Android applications built with Clean Architecture and MVI pattern.

## Overview

| App | Description | Status | Screens |
|-----|-------------|--------|---------|
| habit | Habit tracking with analytics | Complete | 5 |
| electronics | E-commerce marketplace | Complete | 6 |
| supermarket | Grocery shopping | In Progress | 7 |
| railguide | Article help system | Complete | 2 |
| restaurants | Restaurant discovery | Complete | 2 |
| showcase-app | Demo/showcase | Complete | - |
| playground | Development testing | Dev only | - |

## Architecture

Each app follows the same structure:

```
{app}/
├── app/           # Composition root (DI, Navigation)
├── domain/        # Business logic (pure Kotlin)
├── data/          # Data layer (Room, API)
└── feature/       # UI features (MVI screens)
    ├── screen-1/
    ├── screen-2/
    └── ...
```

## Running Apps

### Showcase App (Recommended for demo)
```bash
./gradlew :apps:showcase-app:installDebug
```

### Individual Apps
```bash
# Habit app
./gradlew :apps:habit:app:installDebug

# Electronics app
./gradlew :apps:electronics:app:installDebug
```

### Playground (Development)
```bash
./gradlew :apps:playground:installDebug
```

## Creating New Apps

1. Copy structure from an existing app (e.g., `habit`)
2. Fill out `APP_SPECIFICATION.md` using `template/APP_SPECIFICATION_TEMPLATE.md`
3. Follow patterns in `template/FEATURE_GENERATION.md`
4. Add modules to `settings.gradle.kts`
```

---

## Task 9.2: Create apps/habit/README.md

### File to Create
`apps/habit/README.md`

### Action
1. Read the app's source code structure
2. Document screens, features, data layer

### Template
```markdown
# Habit Tracker

A habit tracking application demonstrating Clean Architecture with MVI pattern.

## Features

- Create and manage habits
- Track daily completions
- View analytics and streaks
- Quick access widgets
- Settings and preferences

## Screens

| Screen | Route | Description |
|--------|-------|-------------|
| Habit List | `habit/list` | Main screen showing all habits |
| Add Habit | `habit/add` | Form to create new habit |
| Analytics | `habit/analytics` | Charts and statistics |
| Quick Habits | `habit/quick` | Widget-style quick access |
| Settings | `habit/settings` | App preferences |

## Architecture

```
habit/
├── app/                    # Navigation, DI
│   ├── HabitNavigation.kt
│   └── di/DataModule.kt
├── domain/                 # Pure Kotlin
│   ├── Habit.kt
│   └── repository/HabitRepository.kt
├── data/                   # Room database
│   ├── HabitRepositoryImpl.kt
│   └── local/
│       ├── HabitDatabase.kt
│       ├── HabitDao.kt
│       └── HabitEntity.kt
└── feature/
    ├── habit-list/
    ├── add-habit/
    ├── analytics/
    ├── quick-habits/
    └── settings/
```

## Data Layer

- **Storage:** Room database
- **Pattern:** Offline-first
- **Models:** Habit entity with completion tracking

## Running

```bash
./gradlew :apps:habit:app:installDebug
```

## Testing

```bash
./gradlew :apps:habit:app:test
```

## Reference

This app serves as the **reference implementation** for the architecture patterns documented in `template/FEATURE_GENERATION.md`.
```

---

## Task 9.3: Create apps/electronics/README.md

### File to Create
`apps/electronics/README.md`

### Template
```markdown
# Electronics Marketplace

An e-commerce application for buying and selling electronics.

## Features

- User authentication
- Product listing and search
- Product detail views
- Publication creation
- Checkout flow
- User profiles

## Screens

| Screen | Route | Description |
|--------|-------|-------------|
| Auth | `electronics/auth` | Login/signup |
| Listing | `electronics/listing` | Product grid |
| Detail | `electronics/detail/{id}` | Product details |
| Create Publication | `electronics/create` | Sell an item |
| Checkout | `electronics/checkout` | Purchase flow |
| Profile | `electronics/profile` | User account |

## Architecture

```
electronics/
├── app/
├── domain/
│   ├── Product.kt
│   ├── User.kt
│   └── repository/
├── data/
│   └── [implementation]
└── feature/
    ├── auth/
    ├── listing/
    ├── detail/
    ├── create-publication/
    ├── checkout/
    └── profile/
```

## Data Layer

- **Pattern:** Mock remote data source
- **Caching:** In-memory cache

## Specification

See `APP_SPECIFICATION.md` for detailed feature specification.

## Running

```bash
./gradlew :apps:electronics:app:installDebug
```
```

---

## Task 9.4: Create apps/supermarket/README.md

### File to Create
`apps/supermarket/README.md`

### Note
Document the incomplete status of checkout flow.

### Template
```markdown
# Supermarket

A grocery shopping application.

## Status

⚠️ **In Progress** - Checkout flow is partially implemented.

## Features

- User authentication
- Product browsing
- Shopping cart
- Checkout process (partial)
- Order history
- User profile

## Screens

| Screen | Route | Status |
|--------|-------|--------|
| Auth | `supermarket/auth` | Complete |
| Home | `supermarket/home` | Complete |
| Products | `supermarket/products` | Complete |
| Cart | `supermarket/cart` | Complete |
| Checkout | `supermarket/checkout` | Partial |
| Orders | `supermarket/orders` | Complete |
| Profile | `supermarket/profile` | Complete |

## Known Issues

- Checkout navigation flow needs completion
- Shipping/payment/confirmation screens need wiring

## Running

```bash
./gradlew :apps:supermarket:app:installDebug
```
```

---

## Task 9.5: Create apps/railguide/README.md

### File to Create
`apps/railguide/README.md`

### Template
```markdown
# RailGuide

An article-based help and guide system.

## Features

- Article listing
- Article detail view
- Cache-first data loading
- Mock API with realistic delays

## Screens

| Screen | Route | Description |
|--------|-------|-------------|
| Article List | `railguide/list` | Browse articles |
| Article Detail | `railguide/detail/{id}` | Read article |

## Architecture

Demonstrates the **cache-first** pattern with mock remote data source.

## Data Layer

- **Pattern:** Cache-first with fallback
- **Cache:** In-memory with TTL
- **Remote:** Mock data source with simulated delays/errors

## Running

```bash
./gradlew :apps:railguide:app:installDebug
```

## Reference

This app demonstrates caching patterns documented in `template/FEATURE_GENERATION.md` (In-Memory Cache Pattern section).
```

---

## Task 9.6: Create apps/restaurants/README.md

### File to Create
`apps/restaurants/README.md`

### Template
```markdown
# Restaurants

A restaurant discovery application.

## Features

- Restaurant listing
- Restaurant details
- Menu browsing

## Screens

| Screen | Route | Description |
|--------|-------|-------------|
| Restaurant List | `restaurants/list` | Browse restaurants |
| Restaurant Detail | `restaurants/detail/{id}` | View details & menu |

## Architecture

Single-module app with internal data/domain layers.

## Running

```bash
./gradlew :apps:restaurants:installDebug
```
```

---

## Task 9.7: Create apps/showcase-app/README.md

### File to Create
`apps/showcase-app/README.md`

### Template
```markdown
# Showcase App

Demo application that showcases all features and samples in the monorepo.

## Purpose

- Main entry point for demonstrating the monorepo capabilities
- Integrates multiple apps and samples
- Used for testing and development

## Included Features

- Habit tracker
- RailGuide articles
- Restaurant discovery
- All samples (account, address, auth, checkout, etc.)

## Running

```bash
./gradlew :apps:showcase-app:installDebug
```

## Structure

The showcase app wires together:
- `apps/habit/app`
- `apps/railguide/app`
- `apps/restaurants`
- `samples/*`
- `template/app`
```

---

## Task 9.8: Create apps/playground/README.md

### File to Create
`apps/playground/README.md`

### Template
```markdown
# Playground

Development and experimentation application.

## Purpose

- Test new features before integration
- Experiment with UI components
- Debug specific flows
- Wire up apps for isolated testing

## Included Apps

- Electronics
- RailGuide
- Supermarket
- Various samples

## Running

```bash
./gradlew :apps:playground:installDebug
```

## Note

This app is for development purposes only and should not be used as a reference implementation.
```

---

## Summary of Files to Create

| File |
|------|
| `apps/README.md` |
| `apps/habit/README.md` |
| `apps/electronics/README.md` |
| `apps/supermarket/README.md` |
| `apps/railguide/README.md` |
| `apps/restaurants/README.md` |
| `apps/showcase-app/README.md` |
| `apps/playground/README.md` |

## Final Verification

- All README files exist
- Information matches actual app structure
- Running commands work
- Status indicators are accurate (complete vs in-progress)
