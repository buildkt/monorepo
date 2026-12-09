# PriceTrack

The reference app: an offline-first price tracker with Room as the source of truth, a Supabase backend synced in the
background, authentication and 12 feature modules. See the root `AGENTS.md` and `docs/guides/feature-generation.md`
for the patterns it shows.

## Setup

The Supabase API key isn't in the source. Add it to the git-ignored `local.properties` at the repository root:

```properties
pricetrack.supabase.apiKey=<your Supabase publishable key>
```

`composition/build.gradle.kts` turns it into `BuildConfig.SUPABASE_API_KEY`, which `RemoteModule` sends. CI can set the
`PRICETRACK_SUPABASE_API_KEY` environment variable instead. Without a key the app still builds and works offline, but
its Supabase requests fail authentication.

Only the publishable key belongs here: it's meant for clients and is limited by Supabase's row-level security. Never
put a service-role key in an app.

## Logging

`RemoteModule` logs HTTP traffic in debug builds only, with the `apikey` and `Authorization` headers masked. Release
builds don't log requests.
