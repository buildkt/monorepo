# Testing Guide

This guide explains how to write tests for the BuildKT monorepo.

## Testing Pyramid

```
         ┌───────────────┐
         │  UI Tests     │  ← Roborazzi screenshot tests
         │  (Few)        │
         └───────┬───────┘
                 │
       ┌─────────┴─────────┐
       │  Integration      │  ← Repository + Database tests
       │  Tests (Some)     │
       └─────────┬─────────┘
                 │
    ┌────────────┴────────────┐
    │     Unit Tests          │  ← Reducers, Domain logic
    │     (Many)              │
    └─────────────────────────┘
```

## Unit Testing

### Testing Reducers

Reducers are pure functions, making them ideal for unit testing.

#### Test structure

Use a dedicated test class per reducer, hold a reference to the reducer (often a `val` pointing at the generated `Reducer` instance), and call `reduce` with a starting `UiState` and an `Intent`:

```kotlin
class MyFeatureReducerTest {

    private val reducer = MyFeatureReducer

    @Test
    fun `PaneLaunched sets isLoading to true`() {
        // Given
        val state = MyFeatureUiState(isLoading = false)

        // When
        val result = reducer.reduce(state, MyFeatureIntent.PaneLaunched)

        // Then
        assertTrue(result.isLoading)
    }

    @Test
    fun `LoadResult Success clears loading and sets items`() {
        val state = MyFeatureUiState(isLoading = true)
        val items = listOf("A", "B")

        val result = reducer.reduce(state, MyFeatureIntent.LoadResult.Success(items))

        assertFalse(result.isLoading)
        assertEquals(items, result.items)
        assertNull(result.error)
    }
}
```

Prefer `kotlin.test` assertions (`assertEquals`, `assertTrue`, `assertNull`, …) and `kotlin.test.Test`, matching modules such as `samples/pricetrack/feature/product-list`. All modules should depend on `libs.bundles.test.unit`. The convention plugins in `build-logic/` already enable JUnit Platform for unit tests, so modules don't configure it themselves.

#### What to test

1. **Each meaningful intent branch** — every `when` branch that updates state (skip intents that only exist for navigation or side effects and leave state unchanged, unless you want an explicit “no change” regression test).
2. **Loading and error paths** — e.g. submit → loading → success or failure.
3. **Field edits and validation** — text changes clear field errors; validation intents set errors.
4. **Edge cases** — empty lists, null optional fields, toggles.

#### Naming

Use backtick test names that describe behavior, for example:

- `` `PaneLaunched sets isLoading to true` ``
- `` `LoadResult Failure sets error and clears loading` ``
- `` `EmailChanged clears emailError` ``

#### Running reducer tests

```bash
# Single module (replace with your Gradle path)
./gradlew :samples:pricetrack:feature:product-list:test

# All unit tests in the project
./gradlew test
```

#### Full example (pattern only)

```kotlin
class MyFeatureReducerTest {

    private val reducer = MyFeatureReducer

    @Test
    fun `PaneLaunched should set isLoading to true`() {
        val initialState = MyFeatureUiState(isLoading = false)

        val newState = reducer.reduce(initialState, MyFeatureIntent.PaneLaunched)

        assertTrue(newState.isLoading)
    }

    @Test
    fun `LoadResult Success should clear loading and set data`() {
        val initialState = MyFeatureUiState(isLoading = true)
        val intent = MyFeatureIntent.LoadResult.Success(items = listOf("A", "B"))

        val newState = reducer.reduce(initialState, intent)

        assertFalse(newState.isLoading)
        assertEquals(2, newState.items.size)
    }
}
```

### Testing SideEffects

Use coroutines test library for async testing.

```kotlin
class MySideEffectsTest {

    @Test
    fun `loadItems should return Success with data from repository`() = runTest {
        val mockRepository = mockk<MyRepository> {
            coEvery { getAll() } returns listOf(testItem)
        }
        val sideEffect = loadItems(mockRepository)

        val result = sideEffect(MyFeatureUiState(), MyFeatureIntent.PaneLaunched)

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = (result as SideEffectResult.NewIntent).intent
        assertTrue(intent is MyFeatureIntent.LoadResult.Success)
    }

    @Test
    fun `loadItems should return Failure on exception`() = runTest {
        val mockRepository = mockk<MyRepository> {
            coEvery { getAll() } throws RuntimeException("Network error")
        }
        val sideEffect = loadItems(mockRepository)

        val result = sideEffect(MyFeatureUiState(), MyFeatureIntent.PaneLaunched)

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = (result as SideEffectResult.NewIntent).intent
        assertTrue(intent is MyFeatureIntent.LoadResult.Failure)
    }
}
```

### Testing Domain Logic

Domain models with business logic should have unit tests.

```kotlin
class StreakGoalTest {

    @Test
    fun `displaySummary should format daily goal correctly`() {
        val goal = StreakGoal(StreakFrequency.DAILY, completionsPerDay = 3)

        assertEquals("3 x daily", goal.displaySummary())
    }
}
```

## Integration Testing

### Testing Repositories with Room

Use in-memory database for repository tests.

```kotlin
@RunWith(AndroidJUnit4::class)
class MyRepositoryImplTest {

    private lateinit var database: MyDatabase
    private lateinit var dao: MyDao
    private lateinit var repository: MyRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, MyDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.myDao()
        repository = MyRepositoryImpl(dao)
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun `create should insert and return item with id`() = runTest {
        val item = MyItem(id = "", name = "Test")

        val created = repository.create(item)

        assertNotEquals("", created.id)
        assertEquals("Test", created.name)
    }
}
```

### Room schemas and migration tests

The data convention plugins (`convention.android.data`, `convention.kmp.data`) apply Room's Gradle plugin, so every build exports the
database schema to the module's `schemas/` folder. **Check the JSON in**: a schema change then shows up in review.

Room needs a migration for every version bump, or it would rebuild the database and lose changes still waiting to
sync. Keep the versions and migrations in one place, as pricetrack's `PriceTrackMigrations` does:

1. **Bump the version** (`PriceTrackMigrations.VERSION`, used by `@Database(version = …)`).
2. **Add the migration**: a `Migration(n, n + 1)` (or an `@AutoMigration`) to `PriceTrackMigrations.ALL`. In a
   multiplatform data module, override `migrate(connection: SQLiteConnection)`, which both platforms call.
3. **Export the schema:** build, and check in the new `schemas/…/<n + 1>.json`.

`PriceTrackMigrationTest` (Robolectric, `MigrationTestHelper`) then fails on any of these:
- a version with no migration;
- a broken chain of migrations;
- a migration whose result differs from the entities.

pricetrack's database also runs on desktop, on the SQLite bundled with the app. `DesktopDatabaseTest` migrates the same
schemas there, and `PriceTrackDatabaseChecks` (in `commonTest`) holds the checks that both platforms' tests run.

Changing an entity without bumping the version can't be caught by a test: the build silently rewrites the current
version's JSON. Look out for a modified (not added) schema file in a diff.

Robolectric tests are JUnit 4. The modules run on the JUnit Platform, so a module with Robolectric tests also needs
`testRuntimeOnly(libs.junit.vintage.engine)` (the data plugins add it). Use `@Config(sdk = [36])`: it's the
newest SDK Robolectric 4.16 emulates, and without it a test would ask for the apps' `targetSdk`, 37.

## App Smoke Test

Each app has one Robolectric test that starts it for real, so a missing Hilt binding, a broken navigation graph or a
screen that crashes when it's composed fails CI. See `samples/pricetrack/app/src/test/.../AppSmokeTest.kt`. It uses:
- **Hilt:** `@HiltAndroidTest` with `@Config(application = HiltTestApplication::class)`, and a `HiltAndroidRule`
  ordered before the Compose rule. The test application also keeps background sync from starting.
- **The real activity:** `createAndroidComposeRule<MainActivity>()`.
- **A short journey:** a fresh, signed-out install lands on login, and the "Create one" link (clicked with
  `performFirstLinkClick()`) opens account creation. Wait with `waitUntilExactlyOneExists(…)` rather than asserting
  right away, since screens load asynchronously.

## Trying a release build

The smoke test runs the debug build. Release builds run R8, and a keep rule missing at runtime only shows when the
release app runs. So after adding a library that uses reflection or serialization, launch the release build once:

```bash
./gradlew :samples:pricetrack:app:assembleRelease

# The release APK is unsigned: align it, then sign it with the debug keystore, for local testing only
BUILD_TOOLS="$ANDROID_HOME/build-tools/<version>"
"$BUILD_TOOLS/zipalign" -f -p 4 samples/pricetrack/app/build/outputs/apk/release/app-release-unsigned.apk aligned.apk
"$BUILD_TOOLS/apksigner" sign --ks ~/.android/debug.keystore --ks-pass pass:android \
  --ks-key-alias androiddebugkey --key-pass pass:android --out release.apk aligned.apk

# Install on the emulator by serial, so nothing goes to a connected phone, and check for crashes
adb -s emulator-5554 install -r release.apk
adb -s emulator-5554 shell monkey -p com.buildkt.pricetrack -c android.intent.category.LAUNCHER 1
adb -s emulator-5554 logcat -d -b crash
```

Then go through the screens the library touches. On Windows, the build tools are `zipalign.exe` and
`apksigner.bat`. Uninstall the debug build first if one is installed: both use the same package name.

## Screenshot Testing

Every `@Preview` is a Roborazzi screenshot test: in the design system, in feature modules and in composition modules
(their convention plugins generate the tests). Each module keeps its baselines in `snapshots/`, checked in.

### In CI

Pull requests verify the screenshots of every affected module: the unit-test step runs with
`-Proborazzi.test.verify=true`, so a preview that no longer matches its baseline fails the build. The run uploads a
`screenshot-diffs` artifact with the reference, the difference and the new image side by side.

When the change is intended, update the baselines:
- **Add the `record-screenshots` label** to the PR (branches in this repository only), or run the **Record
  screenshots** workflow on the branch from the Actions tab.
- It re-records only the screenshots that changed (and records new previews), commits them to the branch and removes
  the label. Check the new images in the PR's diff.
- Its commit doesn't start CI on its own: re-run **Build & Test**, or push again.

Prefer recording in CI over committing images from your machine: baselines then come from one environment.

### Locally

```bash
# Verify one module
./gradlew :samples:pricetrack:feature:product-list:verifyRoborazziDebug

# Re-record only the screenshots that changed (the task fails when it records one; that's expected)
./gradlew :samples:pricetrack:feature:product-list:verifyAndRecordRoborazziDebug
```

Multiplatform modules (such as the design system) have no `Debug` tasks: use `verifyRoborazzi` and
`verifyAndRecordRoborazzi`, which exist in every module with screenshots.

Avoid `recordRoborazziDebug` for updates: it rewrites every image, including ones that differ only in invisible
pixel noise. When a preview is deleted, delete its baseline by hand.

Baselines are recorded on Linux in CI. On another system, comparisons can fail on unchanged code by a few
anti-aliasing pixels in text (on Windows, 17 of the design system's 29 did). Before blaming a change, run the same
verification without it, or let CI decide.

The generated tests are JUnit 4 (Robolectric), so the convention plugins add the JUnit vintage engine. Without it the
JUnit Platform finds none of them, and `verifyRoborazzi` passes having checked nothing.

### Adding New Screenshot Tests

Components with `@Preview` annotations are automatically tested. A screenshot is a single frame, so a preview must
look finished on the first one:
- **Paged lists:** pass a `MutableStateFlow` of `PagingData.from(…)`, not `flowOf(…)`. Only a `StateFlow` has the
  items on the first frame.
- **Animations:** turn them off when `LocalInspectionMode.current` is true, which it is in previews and their
  screenshot tests. Otherwise a run under load can capture a frame mid-animation and fail now and then. Product
  detail's price chart does this; the app itself still animates.

```kotlin
@Preview(name = "Default")
@Composable
private fun MyButtonPreview() {
    ExtendedMaterialTheme {
        MyButton(text = "Click me", onClick = {})
    }
}

@Preview(name = "Disabled")
@Composable
private fun MyButtonDisabledPreview() {
    ExtendedMaterialTheme {
        MyButton(text = "Click me", onClick = {}, enabled = false)
    }
}
```

## Test Dependencies

Every module except the `app` ones already gets `libs.bundles.test.unit` from its convention plugin (features and
composition also get `libs.bundles.test.screenshot`), so add only the extras to the module's `build.gradle.kts`:

```kotlin
dependencies {
    // Unit testing (in an app module, also libs.bundles.test.unit)
    testImplementation(libs.mockk)
    testImplementation(libs.turbine)

    // Android instrumentation testing
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.ui.test.junit4)
}
```

Configure JUnit 5:

```kotlin
android {
    testOptions {
        unitTests.all { it.useJUnitPlatform() }
    }
}
```

## Best Practices

1. **Test Reducers First** - They're pure functions and easy to test
2. **Use Descriptive Names** - Use backticks for readable test names
3. **One Assert Per Test** - Each test should verify one behavior
4. **Arrange-Act-Assert** - Structure tests clearly
5. **Test Edge Cases** - Empty lists, null values, error states
6. **Mock External Dependencies** - Use MockK for repositories
7. **Use Test Fixtures** - Create reusable test data objects

## Running Tests

```bash
# All unit tests
./gradlew test

# Specific module
./gradlew :apps:pricetrack:feature:product-list:test

# With coverage report
./gradlew testDebugUnitTestCoverage

# Screenshot tests (one module; drop the path for every module)
./gradlew :library:design-system:compose:verifyRoborazzi
```
