# Agent notes: `build-logic/`

Gradle **convention plugins** (Kotlin DSL) shared by apps, libraries, and samples.

## When touching Gradle

- Prefer **applying an existing convention** over copying `android { }` blocks between modules.
- Convention names and behavior are documented in the root `README.md` (“Convention Plugins” table).
- After adding a new plugin or changing convention code, run a quick `./gradlew help` or assemble one affected module to verify.

New feature modules should use the same conventions as sibling modules in the target app (usually `convention.android.feature` or library conventions).
