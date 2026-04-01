# Account Sample

Demonstrates a simple user profile screen with MVI pattern.

## Screens

| Screen | Route | Description |
|--------|-------|-------------|
| Profile | `account/profile` | Displays user profile with avatar and info |

## Architecture

- **Domain:** No domain models (uses presentation-only state)
- **Data:** In-memory (no persistence)
- **Presentation:** Single screen with MVI pattern

## Key Patterns Demonstrated

- Basic MVI setup with `@MviScreen` annotation
- Profile display with avatar and user details
- Integration with address and user-info samples
- PascalCase reducer definition (`ProfileReducer`)

## Dependencies

- Uses: `library/design-system`, `library/mvi`
- Integrates: `samples/address`, `samples/user-info`
- Data: In-memory

## Usage

This sample is wired into the showcase and playground apps. To run:

```bash
./gradlew :apps:showcase-app:installDebug
```
