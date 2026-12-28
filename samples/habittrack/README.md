# HabitTrack

An offline habit tracker: liters of water, minutes of meditation, pieces of fruit, and any habit the user adds. The
plan, with its milestones, is in [`docs/specs/habittrack`](../../docs/specs/habittrack/README.md).

**Status:** milestone 7, which completes v1.1. Water, meditation, fruit and the user's own habits can be logged on Today,
with one tap or any amount, and undone. Habits measured in time have a timer, which goes on while the app is closed.
Tapping a habit opens its history: a chart, streaks, and each day's entries to add, edit or delete. Settings has a
light/dark mode and a choice of color themes. Two more tabs show every habit's week at a glance, and reorder, archive
and restore habits.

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

### Android backup

The backup is the only copy of the user's data off the phone, and only a device can test it. After changing where data is
stored, log something and choose a theme on an emulator, and then:

```bash
adb shell bmgr enable true
adb shell bmgr transport com.android.localtransport/.LocalTransport
adb shell bmgr backupnow com.buildkt.habittrack
adb uninstall com.buildkt.habittrack
./gradlew :samples:habittrack:app:installDebug
adb shell bmgr transport com.google.android.gms/.backup.BackupTransportService
```

Installing the app restores the backup. The habits, entries and settings must be back, without the running timer.
`BackupRulesTest` checks that the timer's file is what the rules leave out.
