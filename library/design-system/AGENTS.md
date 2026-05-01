# Agent notes: `library/design-system/`

Compose **Material 3** building blocks: components, tokens (e.g. spacers), themes.

## When building feature UI

- Prefer existing components and tokens over raw Material duplicates.
- `design-system-bootstrap` (if used in the app) adds convenience APIs; see `template/FEATURE_GENERATION.md` dependency note.

Roborazzi screenshot tests may live in this library; record/verify via Gradle tasks mentioned in the root `README.md`.
