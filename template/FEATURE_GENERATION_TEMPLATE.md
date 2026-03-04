# Feature Generation: {FeatureName}

Generate the complete feature module structure for **{FeatureName}** based on the attached screenshots and requirements below. Use **`samples/habit`** as the reference structure: one **domain**, one **data**, one **feature module per screen** under `feature/`, and one **app (umbrella)** module for navigation and Hilt.

## Feature Overview

**Feature Name:** `{featureName}` (e.g., `issue`, `repository`, `issue-creation`)

**Description:** {Brief description of what this feature does}

## Screens & Flow

### Navigation Pattern
- **Linear flow:** Screen A → Screen B → Screen C (e.g. list → detail → form). One start destination; navigation via actions (tap item, back, submit).
- **Tab / peer flow:** Screens are peers reachable via bottom nav or tabs (e.g. HABITS, ANALYTICS, SETTINGS). Each screen is a route; tapping another tab navigates to that route. Specify which tab is selected on each screen.

### Screen Flow
Describe the navigation flow between screens:
1. **{Screen1Name}** (e.g., Repository Listing) → User selects an item
2. **{Screen2Name}** (e.g., Create Issue Form) → User fills form and submits

**Start Destination:** `{screenName}` (the first screen in the flow)

**Bottom navigation (if applicable):** List tab labels and icons; for each screen indicate which tab is selected and which taps navigate to which route (e.g. SETTINGS tab → `{featureName}/settings`).

### Screen 1: {Screen1Name}

**Image:** `{imagePath1}` (e.g., `prompt-res/listing.jpeg`)

**Route:** `{route1}` (e.g., `{featureName}/listing`)

**Description:**
{Brief description of the screen and its purpose}

**UI Elements:**
- {Element 1} (e.g., Back button in header)
- {Element 2} (e.g., Search icon/field)
- {Element 3} (e.g., List of repositories with avatars and names)
- {Element 4} (e.g., Loading/empty states)

**Data Source:**
- {Where does the data come from?} (e.g., Remote API, Local Database, Static List)
- {Is it paginated?} (Yes/No - if Yes, use PagingData; if No, use List)

**User Actions:**
- {Action 1} (e.g., Tap on repository item → Navigate to form)
- {Action 2} (e.g., Search repositories)
- {Action 3} (e.g., Pull to refresh)

**Navigation:**
- On item selection: Navigate to `{route2}` with parameter `{paramName}` (e.g., `repositoryId`)

**Special Conditions:**
- {Any specific requirements or exclusions}
- {UI elements to EXCLUDE from generated code}

---

### Screen 2: {Screen2Name}

**Image:** `{imagePath2}` (e.g., `prompt-res/form.jpeg`)

**Route:** `{route2}` (e.g., `{featureName}/create`)

**Description:**
{Brief description of the screen and its purpose}

**UI Elements:**
- {Element 1} (e.g., Back button)
- {Element 2} (e.g., Title input field)
- {Element 3} (e.g., Comment/Description text area)
- {Element 4} (e.g., Action buttons: Assignee, Label, Issue type, Milestone)
- {Element 5} (e.g., Submit button)

**Navigation Parameters:**
- `{paramName}: {Type}` (e.g., `repositoryId: String` - passed from previous screen)

**Data Source:**
- {Where does the data come from?} (e.g., Form input, API submission)

**Form Fields:**
- `{fieldName1}`: {Type} - {Description} - {Validation rules}
- `{fieldName2}`: {Type} - {Description} - {Validation rules}

**User Actions:**
- {Action 1} (e.g., Type in title field → Validate input)
- {Action 2} (e.g., Type in comment field)
- {Action 3} (e.g., Tap action buttons → Show bottom sheet/dialog)
- {Action 4} (e.g., Tap submit → Create issue → Navigate back)

**Validation Rules:**
- {Field 1}: {Rules} (e.g., Required, min length, pattern)
- {Field 2}: {Rules}

**Navigation:**
- On back: Navigate back (pop)
- On submit success: Navigate back with result
- On submit failure: Show error message

**Special Conditions:**
- {Any specific requirements or exclusions}
- {UI elements to EXCLUDE from generated code}

---

### Screen type: Display / list (no form)
Use for listing, dashboard, or analytics screens. Omit **Form Fields** and **Validation Rules**. Specify **Data Source**, **UI Elements** (e.g. header, list/grid, cards, charts), and **User Actions** (tap to navigate, refresh, tab switch).

### Screen type: Settings / menu
Use for settings or menu screens. Describe **UI Elements** as a list of rows (icon, title, optional subtitle, chevron), optional **Section headers** (e.g. "HABITS & CATEGORIES", "DATA"). **User Actions:** tap row (navigate or placeholder). **Data Source:** repository for any displayed values (e.g. setup progress "2/4", language label). No form fields unless a row opens a form.

---

## Domain Models

**Primary Model:** `{ModelName}`
```kotlin
data class {ModelName}(
    val id: {Type},
    val field1: {Type},
    val field2: {Type},
    // Add more fields as needed
)
```

**Additional Models:**
- `{Model2Name}`: {Description}
- `{Model3Name}`: {Description}

## Repository Interface

Define the repository contract for this feature (or **Extend existing repository** when adding screens to an existing feature—list only new methods):

```kotlin
interface {FeatureName}Repository {
    // List/Get operations
    {method signature} // e.g., suspend fun getRepositories(): List<Repository>

    // Create operations
    {method signature} // e.g., suspend fun createIssue(repositoryId: String, title: String, comment: String): Issue

    // Update/Delete operations (if needed)
    {method signature}
}
```

## Data Layer Requirements

**Remote Data Source:**
- {API endpoint descriptions}
- {Simulation requirements} (e.g., Use Fake implementation with delay)

**Local Data Source:**
- {Caching strategy} (e.g., Room database, DataStore, or in-memory)
- {Persistence requirements}

**Error Handling:**
- {Error scenarios to handle}
- {User-facing error messages}

## Module Layout and package names (see `samples/habit`)

- **domain** – Pure Kotlin; models in `com.buildkt.{featureName}.domain`, repository interface in `com.buildkt.{featureName}.domain.repository`. Namespace: `com.buildkt.{featureName}.domain`.
- **data** – Implements repository; depends on `domain`. Package: `com.buildkt.{featureName}.data`. Namespace: `com.buildkt.{featureName}.data`.
- **feature/{screen-name}/** – One Android library per screen (e.g. `add-habit`, `habit-list`). Depends on `domain`, `designSystem`, `mvi.android`. Contains MVI: Pane, UiState, Intent, Reducer, SideEffects. Package and namespace: `com.buildkt.{featureName}.feature.{screenname}` (e.g. habit: `com.buildkt.habit.feature.addhabit`, `com.buildkt.habit.feature.habitlist`, `com.buildkt.habit.feature.analytics`, `com.buildkt.habit.feature.settings`). {screenname} = one word, lowercase (addhabit, habitlist, quickhabits, analytics, settings).
- **app** – Umbrella: depends on `domain`, `data`, and every `feature/*`. Contains only `{FeatureName}Navigation.kt` (`com.buildkt.{featureName}.app`) and `di/{FeatureName}Module.kt` (`com.buildkt.{featureName}.app.di`). Namespace: `com.buildkt.{featureName}.app`. Main app depends on this module to get the flow.

**Package root:** `com.buildkt.{featureName}` (habit: `com.buildkt.habit`). There is no `feature` segment in the root.

**Settings.gradle.kts:** Include each module: `:samples:{featureName}:app`, `:samples:{featureName}:data`, `:samples:{featureName}:domain`, `:samples:{featureName}:feature:{screen-name}` (one per screen, kebab-case).

## Integration Points

**Dependencies:**
- This feature depends on: {None / Other features}
- Other features depend on this: {Yes/No}

**Navigation Integration:**
- This feature should be integrated into: {Main app / Specific flow}
- Navigation route prefix: `{routePrefix}` (e.g., `habit`). Main app composes `{featureName}FlowNavigation(..., repository)` with repository from Hilt.

## Example: Issue Creation Feature

Here's how this template would be filled for an issue creation feature:

---

### Screen Flow
1. **Repository Listing** → User selects a repository
2. **Create Issue Form** → User fills form and creates issue

**Start Destination:** `repositoryListing`

### Screen 1: Repository Listing

**Image:** `prompt-res/listing.jpeg`

**Route:** `issue/repository-selection`

**Description:**
Display a list of repositories that the user can select. Each repository shows an avatar/logo and name.

**UI Elements:**
- Back button in header (leading icon)
- "Create Issue" title in header
- Search icon (trailing icon)
- List of repository items:
  - Avatar/logo (circular or rounded rectangle)
  - Owner/Organization name
  - Repository name

**Data Source:**
- Remote API (simulated with Fake implementation)
- Not paginated (use `List<Repository>`)

**User Actions:**
- Tap on repository item → Navigate to create issue form with `repositoryId`

**Navigation:**
- On repository selection: Navigate to `issue/create` with parameter `repositoryId: String`

### Screen 2: Create Issue Form

**Image:** `prompt-res/form.jpeg`

**Route:** `issue/create`

**Description:**
Form screen for creating a new issue with title and optional comment fields.

**Navigation Parameters:**
- `repositoryId: String` - Selected repository identifier

**UI Elements:**
- Back button (leading icon)
- Repository name in header (e.g., "buildkt/mvi")
- "Create Issue" title (centered)
- Send/Submit button (trailing icon - paper airplane)
- Title input field (required)
- Comment text area (optional)
- Action buttons at bottom:
  - Assignee (person icon)
  - Label (tag icon)
  - Issue type (target icon)
  - Milestone (flag icon)

**Form Fields:**
- `title`: String - Issue title - Required, non-empty
- `comment`: String? - Optional comment/description

**User Actions:**
- Type in title field → Validate (required, non-empty)
- Type in comment field
- Tap action buttons (Assignee, Label, etc.) → TODO: Implement bottom sheet/dialog
- Tap submit → Create issue via repository → Navigate back on success

**Validation Rules:**
- Title: Required, cannot be empty
- Comment: Optional

**Navigation:**
- On back: Pop back to repository listing
- On submit success: Pop back to repository listing
- On submit failure: Show error message in snackbar

**Special Conditions:**
- Action buttons (Assignee, Label, Issue type, Milestone) are placeholders - don't implement functionality yet
- Focus: Title and Comment fields only

## Domain Models

**Primary Model:** `Issue`
```kotlin
data class Issue(
    val id: String,
    val repositoryId: String,
    val title: String,
    val comment: String?,
    val createdAt: Long
)
```

**Repository Model:** `Repository`
```kotlin
data class Repository(
    val id: String,
    val owner: String,
    val name: String,
    val avatarUrl: String?
)
```

## Repository Interface

```kotlin
interface IssueRepository {
    suspend fun getRepositories(): List<Repository>
    suspend fun createIssue(repositoryId: String, title: String, comment: String?): Issue
}
```

## Data Layer Requirements

**Remote Data Source:**
- Simulate API calls with 1-2 second delays
- Use Fake implementation with in-memory data
- Repository list: Return mock list of repositories
- Create issue: Store in-memory and return created issue

**Local Data Source:**
- No local caching required initially

**Error Handling:**
- Network errors: Show "Network error occurred. Please try again."
- Validation errors: Show inline field errors

## Integration Points

**Dependencies:**
- No dependencies on other features

**Navigation Integration:**
- This feature should be integrated into main app navigation
- Navigation route prefix: `issue`
