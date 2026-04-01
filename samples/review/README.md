# Review Sample

Demonstrates a multi-step product review flow.

## Screens

| Screen | Route | Description |
|--------|-------|-------------|
| Review Item | `review/item` | Select item to review |
| Review Rating | `review/rating` | Star rating and written review |
| Review Summary | `review/summary` | Confirm and submit review |

## Architecture

- **Domain:** No domain models (presentation-only)
- **Data:** In-memory (no persistence)
- **Presentation:** 3-step review wizard

## Key Patterns Demonstrated

- Multi-step wizard navigation
- Star rating component
- Text input for review content
- State accumulation across wizard steps
- Summary/confirmation pattern
- PascalCase reducer definitions

## Flow

1. **Item Selection:** User selects the product to review
2. **Rating:** User provides star rating (1-5) and optional written review
3. **Summary:** User reviews their input and confirms submission

## Dependencies

- Uses: `library/design-system`, `library/mvi`
- Data: In-memory

## Usage

This sample is wired into the showcase and playground apps. To run:

```bash
./gradlew :apps:showcase-app:installDebug
```
