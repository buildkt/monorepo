# Credit Card Sample

Demonstrates a multi-step credit card entry wizard with field validation.

## Screens

| Screen | Route | Description |
|--------|-------|-------------|
| Card Number | `card/number` | Enter and validate credit card number |
| Expiry Date | `card/expiry` | Enter card expiration date |
| CVV | `card/cvv` | Enter card security code |
| Review | `card/review` | Review entered card details |

## Architecture

- **Domain:** Validators (`CardNumberValidator`, `ExpiryDateValidator`)
- **Data:** In-memory (no persistence)
- **Presentation:** 4-step wizard with progressive disclosure

## Key Patterns Demonstrated

- Multi-step wizard navigation
- Field-specific validation logic
- Credit card number formatting (Luhn algorithm)
- Expiry date validation (MM/YY format)
- CVV validation
- State passing between wizard steps

## Validation

- **Card Number:** 16 digits, Luhn checksum validation
- **Expiry:** MM/YY format, future date required
- **CVV:** 3-4 digits

## Dependencies

- Uses: `library/design-system`, `library/mvi`
- Data: In-memory

## Usage

This sample is wired into the showcase and playground apps. To run:

```bash
./gradlew :apps:showcase-app:installDebug
```
