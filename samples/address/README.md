# Address Sample

Demonstrates CRUD operations for addresses with Room database persistence.

## Screens

| Screen | Route | Description |
|--------|-------|-------------|
| Address List | `address/list` | Lists all saved addresses with edit/delete actions |
| Create Address | `address/create` | Form to add a new address |
| Edit Address | `address/edit/{id}` | Form to modify an existing address |

## Architecture

- **Domain:** `Address` model, `AddressRepository` interface
- **Data:** Room database with `AddressDao`, `AddressDto`
- **Presentation:** 3 screens following MVI pattern

## Key Patterns Demonstrated

- Full CRUD operations with Room database
- Navigation with route arguments (`addressId`)
- Form validation in SideEffects
- Repository pattern with DAO abstraction
- PascalCase reducer definitions

## Dependencies

- Uses: `library/design-system`, `library/mvi`
- Data: Room database

## File Structure

```
address/
├── domain/
│   ├── Address.kt           # Domain model
│   └── AddressRepository.kt # Repository interface
├── data/
│   ├── AddressRepositoryImpl.kt
│   └── local/
│       ├── AddressDao.kt
│       └── AddressDto.kt
└── presentation/
    ├── listing/             # List screen
    ├── create/              # Create screen
    └── edit/                # Edit screen
```

## Usage

This sample is wired into the showcase and playground apps. To run:

```bash
./gradlew :apps:showcase-app:installDebug
```
