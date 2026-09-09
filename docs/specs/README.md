# Feature specifications (for humans and agents)

Use this folder for **written use cases** and **UI reference images** before or during implementation. Keeping specs here makes it easy to `@`-reference paths in Cursor and to review history in git.

## Suggested layout

```
docs/specs/
  README.md                 ← this file
  _TEMPLATE_FEATURE_SPEC.md ← copy starter
  <feature-slug>/
    README.md               ← narrative + acceptance criteria
    images/                 ← optional screenshots
      01-home.png
      02-detail.png
```

You may use a single file `docs/specs/<feature-slug>.md` instead of a folder if there are no images.

## Workflow

1. Copy `_TEMPLATE_FEATURE_SPEC.md` to your feature path and replace placeholders.
2. Export screenshots from Figma, the emulator, or the web app into `images/`. Use descriptive file names.
3. In chat, ask the agent to implement using `@docs/specs/<feature-slug>/README.md` and `@docs/guides/feature-generation.md` (and optionally `@AGENTS.md`).
4. When screens are done, you can add Roborazzi or manual QA notes in the same spec file for traceability.

## Images

- Prefer **PNG** for UI; **JPEG** is fine for photos.
- Keep dimensions reasonable (e.g. width 720–1440px) so tools and git stay fast.
- If a spec is exploratory only, you can still keep it on a branch without merging images to `main`.

For repository-wide agent conventions, see the root **`AGENTS.md`**.
