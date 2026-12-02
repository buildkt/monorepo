# Implementation Plan: Production-Ready Auth with Biometrics

Enhance the authentication flows in the PriceTrack app to be production-ready and integrate biometric (fingerprint) authentication using the Credential Manager and Biometric APIs.

## User Review Required

> [!IMPORTANT]
> Biometric authentication will require the user to have previously logged in successfully to "link" their credentials. The plan includes storing a persistent flag to indicate if biometrics should be offered.

## Proposed Changes

### Build Configuration

#### [MODIFY] [libs.versions.toml](file:///C:/Users/54351/Documents/GitHub/monorepo/gradle/libs.versions.toml)
- Add `androidx.biometric` and `androidx.credentials` dependencies.

#### [MODIFY] [build.gradle.kts (app)](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/app/build.gradle.kts)
- Add biometric and credentials dependencies to the app module.

### Data Layer

#### [MODIFY] [SessionManager.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/data/src/main/kotlin/com/buildkt/pricetrack/data/local/SessionManager.kt)
- Add support for storing whether biometric login is enabled.
- Add methods to store/retrieve encrypted credentials (optional, or rely on Credential Manager).

#### [MODIFY] [AuthRepository.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/domain/src/main/kotlin/com/buildkt/pricetrack/domain/repository/AuthRepository.kt)
- Add `biometricLogin` method.
- Add `isBiometricAvailable` check.

#### [MODIFY] [AuthRepositoryImpl.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/data/src/main/kotlin/com/buildkt/pricetrack/data/AuthRepositoryImpl.kt)
- Implement biometric login logic using `CredentialManager`.

### Presentation Layer (Authentication Login)

#### [MODIFY] [LoginUiState.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/feature/authentication-login/src/main/kotlin/com/buildkt/pricetrack/feature/authenticationlogin/LoginUiState.kt)
- Add `isBiometricAvailable` flag.

#### [MODIFY] [LoginIntent.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/feature/authentication-login/src/main/kotlin/com/buildkt/pricetrack/feature/authenticationlogin/LoginIntent.kt)
- Add `BiometricLogin` intent.

#### [MODIFY] [LoginReducer.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/feature/authentication-login/src/main/kotlin/com/buildkt/pricetrack/feature/authenticationlogin/LoginReducer.kt)
- Handle biometric availability update.

#### [MODIFY] [LoginSideEffects.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/feature/authentication-login/src/main/kotlin/com/buildkt/pricetrack/feature/authenticationlogin/LoginSideEffects.kt)
- Implement `BiometricLogin` side effect.
- Add check for biometric availability on start.

#### [MODIFY] [LoginPane.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/feature/authentication-login/src/main/kotlin/com/buildkt/pricetrack/feature/authenticationlogin/LoginPane.kt)
- Add a biometric login button (e.g., fingerprint icon) when available.

### Presentation Layer (Account Menu / Settings)

#### [MODIFY] [AccountMenuPane.kt](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/feature/account-menu/src/main/kotlin/com/buildkt/pricetrack/feature/accountmenu/AccountMenuPane.kt)
- Add an option to enable/disable biometric login.

## Verification Plan

### Automated Tests
- Unit tests for `AuthRepositoryImpl` with mocked `CredentialManager`.
- Reducer tests for new login states.

### Manual Verification
- Deploy to a physical device or emulator with biometric support.
- Verify that the biometric login option appears after the first successful login.
- Test successful and failed biometric authentication.
- Verify Credential Manager integration (saving/retrieving credentials).
