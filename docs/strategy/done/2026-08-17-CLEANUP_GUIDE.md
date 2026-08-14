# Standardization & Code Cleanup Guide

This guide details the steps required to align all modules in the BuildKT monorepo with the "Golden" standards defined in `AGENTS.md` and `template/FEATURE_GENERATION.md`.

## Objective
Standardize the directory structure, package naming, MVI patterns, and resource conventions across the repository to ensure a consistent developer (and agent) experience.

---

## Phase 1: Directory & Package Alignment

### Step 1.1: Module Directory Naming
**Goal:** Ensure all feature directories use `kebab-case`.
- **Action:** Rename directories like `feature/product_list` to `feature/product-list`.
- **Expected Output:** All directories under `feature/` across all apps/samples use kebab-case.

### Step 1.2: Package Name Standardization
**Goal:** Align package segments with the directory and role.
- **Rules:**
  - Base: `com.buildkt.<appOrFeature>`
  - Feature: `com.buildkt.<app>.feature.<screenname>` where `<screenname>` is a **single lowercase word** (e.g., `productlist`, not `product_list` or `productList`).
- **Action:** Move source files and update `package` declarations.
- **Expected Output:** No underscores or camelCase in package names.

---

## Phase 2: MVI Pattern Polish

### Step 2.1: File Naming & Presence
**Goal:** Each feature screen must consist of exactly 5 files with specific names.
- **Files:**
  1. `{Screen}UiState.kt`
  2. `{Screen}Intent.kt`
  3. `{Screen}Reducer.kt`
  4. `{Screen}SideEffects.kt`
  5. `{Screen}Pane.kt`
- **Expected Output:** Unified file structure for every MVI screen.

### Step 2.2: Reducer Definition
**Goal:** Reducers must be properties, not functions.
- **Action:** Refactor `fun productReducer(): Reducer<...>` to `val ProductReducer: Reducer<...> = Reducer { ... }`.
- **Expected Output:** All reducers are `PascalCase val` properties.

### Step 2.3: Intent & State Naming
**Goal:** Standardize common actions and states.
- **Intent Patterns:**
  - `Load{Entity}` for initial fetch.
  - `NavigateBack` for back press.
  - `{Action}Result.Success` / `{Action}Result.Failure(val error: Throwable)` for async outcomes.
- **State Patterns:**
  - Use `val error: Throwable? = null` instead of `String?`.
  - Use `val isLoading: Boolean = false`.
- **Action:** Audit `{Screen}Intent.kt` and `{Screen}UiState.kt`.
- **Expected Output:** Predictable naming across all features.

---

## Phase 3: Resource & UI Standardization

### Step 3.1: String Resource Naming
**Goal:** Implement a searchable, collision-free naming convention.
- **Pattern:** `<module_name>_<descriptive_text>_<purpose>`
- **Example:** `pricetrack_product_list_add_button_description`
- **Action:** Batch rename strings in `strings.xml` and update call sites in `Pane.kt`.
- **Expected Output:** No generic names like `app_name` or `save_button` inside feature modules.

### Step 3.2: Compose Preview Standards
**Goal:** Ensure every Pane is previewable in both themes.
- **Requirements:**
  - Use `@PreviewLightDark`.
  - Wrap content in `ExtendedMaterialTheme { ... }`.
  - Provide a Success and an Empty/Loading state preview.
  - Previews must be `private` and at the bottom of the file.
- **Expected Output:** Full visual coverage for all screens in the IDE.

---

## Phase 4: Data & Domain Layer Purity

### Step 4.1: Domain Purity
**Goal:** Zero Android dependencies in `domain` modules.
- **Action:** Remove imports of `android.*`, `androidx.*` (except Compose-agnostic ones like annotations if strictly necessary), and `java.util.Log`.
- **Expected Output:** `domain` modules compile with the pure Kotlin plugin.

### Step 4.2: Data Layer Organization
**Goal:** strictly separate local and remote concerns.
- **Action:** Move DAOs, Entities, and Database classes to `data/local/`. Move API interfaces to `data/remote/`.
- **Expected Output:** Consistent folder structure in all `data` modules.

---

## Phase 5: Verification

### Step 5.1: Linting & Formatting
**Action:** Run `./gradlew ktlintCheck`.
**Expected Output:** Zero linting errors.

### Step 5.2: Dependency Audit
**Action:** Ensure all modules use convention plugins (`convention.android.feature`, etc.) from `build-logic`.
**Expected Output:** Minimal, clean `build.gradle.kts` files.

### Step 5.3: Build Validation
**Action:** Run `./gradlew assembleDebug`.
**Expected Output:** Successful build with all KSP-generated code correctly wired.
