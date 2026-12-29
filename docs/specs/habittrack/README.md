# Product Specification: HabitTrack

**Status:** Draft
**Target:** `samples/habittrack` (new app)
**Date:** 2026-12-24

HabitTrack is a working name. Renaming is cheap until the first milestone lands.

---

## Summary

An Android app for tracking daily amounts: liters of water, minutes of meditation, pieces of fruit, and anything else
the user wants to add. Each habit has a unit and a daily goal. Logging the common case takes one tap.

**The main design decision:** water, meditation and fruit aren't special features. They are three ready-made *habits*,
using the same model as the ones the user creates. A new habit is new data, never new code.

## Scope

| Version | What the user can do |
|---------|----------------------|
| **v1** (milestones 1–6) | See today's progress, log with one tap, undo, create and edit habits, see history and streaks, time a meditation, choose a theme |
| **v1.1** (milestone 7) | See all habits' week at a glance, reorder and archive habits |
| **Later** | Reminders, home-screen widget, Health Connect, backup and sync |

- **Offline strategy:** local only. Room is the source of truth and there is no backend.
- **Authentication:** none.
- **Settings:** a Settings screen in v1, with a light/dark mode and a choice of color themes. See
  "Settings and themes".

### Non-goals for v1

- Accounts, cloud sync, sharing or social features.
- "At most" goals (such as no more than 2 coffees). They reverse what progress and streaks mean.
- Weekly goals, or habits that only apply on some days.
- An alert when the timer reaches its goal while the app is in the background. It needs a foreground service or an
  exact alarm.

---

## User experience

### Main flows

1. **Log water:** open the app → tap `+250 ml` on the Water card → the total updates → *Undo* is offered.
2. **Log another amount:** tap a card's *Other amount* → enter it in a bottom sheet → save.
3. **Meditate:** tap *Start timer* on the Meditation card → the timer runs → *Finish* saves the elapsed time.
   A session done without the app is logged by hand, as in flow 2.
4. **Add a habit:** tap *Add habit* → name, type, unit, daily goal, quick-add amounts → it appears on Today.
5. **Fix a mistake:** open a habit → pick a day → edit or delete an entry, or add a missed one.
6. **Change the theme:** Today → settings icon → pick a mode or a color theme → the whole app changes at once.

### Screens

Each screen is one feature module.

| Screen | Module | Purpose | Main intents | Version |
|--------|--------|---------|--------------|---------|
| `TodayPane` | `today` | A card per habit: total, goal, progress, quick-add buttons. The *Other amount* sheet lives here | `QuickAdd`, `OtherAmountSaved`, `UndoLastEntry`, `HabitSelected`, `StartTimer`, `OpenTimer`, `AddHabit`, `OpenSettings` | v1 |
| `HabitFormPane` | `habit-form` | Add or edit a habit (one destination, `habitId: String? = null`) | `NameChanged`, `TypeSelected`, `GoalChanged`, `QuickAddAmountChanged`, `Save` | v1 |
| `HabitDetailPane` | `habit-detail` | Chart of the last 7 or 30 days, current and best streak, a day's entries | `RangeSelected`, `DaySelected`, `AddEntry`, `EntryClicked`, `EntryDeleted`, `EditHabit`, `DeleteHabitClicked` | v1 |
| `TimerPane` | `timer` | Start, pause and finish a timed session | `Start`, `Pause`, `Finish`, `Discard`, `DiscardConfirmed` | v1 |
| `SettingsPane` | `settings` | Choose the mode and the color theme | `ModeSelected`, `PaletteSelected`, `NavigateBack` | v1 |
| `ProgressPane` | `progress` | This week or an earlier one, all habits by day | `WeekChanged`, `HabitSelected` | v1.1 |
| `HabitListPane` | `habit-list` | Reorder, archive and restore habits | `HabitMoved`, `Archive`, `Restore` | v1.1 |

**Navigation:** v1 has a single root, Today, and no bottom bar. v1.1 adds one with three tabs (Today, Progress,
Habits), which is exactly what the design system's `BottomNavigationBar` holds. Settings opens from an icon in
Today's top bar, so it doesn't need a tab.

```
Today ── card ──────► Habit detail ── edit ──► Habit form
  ├───── Start ─────► Timer
  ├───── Add habit ─► Habit form
  └───── Settings ──► Settings
```

### Ready-made habits

Created on first launch. The user can edit or delete them like any other.

| Habit | Type | Default goal | Quick add |
|-------|------|--------------|-----------|
| Water | Volume | 2 L | 250 ml, 500 ml |
| Meditation | Duration | 10 min | 5 min, 10 min, and the timer |
| Fruit | Number, unit "pieces" | 3 | 1 |

The goals are editable starting points, not health advice.

### Settings and themes

Two independent choices, so every color theme works in light and dark:

| Setting | Options | Default |
|---------|---------|---------|
| Mode | System, Light, Dark | System |
| Color theme | Ocean (blue), Forest (green), Sunset (orange), Lavender (purple), Wallpaper colors | Ocean |

- A choice applies immediately and is remembered. There's no Save button.
- Each color theme is shown as a swatch with its name and a selected mark, never by color alone.
- *Wallpaper colors* is Android's dynamic color. It's listed only on Android 12 and later.
- Panes use `MaterialTheme.colorScheme` roles only. A fixed color would break in some themes.

---

## Domain

### Models

```kotlin
enum class HabitType { VOLUME, DURATION, NUMBER }

data class Habit(
    val id: String,
    val name: String,
    val icon: HabitIcon,            // enum; the UI maps it to a drawable
    val type: HabitType,
    val unitLabel: String?,         // NUMBER only: "pieces", "pages", "km"
    val dailyGoal: Long,            // the goal in effect today, in base units
    val quickAddAmounts: List<Long>,
    val position: Int,
    val isArchived: Boolean,
)

data class HabitEntry(
    val id: String,
    val habitId: String,
    val amount: Long,               // base units
    val date: LocalDate,            // the day it counts towards
    val loggedAt: Instant,
)

data class HabitDay(val date: LocalDate, val total: Long, val goal: Long?)   // null before the first goal

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class ThemePalette { OCEAN, FOREST, SUNSET, LAVENDER, WALLPAPER }

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val themePalette: ThemePalette = ThemePalette.OCEAN,
)
```

### Rules

- **Amounts are whole numbers in a base unit**, so totals never pick up rounding errors: milliliters for `VOLUME`,
  seconds for `DURATION`, hundredths for `NUMBER` (half an apple is 50; 5.25 km is 525). Only the UI converts them.
- **Each log is its own entry**; a day's total is the sum. This gives undo, editing and a per-day log.
- **An entry stores its local date** when logged. Changing time zone later doesn't move it to another day. A timer
  session that crosses midnight counts towards the day it started.
- **One session is timed at a time.** While one runs or is paused, other habits don't offer the timer.
- **Goals have a history.** A new goal applies from today on, so raising it doesn't turn past successes into failures.
  This is hard to add later, as the old goals would already be lost.
- **Streak:** consecutive days that met their goal. Today counts once met, but doesn't break the streak while
  unfinished. Days before the first goal are ignored.
- **A habit's type can't change once it has entries**, as its past amounts would become meaningless.
- **Deleting a habit** removes its history too, after a confirmation. **Archiving** (v1.1, once there's a screen to
  restore from) hides it and keeps the history. A restored habit goes to the end of the list. A habit with a timed
  session in progress can't be archived, as the session would be out of reach.
- **A week** starts on the day it does where the user lives.

### Repositories

```kotlin
interface HabitRepository {
    fun observeActive(): Flow<List<Habit>>
    fun observeArchived(): Flow<List<Habit>>
    fun observeById(id: String): Flow<Habit?>
    suspend fun create(habit: Habit): Habit
    suspend fun update(habit: Habit)        // a changed goal takes effect today
    suspend fun move(id: String, toIndex: Int)
    suspend fun setArchived(id: String, isArchived: Boolean)
    suspend fun delete(id: String)
}

interface HabitEntryRepository {
    fun observeEntries(habitId: String, date: LocalDate): Flow<List<HabitEntry>>
    fun observeDays(habitId: String, from: LocalDate?, to: LocalDate): Flow<List<HabitDay>>   // null: its first day
    fun observeTotals(date: LocalDate): Flow<Map<String, Long>>   // by habit ID
    suspend fun hasEntries(habitId: String): Boolean
    suspend fun add(entry: HabitEntry): HabitEntry
    suspend fun update(entry: HabitEntry)
    suspend fun delete(id: String)
}

interface TimerRepository {
    fun observeActive(): Flow<ActiveTimer?>
    suspend fun save(timer: ActiveTimer)
    suspend fun clear()
}

interface SettingsRepository {
    fun observe(): Flow<AppSettings>
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setThemePalette(palette: ThemePalette)
}
```

The streak calculation is a pure function in `domain`, tested without Android. `SettingsRepository` arrives with
milestone 4 and `TimerRepository` with milestone 6.

### Errors

An `AppError` like PriceTrack's, without the network and authentication cases, plus validation errors: empty name,
goal not above zero, amount not above zero, type changed on a habit with entries. The models check their own rules
(`validate()`), and the repositories enforce them all. The Pane maps each error to a string resource.

---

## Data

| Table | Columns, besides the sync ones |
|-------|--------------------------------|
| `habits` | `id`, `name`, `icon`, `type`, `unitLabel`, `quickAddAmounts`, `position`, `isArchived` |
| `habit_goals` | `id`, `habitId`, `amount`, `effectiveFrom`; unique on (`habitId`, `effectiveFrom`) |
| `habit_entries` | `id`, `habitId`, `amount`, `date`, `loggedAt`; index on (`habitId`, `date`) |

- **Sync columns without a sync engine.** Every table has `updatedAtMillis`, `pendingSyncState` and `isDeleted`, as the
  repo's data rules require. v1 has no `SyncManager`, `SyncWorker` or Ktor client, because there's nothing to sync with.
  Rows stay pending, so a later backend can upload everything.
- **Dates** are stored as ISO text (`2026-12-24`), which sorts and filters correctly in SQL.
- **The running timer** lives in DataStore as when it was last resumed and the time from before that, so it survives the
  app being killed. It has the ID of the entry it becomes, so an interrupted *Finish* can't log it twice.
- **Settings** live in DataStore. An unknown or missing value falls back to the default, as does *Wallpaper colors*
  restored from a backup onto a phone older than Android 12.
- **Ready-made habits** are added in the transaction that creates the database (`StarterHabitsCallback`), so they're
  there before the first read, and a deleted one never comes back. Names come from string resources.
- **Time** comes from an injected `java.time.Clock`, so tests can set the date. It reads the phone's time zone each
  time, so a trip doesn't log to the wrong day. Min SDK 26 supports `java.time`.
- **Android backup** must cover the database and settings, and be tested: without an account, it's the only copy off
  the phone. The running timer has its own DataStore file, which backups leave out: on a restored phone, it would have
  been running since the backup.

---

## Module structure

```
samples/habittrack/
├── app/            # Launcher, Hilt application
├── composition/    # Navigation, DI, theme
├── domain/         # Models, repository interfaces, streak calculation
├── data/           # Room, DataStore, repository implementations
└── feature/        # today, habit-form, habit-detail, timer, settings (v1); progress, habit-list (v1.1)
```

Packages are `com.buildkt.habittrack.…`. Patterns to copy from `samples/pricetrack`:

| For | See |
|-----|-----|
| App and composition setup | `app`, `composition` |
| Add/edit form | `feature/product-form` |
| Detail screen with a Vico chart | `feature/product-detail` |
| Entities, soft deletes, error mapping | `data/local`, `data/mapper/ErrorMapper.kt` |

PriceTrack's `SupermarketRepository` returns one-off lists. Use `Flow` here, as in the interfaces above, so Today
updates when an entry is saved.

### How theming fits the layers

- **Color schemes** go in `library/design-system/compose`, a light and a dark one for each palette. Both `composition`
  (to theme the app) and `feature/settings` (to draw the swatches) need them, and a feature can't depend on
  `composition`. This is the only library change in v1, and it only adds code.
- **`composition`** observes `SettingsRepository` in `MainSideEffects` and passes the matching palette to
  `ExtendedMaterialTheme(palette = …)`. Wallpaper colors are a palette too, `ColorPalettes.wallpaper(context)`, so
  choosing them keeps the open screen as it is.
- **No flash at startup:** the settings in `MainUiState` are `null` until read, and the app shows no themed content
  until then. This follows the repo's rule for authentication state. Android 12 and later is also told the chosen mode,
  for the launch screen; before that, the launch screen follows the phone's mode.
- **System bar icons** follow the chosen mode, not the phone's. Otherwise Dark mode on a light phone gives dark icons
  on a dark background.
- PriceTrack has one fixed color scheme, so there is no theme switching to copy from it.

---

## Milestones

One pull request each, in order. Every one leaves the app building and passing the checks.

### 1. Skeleton
- [x] `app`, `composition`, `domain`, `data` and `feature/today` modules, registered in `settings.gradle.kts`.
- [x] The Ocean theme in light and dark, and a Today screen with its empty state.
- [x] `./gradlew generateModuleGraph` for the root README, and an `app:habittrack` rule in `.github/labeler.yml`.

**Done when** the app launches to an empty Today screen.

### 2. Domain and data
- [x] Models, repository interfaces, `AppError`, streak calculation.
- [x] Room database with its exported schema, DAOs, repositories, ready-made habits.
- [x] Tests: streaks, goal history, daily totals, soft deletes.

**Done when** the tests cover every rule under "Rules" that belongs to these layers.

### 3. Today
- [x] Habit cards with progress, quick add, *Other amount* sheet, undo.
- [x] The day changes correctly when the app is open at midnight or returns from the background.

**Done when** water, meditation and fruit can be logged by hand. **The app is usable daily from here.**

### 4. Settings and themes
- [x] The other color schemes, `SettingsRepository`, and `settings` with its swatches.
- [x] The app theme and system bars follow the settings, with no flash at startup.
- [x] Tests: saving and fallback of settings; text contrast of every scheme; Today's screenshots in each fixed theme,
  light and dark.

**Done when** any mode and theme can be combined, and the choice survives a restart. This comes before the remaining
screens so that they are built and checked against every theme.

### 5. Your own habits, and history
- [x] `habit-form`: add, edit, validation.
- [x] `habit-detail`: chart, streaks, editing entries, deleting the habit.

**Done when** a user-made habit ("Reading, 20 pages") works exactly like Water.

### 6. Meditation timer
- [x] `timer`: start, pause, finish, discard. Available to any `DURATION` habit.
- [x] Today shows a session in progress.
- [x] Test that Android backup restores the database and settings.

**Done when** a running session survives killing the app. **This completes v1.**

### 7. Progress and habit management (v1.1)
- [x] `progress`, `habit-list`, and the bottom bar.

### Later, each with its own spec
1. **Reminders:** the most useful next step. Needs the notification permission on Android 13+.
2. **Home-screen widget:** logging water without opening the app.
3. **Health Connect:** share water and other supported data with health apps.
4. **Backup and sync:** accounts and a backend, reusing PriceTrack's sync engine.

---

## Acceptance criteria (v1)

- [x] A quick add takes one tap from Today, and can be undone.
- [x] Everything works in airplane mode.
- [x] Adding a habit needs no code change, and no screen checks for "water", "meditation" or "fruit".
- [x] Changing a goal leaves past days' results as they were.
- [x] Progress is announced by TalkBack and never shown by color alone.
- [x] Changing the mode or color theme updates the whole app at once and survives a restart.
- [x] Text meets WCAG AA contrast in every fixed color theme, light and dark.
- [x] All text is in `strings.xml`.
- [x] Reducers and SideEffects have unit tests; each Pane has previews covered by screenshot tests.
- [x] `ktlintCheck`, `lint`, `assertModuleGraph`, tests and `assembleRelease` pass, and the release build launches.

---

## Open questions

Each has a default, so none blocks the start.

| Question | Default |
|----------|---------|
| App name? | HabitTrack |
| Are the default goals right (2 L, 10 min, 3 pieces)? | Yes, and editable |
| Which color themes? | Ocean, Forest, Sunset, Lavender, and wallpaper colors |
| Are reminders needed in v1? | No, first after v1.1 |
| Ounces as well as liters? | Liters and milliliters only |
| Is cloud backup across phones needed? | No, Android backup only |
