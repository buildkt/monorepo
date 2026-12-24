# HabitTrack

An offline habit tracker: liters of water, minutes of meditation, pieces of fruit, and any habit the user adds. The
plan, with its milestones, is in [`docs/specs/habittrack`](../../docs/specs/habittrack/README.md).

**Status:** milestone 5. Water, meditation, fruit and the user's own habits can be logged on Today, with one tap or any
amount, and undone. Tapping a habit opens its history: a chart, streaks, and each day's entries to add, edit or delete.
Settings has a light/dark mode and a choice of color themes.

## Run

```bash
./gradlew :samples:habittrack:app:installDebug
```

No setup or keys are needed: the app has no backend.

## Tests

- `./gradlew :samples:habittrack:app:testDebugUnitTest` runs `AppSmokeTest`, which starts the whole app on Robolectric.
- `./gradlew :samples:habittrack:data:testDebugUnitTest` tests the repositories on a real database, and
  `HabitTrackMigrationTest` migrates every exported schema in `data/schemas/` to the current version. To change the
  database, follow `HabitTrackMigrations`' KDoc.
