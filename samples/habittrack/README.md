# HabitTrack

An offline habit tracker: liters of water, minutes of meditation, pieces of fruit, and any habit the user adds. The
plan, with its milestones, is in [`docs/specs/habittrack`](../../docs/specs/habittrack/README.md).

**Status:** milestone 1, the skeleton. The app opens on an empty Today screen.

## Run

```bash
./gradlew :samples:habittrack:app:installDebug
```

No setup or keys are needed: the app has no backend.

## Tests

`./gradlew :samples:habittrack:app:testDebugUnitTest` runs `AppSmokeTest`, which starts the whole app on Robolectric.
