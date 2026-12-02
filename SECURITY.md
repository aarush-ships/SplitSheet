# Security & Privacy Policy — SplitSheet

- **Zero Network Access:** No `INTERNET` or `ACCESS_NETWORK_STATE` permissions; zero analytics or telemetry SDKs.
- **Safe UPI Deep Links:** Strictly URL-encoded `pa`, `pn`, `am`, `cu=INR`, `tn` parameters; launching a UPI app never auto-marks an expense as settled.
- **Strict Backup Validation:** `ExportEngine.fromJsonBackup` enforces `ignoreUnknownKeys = false`, positive settlement amounts, non-negative expenses, and member referential integrity before writing to Room.
- **App-Private Receipt Storage:** Receipts are copied into `filesDir/receipts/` with sanitized filenames and never require broad gallery permissions.
