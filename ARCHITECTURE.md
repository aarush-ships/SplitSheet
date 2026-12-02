# SplitSheet Architecture

- **Packages:** `model` (pure Kotlin models + `Long` minor-unit `CurrencyCode`), `data` (Room 2.6.1 via KSP, DAOs, DataStore `PrefsStore`, `SeedData`), `engine` (pure JVM-testable `SplitEngine`, `SettlementEngine`, `QuickParseEngine`, `ExportEngine`, `UpiEngine`), `ui/theme`, `ui/components`, `ui/sheets`.
- **Integer Minor-Unit Math:** All amounts stored as `Long` minor units with largest-remainder rounding so split sums always equal the exact expense total.
- **Single Source of Truth:** Expenses and settlements are the sole persisted financial records; balances, monthly summaries, and simplified transfers are computed dynamically so balance tables never desync.
- **Zero-Permission Android 13–15 Storage:** Receipt photos use `PickVisualMedia` copied as WebP into app-private `filesDir/receipts/`; JSON/CSV/Markdown exports use SAF `CreateDocument` opened with `"wt"` truncate mode.
