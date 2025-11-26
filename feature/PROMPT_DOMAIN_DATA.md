Generate the necessary domain and data layer files for a new feature that supports CRUD (Create, Read, Update, Delete) operations, using 'Address' as the example.

## Special Conditions
- The API service should be simulated using a `Fake` implementation with an in-memory `MutableStateFlow<List<*>>` to mimic a database.
- All API calls must be simulated with a `kotlinx.coroutines.delay` of 1-2 seconds to represent network latency.
- The repository implementation must include robust error handling, such as checking for non-existent IDs on update/delete operations and returning an `Err` result.

## Data Flow & State - General Guidelines
*   **Data Transfer Objects (DTOs):** DTOs in the `data` layer should be distinct from the domain models. The repository is responsible for mapping between them.
*   **Repository Pattern:** The `domain` layer defines the repository `interface`, which dictates the contract. The `data` layer provides the `implementation` of this interface.
*   **Use Cases:** Each primary operation (e.g., `GetAddresses`, `AddAddress`, `DeleteAddress`) 
    should be encapsulated in its own Use Case class within the `domain` layer. Use Cases should depend on the repository interface, not the implementation.
*   **Result Handling:** All repository and use case methods that perform I/O must return a 
    `com.github.michaelbull.result.Result<T, E>`, where `E` is a custom `Failure` sealed interface.

## Context
I am building a multi-module Android application following clean architecture principles. 
- The `domain` layer is pure Kotlin and contains business logic (Use Cases) and repository interfaces. 
- The `data` layer handles data fetching and depends on the `domain` layer.

My project uses:
*   **Hilt** for dependency injection.
*   **kotlin-result** (`com.github.michaelbull.result`) for explicit error handling.

Your task is to act as an expert Android developer specializing in clean architecture and generate all the necessary Kotlin files for the `domain` and `data` layers of a new feature.
## Instructions for Generation:
1.  **Analyze the Feature:** Understand the requirements for a standard CRUD feature (e.g., Address management).
2.  **Generate `domain/model`:** Create the core `Address` data class for the domain layer.
3.  **Generate `domain/repository/YourFeatureRepository.kt`:** Create the repository `interface` with methods for all CRUD operations (`get`, `add`, `update`, `delete`).
4.  **Generate `domain/usecase` files:** Create a separate Use Case class for each CRUD operation. Each use case should have a single `invoke` function.
5.  **Generate `data/source/remote/api/YourFeatureApiService.kt`:** Create the Retrofit service `interface`. For this prompt, also create a `FakeYourFeatureApiService` that implements this interface and uses a `MutableStateFlow` to simulate a remote data source.
6.  **Generate `data/source/remote/dto/YourFeatureDto.kt`:** Create the DTO data class for the `data` layer and include `toDomain()` mapping functions.
7.  **Generate `data/repository/YourFeatureRepositoryImpl.kt`:** Implement the `domain` repository interface. This class will depend on the `ApiService`, handle the mapping from DTO to domain models, and wrap results in `Ok` or `Err`.
8.  **Generate DI Module:** Create a Hilt module in the `data` layer that provides the `ApiService` (the fake implementation for now) and binds the `YourFeatureRepositoryImpl` to the `YourFeatureRepository` interface.

## Final Output
Please provide the complete code for each of the files, formatted correctly within separate Kotlin code blocks. Do not add any extra explanations outside of the code blocks.
