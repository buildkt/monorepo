# App Development Plan Template: {APP_NAME}

This document outlines the milestones and tasks for building `{APP_NAME}` using the BuildKT architecture. Each milestone represents a logical unit of work that can be implemented, tested, and committed.

## 🏁 Milestone 1: Project Initialization & Infrastructure
- [ ] Create directory structure under `samples/{app-slug}/`.
- [ ] Add `settings.gradle.kts` inclusion for new modules.
- [ ] Create module `build.gradle.kts` files using convention plugins:
    - `app` (Android Application)
    - `composition` (Android Library)
    - `domain` (Pure Kotlin Library)
    - `data` (Android Library + Room)
    - `feature:*` (Android Library + MVI)
- [ ] Set up Hilt Application class in the `app` module.
- [ ] Configure `ExpressiveTheme` and `AppScaffold` in the `composition` module.

## 🏛️ Milestone 2: Domain Layer Definition
- [ ] Define core domain models in `domain/src/main/kotlin/...`.
- [ ] Define repository interfaces in `domain/src/main/kotlin/.../repository/`.
- [ ] Define `AppError` and custom business errors.

## 💾 Milestone 3: Data Layer Implementation (Offline-First & Conflict Resolution)
- [ ] Set up Room Database, Entities, and DAOs in `data/src/main/kotlin/.../local/`.
  - [ ] Add `updatedAtMillis`, `pendingSyncState`, and `isDeleted` columns to Room Entities.
  - [ ] Filter out `isDeleted = 1` in DAOs and add pending sync queue queries.
- [ ] Implement `ErrorMapper.kt` and `runDataCatching` utility.
- [ ] Implement `ConflictResolver` (Last-Write-Wins based on timestamps).
- [ ] Implement `SyncManager` and WorkManager `SyncWorker` for background sync.
- [ ] Implement local-first Repositories in `data/src/main/kotlin/.../`.
  - [ ] Writes execute locally immediately with `pendingSyncState` and trigger `syncScheduler.requestSync()`.
- [ ] Provide Hilt modules for Database, WorkManager, and Repositories in `data/src/main/kotlin/.../di/`.
- [ ] Implement API service and Remote Data Source for sync.

## 📱 Milestone 4: Feature Development (Screen by Screen)
For each feature module `feature/{feature-name}`:
- [ ] Define `UiState` and `Intent`.
- [ ] Implement `Reducer` (pure state transitions).
- [ ] Implement `SideEffects` (async logic, validation, repository calls).
- [ ] Create `Pane` composable using `ScreenScaffold` and Design System components.
- [ ] Add `@Preview` for Success, Loading, and Error states.
- [ ] Localize strings in `strings.xml` with proper prefixing.

## 🔗 Milestone 5: Composition & Navigation
- [ ] Register all screens in `Navigation.kt` (using the generated MVI DSL).
- [ ] Implement the `MainApp` scaffold with Bottom Navigation (if applicable).
- [ ] Wire dependency injection for NavControllers and ViewModels in `composition/src/main/kotlin/.../di/`.
- [ ] Handle App Start logic (Auth check, Loading splash) in `MainUiState`.

## 🧪 Milestone 6: Verification & Polish
- [ ] Write unit tests for Reducers and SideEffects.
- [ ] Run `./gradlew ktlintCheck` and fix formatting issues.
- [ ] Verify Edge-to-Edge support, IME insets, and accessibility.
- [ ] Final manual walkthrough on device/emulator.
