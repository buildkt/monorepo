# Agent notes: `template/`

This directory holds **specifications and generation guides** for new apps and features.

| File | Use |
|------|-----|
| `FEATURE_GENERATION.md` | **Main** reference: module layout, MVI file templates, Room, navigation, Hilt, checklist |
| `APP_SPECIFICATION_TEMPLATE.md` | Product-level spec for a whole app (tabs, screens, models) before code generation |

For a short product or UX brief plus screenshots, prefer `docs/specs/` (see root **`AGENTS.md`**) and still implement using `FEATURE_GENERATION.md`.

The `feature/` subtree under `template/` is a minimal **skeleton module**; real apps live under `apps/`.
