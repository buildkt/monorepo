# Product Sample

Demonstrates product catalog with CRUD operations and remote API integration.

## Screens

| Screen | Route | Description |
|--------|-------|-------------|
| Product List | `product/list` | Paginated list of products |
| Product Detail | `product/detail/{id}` | Product details view |
| Create Product | `product/create` | Form to add new product |
| Edit Product | `product/edit/{id}` | Form to modify product |

## Architecture

- **Domain:** `Product` model, `ProductRepository` interface
- **Data:** Remote API (mock implementation)
- **Presentation:** 4 screens with full CRUD support

## Key Patterns Demonstrated

- Remote API integration pattern
- Pagination with Paging 3
- Product listing with images (Coil)
- Create/Edit forms
- Navigation with route arguments
- Sealed interface routes (`ProductRoutes`)

## Dependencies

- Uses: `library/design-system`, `library/mvi`
- Data: Remote API (mock)
- Images: Coil

## File Structure

```
product/
├── domain/
│   ├── Product.kt
│   └── repository/ProductRepository.kt
├── data/
│   ├── ProductRepositoryImpl.kt
│   └── remote/
│       └── FakeProductApiService.kt
└── presentation/
    ├── list/
    ├── detail/
    ├── create/
    └── edit/
```

## Usage

This sample is wired into the showcase and playground apps. To run:

```bash
./gradlew :apps:showcase-app:installDebug
```
