# Agent notes: `library/backend/`

Reusable JVM libraries for Ktor servers. What each one does is in [`README.md`](README.md); how to build a server with
them is in [`docs/guides/backend-generation.md`](../../docs/guides/backend-generation.md).

- **Nothing about an app** belongs here: no app routes, DTOs, table names or texts. Add something only when a sample
  uses it.
- **Constructors take** the `Clock`, dispatchers and scopes. No DI framework, no `System.getenv`, no `Clock.systemUTC()`.
- **No secret in `toString()`**: settings classes that hold one override it.
- **Migrations** are in `src/main/resources/db/<library>`, with a history table of their own. Never edit one that has
  been released; add the next.
- **Tests** use `TestPostgres` and `TestClock`, not Docker, H2 or `Thread.sleep`.
- `library/backend` never depends on Android modules or on `samples/`. Lint and `assertModuleGraph` run here too.
