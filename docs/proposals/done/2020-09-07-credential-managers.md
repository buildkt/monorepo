# Implementation Plan: Production-Ready Auth with Biometrics and Credential Manager

Improve the authentication flow in the PriceTrack app by integrating `androidx.credentials` and `androidx.biometric` properly. This includes fixing the broken biometric flow, simplifying login with Credential Manager, and updating project documentation.

## User Review Required

> [!IMPORTANT]
> The implementation will change how credentials are saved and retrieved. Users will be prompted to save credentials after successful login and will see a Credential Manager selector (if available) when opening the login screen.

## Proposed Changes

### [Data Layer]

#### [MODIFY] [AuthRepository](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/domain/src/main/kotlin/com/buildkt/pricetrack/domain/repository/AuthRepository.kt)
- Update `saveCredentials` signature if needed.
- Ensure `biometricLogin` is well-defined.

#### [MODIFY] [AuthRepositoryImpl](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/data/src/main/kotlin/com/buildkt/pricetrack/data/AuthRepositoryImpl.kt)
- Fix the `IllegalStateException` in `biometricLogin` by providing a meaningful implementation (or keeping it as a wrapper for the actual login logic).
- Improve `saveCredentials` to handle `CreatePasswordRequest` and potentially `CreatePublicKeyCredentialRequest` (Passkeys) in the future.

---

### [Presentation Layer - Login]

#### [MODIFY] [LoginSideEffects](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/feature/authentication-login/src/main/kotlin/com/buildkt/pricetrack/feature/authenticationlogin/LoginSideEffects.kt)
- Implement `biometricLogin` correctly using `Activity` context.
- Implement an automatic credential retrieval trigger when the screen starts.
- Handle `GetCredentialResponse` correctly, supporting both `PasswordCredential` and `PublicKeyCredential` (if added).

#### [MODIFY] [LoginPane](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/feature/authentication-login/src/main/kotlin/com/buildkt/pricetrack/feature/authenticationlogin/LoginPane.kt)
- Trigger automatic credential retrieval in `LaunchedEffect`.
- Ensure the biometric button is still available for manual trigger if auto-fill was dismissed.

#### [MODIFY] [LoginIntent](file:///C:/Users/54351/Documents/GitHub/monorepo/samples/pricetrack/feature/authentication-login/src/main/kotlin/com/buildkt/pricetrack/feature/authenticationlogin/LoginIntent.kt)
- Add intents for auto-retrieval if necessary.

---

### [Documentation]

#### [MODIFY] [AGENTS.md](file:///C:/Users/54351/Documents/GitHub/monorepo/AGENTS.md)
- Add a new section for "Biometrics & Credential Manager" under "Presentation layer" or "Data layer".
- Document the requirement for `Activity` context in SideEffects when using Credential Manager.
- Document the pattern for simplified login.

## Verification Plan

### Automated Tests
- Run existing unit tests for `AuthRepositoryImpl` and `LoginReducer`.
- Add/update tests for `LoginSideEffects` (mocking `CredentialManager` will be tricky but I'll focus on the logic flow).

### Manual Verification
- Deploy to a device/emulator.
- Perform a manual login and verify the prompt to save credentials appears.
- Log out and return to the login screen; verify the Credential Manager selector appears automatically.
- Test the biometric button manually.
