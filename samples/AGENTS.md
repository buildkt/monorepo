# Agent notes: `samples/`

Full Android applications and reference samples. Useful when:
- You need a reference for forms, lists, or navigation from real-world samples.
- You prototype something that might later move into a specialized guide or reference.

**Reference implementations:**
- **pricetrack** - Comprehensive example of multi-feature navigation, Room, and the canonical `app` module structure. Also the only sample with its own server (`server`, `api-contract`): see `pricetrack/server/README.md` and `docs/guides/backend-generation.md`.

Each sample is self-contained; open its `build.gradle.kts` and `src/main/` to see scope. Follow the MVI + Clean layering as documented in **`docs/guides/feature-generation.md`** (see root **`AGENTS.md`**).
