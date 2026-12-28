# Agent notes: `docs/guides/`

This directory holds **specifications and generation guides** for new apps and features.

| File | Use |
|------|-----|
| `feature-generation.md` | **Main** reference: module layout, MVI file templates, Room, navigation, Hilt, checklist |
| `app-specification-template.md` | Product-level spec for a whole app (tabs, screens, models) before code generation |
| `backend-generation.md` | Building a Ktor server for an app, or adding a resource to one, with `library/backend` |
| `testing.md` | Guide for writing unit, integration, and screenshot tests |
| `accessibility.md` | Best practices for accessible Compose UI |

For a short product or UX brief plus screenshots, prefer `docs/specs/` (see root **`AGENTS.md`**) and still implement using `feature-generation.md`.
