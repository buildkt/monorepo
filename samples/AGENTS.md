# Agent notes: `samples/`

Standalone **feature-sized** Android modules (single flow or concern). Useful when:

- You need a **small** reference for forms, lists, or navigation without opening a full app.
- You prototype something that might later move into `apps/` or `template/`.

**Reference implementations:**
- **railguide** - Full feature flow with cache-first strategy and mock data source.
- **habit** - Canonical multi-module offline-first example.
- **pricetrack** - Multi-feature offline-first app using Room (6 features).
- **electronics** - E-commerce app with complex navigation and multiple features.

Each sample is self-contained (either as a single module or a multi-module sub-tree); open its `build.gradle.kts` and `src/main/` to see scope. Follow the same MVI + Clean layering as full apps, on a smaller scale.

For full multi-module app structure, use **`samples/habit`** and **`template/FEATURE_GENERATION.md`** (see root **`AGENTS.md`**).
