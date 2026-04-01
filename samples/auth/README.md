# Auth Sample

Demonstrates a signup/authentication flow with form validation.

## Screens

| Screen | Route | Description |
|--------|-------|-------------|
| Signup | `sign_in` | Registration form with username, email, password |

## Architecture

- **Domain:** No domain models (presentation-only)
- **Data:** In-memory (no persistence)
- **Presentation:** Single screen with extensive form validation

## Key Patterns Demonstrated

- Form validation using SideEffects
- Real-time field validation (username, email, password)
- Password visibility toggle
- Error state management
- Social login button placeholders
- PascalCase reducer definition (`SignupReducer`)

## Validation Rules

- **Username:** Required, minimum 3 characters
- **Email:** Required, valid email format
- **Password:** Required, minimum 8 characters

## Dependencies

- Uses: `library/design-system`, `library/mvi`
- Data: In-memory

## Usage

This sample is wired into the showcase and playground apps. To run:

```bash
./gradlew :apps:showcase-app:installDebug
```
