Generate the necessary domain and data layer files for a new feature that supports CRUD (Create, Read, Update, Delete) 
operations, using 'Address' as the example.

## Special Conditions
- The API service should be simulated using a `Fake` implementation with an in-memory `MutableStateFlow<List<*>>` to mimic a database.
- All API calls must be simulated with a `kotlinx.coroutines.delay` of 1-2 seconds to represent network latency.
- The repository implementation must include robust error handling, such as checking for non-existent IDs on update/delete operations.
- The repository should handle a local cache. Identify if the data should be cached in a data base or `DataStore`.
- If the cache uses a data base, use `Room`.

## Data Flow & State - General Guidelines
*   **Data Transfer Objects (DTOs):** DTOs in the `data` layer should be distinct from the domain models. 
    The repository is responsible for mapping between them.
*   **Repository Pattern:** The `domain` layer defines the repository `interface`, which dictates the contract. 
    The `data` layer provides the `implementation` of this interface.
*   **Use Cases:** Are not needed.
*   **Result Handling:** All repository and use case methods that perform I/O must return a 
    the domain class or throw an exception.

## Context
I am building a multi-module Android application following clean architecture principles. 
- The `domain` layer is pure Kotlin and contains business logic and repository interfaces. 
- The `data` layer handles data fetching and depends on the `domain` layer.
```
│───domain
│    ├─── YourModelClass.kt
│    └─── repository
│       └───YourFeatureRepositoryImpl.kt
│
└───data
     ├─── YourFeatureRepository.kt
     ├─── remote
     │   ├─── YourDto.kt
     │   └─── YourFeatureApiService.kt
     └─── local
         └─── YourFeatureDao.kt

```

My project uses:
*   **Hilt** for dependency injection.

Your task is to act as an expert Android developer specializing in clean architecture and generate all the necessary Kotlin files for the `domain` and `data` layers of a new feature.
## Instructions for Generation:
1. **Analyze the Feature:** Understand the requirements for a standard CRUD feature (e.g., Address management).
2. **Generate `domain`:** Create the core model data class for the domain layer and repository interfaces.
3. **Generate `data`:** Create the repository, and the remote and local packages, with their implementation.
4. **Generate DI Module:** Create a Hilt module in the `data` layer that provides the `ApiService` (the fake implementation for now) and binds the `YourFeatureRepositoryImpl` to the `YourFeatureRepository` interface.

## Final Output
Please provide the complete code for each of the files, formatted correctly within separate Kotlin code blocks. 
Do not add any extra explanations outside of the code blocks.
