# Google sign-in

"Sign in with Google" through Credential Manager, for apps whose own server verifies the ID token (such as
`library/backend/auth`).

```kotlin
val googleSignIn: GoogleSignIn = CredentialManagerGoogleSignIn(credentialManager, activityProvider, webClientId)

if (googleSignIn.isAvailable) {              // false without a client id: hide the button
    val token = googleSignIn.requestIdToken() // shows Google's account chooser
    api.signInWithGoogle(token.idToken, token.nonce)
}
```

Cancelling throws a `GetCredentialCancellationException`; treat it as "nothing happened", not as an error.

## Setup

In one Google Cloud project, create two OAuth clients:

1. **Web application**: its client id is the `webClientId` above and the server's `GOOGLE_CLIENT_ID`. The server only
   accepts tokens issued for it.
2. **Android**: the app's package name and the SHA-1 of its signing certificate, one client per certificate (debug,
   release, Play). Its id isn't used anywhere, but without it Google refuses to sign in.

A client id isn't a secret. Still, keep it in `local.properties` or the CI environment, so forks use their own.
