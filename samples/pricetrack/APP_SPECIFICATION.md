# PriceTrack App

**Package:** `com.buildkt.pricetrack`
**Description:** Offline-first grocery price tracker. Products and supermarkets are stored locally in Room; each product can have multiple price records per supermarket with amount and timestamp.

## Data model

| Entity | Fields |
|--------|--------|
| **Product** | Optional `nameLocal` (Spanish), optional `nameDutch` — at least one required |
| **Supermarket** | `name`, `logoUri` (image URL), `mapsLink` (Google Maps) |
| **ProductPrice** | `productId`, `supermarketId`, `amountCents`, `recordedAtMillis` |

## Screens

1. **Products** — list, add, delete, open detail, open supermarkets
2. **Product detail** — prices per supermarket, add/edit/delete price, edit product
3. **Add/Edit product** — bilingual names
4. **Supermarkets** — list, add, edit, delete
5. **Supermarket form** — name, logo URL, maps link
6. **Price form** — supermarket picker, euro amount, recorded time shown when editing
7. **Account** — menu with login/logout and profile link
8. **Profile Details** — view user account information

## Running

| Target | How |
|--------|-----|
| **Standalone APK** | Run `:apps:pricetrack` (`applicationId` `com.buildkt.pricetrack`) |
| **Playground** | Open **PriceTrack** from the sample launcher |
| **Showcase** | Launch from the apps showcase flow list |
