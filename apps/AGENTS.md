# Agent notes: `apps/`

Full Android applications. Useful when:
- You need a reference for forms, lists, or navigation from real-world apps.
- You prototype something that might later move into a specialized guide or reference.

**Reference implementations:**
- **electronics** - E-commerce app with complex navigation and multiple features.
- **supermarket** - Grocery shopping app with cart and orders.
- **pricetrack** - Comprehensive example of multi-feature navigation, Room, and the canonical `app` module structure.

Each app is self-contained; open its `build.gradle.kts` and `src/main/` to see scope. Follow the MVI + Clean layering as documented in **`docs/guides/feature-generation.md`** (see root **`AGENTS.md`**).
