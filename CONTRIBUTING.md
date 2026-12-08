# Contributing to SplitSheet

Keep changes small, idiomatic, and free of boilerplate.

- **Keep Kotlin simple:** No comments that just restate the code, and no `*RepositoryImpl` / `*UseCase` layers without a reason. Prefer pure engine functions, `data class` models, and direct Room DAOs.
- **Integer Minor Units Only:** Store and calculate all currency as `Long` minor units (paise/cents). Never use `Float`/`Double` for stored balances.
- **No new permissions:** Never add `INTERNET`, `READ_EXTERNAL_STORAGE`, or `READ_MEDIA_IMAGES`.
- **Verify Before PR:** Run `./gradlew testDebugUnitTest assembleDebug` and ensure all unit tests pass.
