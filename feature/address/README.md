# Address Feature
This directory contains the complete, encapsulated "Address" feature. It is designed following 
Clean Architecture principles, separating concerns into distinct modules.

## Modules
The Address feature is divided into the following four modules:

### 1. `address-domain`
*   **Purpose**: Contains the core business logic and rules of the Address feature.
*   **Contents**:
    *   **Use Cases / Interactors**: Classes that orchestrate the business logic (e.g., `GetAddressUseCase`, `SaveAddressUseCase`).
    *   **Repository Interfaces**: Defines the contracts for data operations (e.g., `AddressRepository`), which the `data` module will implement.
    *   **Domain Models**: Pure data structures representing the core business entities, free from any platform-specific dependencies.
*   **Key Rule**: This is the most independent layer. It has no dependencies on Android, UI frameworks, or specific data sources.

### 2. `address-data`
*   **Purpose**: Implements the data-handling logic defined by the `domain` module's repository interfaces.
*   **Contents**:
    *   **Repository Implementations**: Concrete implementations of the `AddressRepository` interface.
    *   **Data Sources**: Classes responsible for fetching and storing data (e.g., `AddressRemoteDataSource` for network calls, `AddressLocalDataSource` for database operations using Room).
    *   **Mappers**: Functions to convert network DTOs or database entities into domain models.
    *   **Network API Definitions**: Retrofit interfaces for communicating with the backend.
    *   **Room Database Definitions**: DAOs and Entity classes for local persistence.
*   **Key Rule**: This module is responsible for *where* the data comes from and *how* it is fetched and stored.

### 3. `address-presentation`
*   **Purpose**: Handles the UI and user interaction. It connects the user's actions to the business logic in the `domain` module.
*   **Contents**:
    *   **View / Composable Screens**: The UI screens for displaying and inputting address information.
    *   **ViewModel / Reducer / Presenter**: Classes that manage UI state, process user input, and call domain use cases.
    *   **UI Models**: Data classes specifically tailored for display on the screen.
*   **Key Rule**: This layer is responsible for *how* the data is presented to the user and for collecting user input. It depends on the `domain` module to execute business logic.

### 4. `address-template`
*   **Purpose**: Defines how a customer can adopt the feature.
*   **Contents**:
    *   `Configuration`: The main interface that other features use to interact with this one, it defines the screen configuration.
    *   Navigation routes or destinations exposed to the rest of the application.
*   **Key Rule**: Clone this module and adopt the customer solution.
