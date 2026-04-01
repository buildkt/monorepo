# Checkout Sample

Demonstrates a simple checkout process screen.

## Screens

| Screen | Route | Description |
|--------|-------|-------------|
| Checkout | `checkout` | Order summary and checkout form |

## Architecture

- **Domain:** No domain models (presentation-only)
- **Data:** In-memory (no persistence)
- **Presentation:** Single screen with MVI pattern

## Key Patterns Demonstrated

- Order summary display
- Checkout form handling
- Payment processing flow
- PascalCase reducer definition (`CheckoutReducer`)

## Dependencies

- Uses: `library/design-system`, `library/mvi`
- Data: In-memory

## Usage

This sample is wired into the showcase and playground apps. To run:

```bash
./gradlew :apps:showcase-app:installDebug
```
