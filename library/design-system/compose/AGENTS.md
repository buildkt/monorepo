# Agent notes: `library/design-system/`

Compose **Material 3 Expressive** building blocks: components, tokens (e.g. spacers), themes.

## When building feature UI

- **Material 3 Expressive**: Always use the expressive tokens and components:
    - Prefer `TextStyle.Display` for screen-level headlines.
    - Use `TextField` for the expressive underlined look.
    - Ensure all spacing uses `MaterialTheme.spacers`.
- **Autofill & Identity**: Always provide semantic hints for text fields that support it (e.g. `contentType = ContentType.EmailAddress`).
- Prefer existing components and tokens over raw Material duplicates.
- `design-system-bootstrap` (if used in the app) adds convenience APIs; see `docs/guides/feature-generation.md` dependency note.

Roborazzi screenshot tests may live in this library; record/verify via Gradle tasks mentioned in the root `README.md`.
