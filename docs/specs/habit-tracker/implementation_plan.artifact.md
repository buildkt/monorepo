# Implementation Plan: HabitTracker

HabitTracker is an offline-first Android application designed to track daily habits (water, stretching, etc.) with quantifiable units. It uses Supabase for authentication and sync, and Room for local persistence.

## User Review Required
> [!IMPORTANT]
> **Supabase Credentials:** You will need to provide the `SUPABASE_URL` and `SUPABASE_ANON_KEY` once the infrastructure is set up.
> **Presets:** Milestone 4 includes creating "Preset" habits (Water, Stretching, Steps) that are automatically added on first login.

---

## Proposed Changes

### 🌐 Milestone 0: Supabase Backend Setup
- [ ] Create a new Supabase project.
- [ ] Execute the SQL schema provided in [README.md](file:///C:/Users/54351/Documents/GitHub/monorepo/docs/specs/habit-tracker/README.md) to create `habits` and `entries` tables.
- [ ] Enable Email Auth and configure redirect URLs.

### 🏁 Milestone 1: Project Initialization & Infrastructure
#### [NEW] `apps/habit-tracker`
- Create module structure: `app`, `composition`, `domain`, `data`, `feature:auth`, `feature:habits`, `feature:habit-detail`, `feature:habit-editor`, `feature:profile`.
- Register modules in `settings.gradle.kts`.
- Set up Hilt Application and `ExpressiveTheme`.

### 🏛️ Milestone 2: Domain Layer Definition
#### [NEW] [domain](file:///C:/Users/54351/Documents/GitHub/monorepo/apps/habit-tracker/domain/)
- `Habit.kt` and `HabitTrackingEntry.kt` models.
- `HabitRepository` and `HabitTrackingRepository` interfaces.
- `AppError` definitions.

### 💾 Milestone 3: Data Layer & Supabase Integration
#### [NEW] [data](file:///C:/Users/54351/Documents/GitHub/monorepo/apps/habit-tracker/data/)
- Room Database (`HabitDatabase`), Entities, and DAOs.
- Supabase Ktor client and `AuthInterceptor`.
- `HabitRepositoryImpl` and `HabitTrackingRepositoryImpl` with offline-first sync logic.
- `ErrorMapper.kt` for mapping Ktor/Room exceptions to `AppError`.

### 📱 Milestone 4: Feature Development (MVI)
#### [NEW] [feature:auth](file:///C:/Users/54351/Documents/GitHub/monorepo/apps/habit-tracker/feature/auth/)
- Login/Signup UI using Supabase Auth.
#### [NEW] [feature:habits](file:///C:/Users/54351/Documents/GitHub/monorepo/apps/habit-tracker/feature/habits/)
- Dashboard with habit cards and quick "+" entry.
#### [NEW] [feature:habit-detail](file:///C:/Users/54351/Documents/GitHub/monorepo/apps/habit-tracker/feature/habit-detail/)
- Linear graph implementation (daily totals) with average line.
#### [NEW] [feature:habit-editor](file:///C:/Users/54351/Documents/GitHub/monorepo/apps/habit-tracker/feature/habit-editor/)
- Form for creating/editing habits (Name, Unit, Color).
#### [NEW] [feature:profile](file:///C:/Users/54351/Documents/GitHub/monorepo/apps/habit-tracker/feature/profile/)
- User info and Logout functionality.

### 🔗 Milestone 5: Composition & Navigation
#### [NEW] [composition](file:///C:/Users/54351/Documents/GitHub/monorepo/apps/habit-tracker/composition/)
- `HabitTrackerNavigation.kt` with Bottom Navigation (Habits, Profile).
- Hilt modules for wiring everything together.
- Startup logic: Check Auth → Load Presets if new user → Navigate to Habits.

---

## Verification Plan
### Automated Tests
- Unit tests for all Reducers and SideEffects.
- Repository tests using a Mock Supabase client.
### Manual Verification
- Verify offline entry creation and background sync once reconnected.
- Verify graph rendering with sample data.
- Verify logout/login flow correctly clears local state.
