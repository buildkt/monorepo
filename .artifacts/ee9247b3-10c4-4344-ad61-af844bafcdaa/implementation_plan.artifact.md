# Implementation Plan - Image Uploading with Supabase Storage

Implement image uploading to Supabase Storage using Ktor directly, and update the product creation/update flow to store image paths instead of full URLs.

## Proposed Changes

### [Data Layer]

#### [MODIFY] [ProductDto.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/data/src/main/kotlin/com/buildkt/pricetrack/data/remote/ProductDto.kt)
- Rename `imageUrl` to `imagePath` and use `@SerialName("image_path")`.
- Add an extension function to construct the full `imageUrl` using a base Supabase URL.

#### [MODIFY] [ProductEntity.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/data/src/main/kotlin/com/buildkt/pricetrack/data/local/ProductEntity.kt)
- Rename `imageUrl` to `imagePath` in `ProductEntity` and `ProductWithMinPrice`.
- Update `toDomain` and `toEntity` mappers.

#### [MODIFY] [ProductRemoteDataSource.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/data/src/main/kotlin/com/buildkt/pricetrack/data/remote/ProductRemoteDataSource.kt)
- Add `uploadProductImage(path: String, imageBytes: ByteArray, contentType: ContentType): String`.
- Update `createProduct` and `updateProduct` to accept `imagePath` and send `image_path` in the request body.

#### [MODIFY] [ProductRepositoryImpl.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/data/src/main/kotlin/com/buildkt/pricetrack/data/ProductRepositoryImpl.kt)
- Update `create` and `update` to handle optional image bytes.
- Orchestrate the upload flow: upload image if bytes are provided, get the path, then create/update the product record.
- Inject the Supabase base URL (or use a constant) to build the `imageUrl` for the domain model.

### [Domain Layer]

#### [MODIFY] [Product.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/domain/src/main/kotlin/com/buildkt/pricetrack/domain/Product.kt)
- Rename `imageUrl` to `imagePath` (optional, but consistent with DB) or keep `imageUrl` and add `imagePath`. Given the user's advice, I'll store `imagePath` and keep `imageUrl` as a computed property or just `imageUrl`. I'll go with keeping `imageUrl` for UI but sourcing it from `imagePath`.

#### [MODIFY] [ProductRepository.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/domain/src/main/kotlin/com/buildkt/pricetrack/domain/repository/ProductRepository.kt)
- Update `create` and `update` signatures to accept optional `imageBytes: ByteArray?` and `contentType: String?`.

## Verification Plan

### Automated Tests
- Add a unit test for `ProductRemoteDataSource` (if a mock web server is available, or just mock `HttpClient`).
- Verify path-to-URL mapping logic.

### Manual Verification
- Deploy the app and test product creation with an image.
- Verify the image is visible in the list and detail screens.
- Check Supabase Storage dashboard to confirm the file exists in the `product-images` bucket.
