# Agent notes: `apps/`

Each app is typically a **Gradle composite** with:

- `app/` — navigation graph, Hilt modules, application class
- `domain/` — Kotlin-only models and repository interfaces
- `data/` — Room, repository implementations, optional remote
- `feature/<screen>/` — one module per major screen or flow (MVI)

## When adding a feature to an existing app

1. Read the root **`AGENTS.md`** and `template/FEATURE_GENERATION.md`.
2. Mirror **package names**, **navigation**, and **DI** patterns from that app’s existing features (search for an analogous screen).
3. Register new modules in the app’s `settings.gradle.kts` if the app uses one, and in the repo root **`settings.gradle.kts`** when required by the build.

## Reference apps

| App | Use when … |
|-----|----------------|
| `playground` | Demos and shallow experiments |
| `pricetrack` | Standalone launcher for the PriceTrack sample |

Prefer copying structure from the closest existing feature inside the **same** app before mixing patterns from other apps. If starting a new app from scratch, use the `samples/` directory as a source of patterns.
