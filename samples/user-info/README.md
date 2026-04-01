# User Info Sample

Demonstrates user information form with address integration and Room persistence.

## Screens

| Screen | Route | Description |
|--------|-------|-------------|
| User Info | `user_info` | Form for name, email, and linked address |

## Architecture

- **Domain:** User info model, `UserInfoRepository` interface
- **Data:** Room database for persistence
- **Presentation:** Single screen with MVI pattern

## Key Patterns Demonstrated

- Form input handling
- Integration with address sample (linked address selection)
- Room database persistence
- Repository pattern with DAO
- Hilt dependency injection
- PascalCase reducer definitions

## Features

- First name and last name input
- Email input with validation
- Address selection (integrates with address sample)
- Save to local database

## Dependencies

- Uses: `library/design-system`, `library/mvi`
- Integrates: `samples/address`
- Data: Room database
- DI: Hilt

## Usage

This sample is wired into the showcase and playground apps. To run:

```bash
./gradlew :apps:showcase-app:installDebug
```
