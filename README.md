# SplitSheet

**An offline-first, zero-permission open-source Android expense splitter combining Notion-style tabular clarity with Apple HIG calm.**

![Platform](https://img.shields.io/badge/Android-API%2026%2B-137333?style=flat-square)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-007AFF?style=flat-square)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-1D1D1F?style=flat-square)
![Network](https://img.shields.io/badge/Internet%20Permission-None-166534?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-6E6E73?style=flat-square)

---

## Screenshots

| Light Mode · Notion Ledger | Dark Mode · Floating Bulk Actions | Smart Settle-Up · UPI QR | Expense Inspector · Itemized Split |
| :---: | :---: | :---: | :---: |
| ![Light Mode Ledger](docs/screenshots/01-ledger-light.png) | ![Dark Mode Bulk Bar](docs/screenshots/02-ledger-dark.png) | ![Settle Up & UPI QR](docs/screenshots/03-settle-upi-qr.png) | ![Expense Inspector](docs/screenshots/04-inspector-itemized.png) |

---

## Why SplitSheet

Most expense splitters force an awkward trade-off:
- Commercial apps (like Splitwise) paywall daily entries, itemized receipts, and basic trip workflows behind subscriptions and ad cooldowns.
- Existing open-source alternatives rely on traditional form-and-card lists and require Docker + PostgreSQL servers just to get started.

**SplitSheet** opens straight into a working, local-first tabular ledger on Android—zero accounts, zero cloud servers, zero daily caps, and zero internet or storage permissions.

---

## Core Features

### Notion-Style Tabular Ledger × Apple HIG
- **Spacious, scannable grid:** `54dp` rows, `14dp` horizontal cell padding, crisp `0.5dp`/`1dp` hairline dividers, and strict tabular numerals (`tnum`) so currency digits align vertically.
- **Sticky left column + synced horizontal scroll:** Keep the expense title, checkbox, and pin toggle anchored while smoothly scrolling through Date, Category, Paid By, Split Rule, Amount, Status, and optional toggleable columns (`Notes`, `Payment Method`, `Your Net Impact`).
- **Signature `2dp` Split-Proportion Hairline:** A quiet `2dp` proportional rail embedded along the sticky table header seam showing ledger balance progress at a glance.
- **WCAG AA ≥ 4.5:1 Semantic Color Pills:** Soft-tinted Light and Dark pill palettes across 6 statuses (`Settled`, `Pending`, `Partial`, `Flagged`, `Reimbursable`, `Waived`), 5 split modes, 8 categories, and 8 member avatar rings.

### Fast Input, Marking & Bulk Actions
- **Calm 3-Card Bento Header:** Plain-English Net Balance + `Settle Up` button, Monthly Shared Spend + Your Share, and clickable `Pending` / `Flagged` filter pills.
- **Natural-Language Quick-Add:** Type `"Dinner 1240 by Riya 50/50 #dining"` or `"Airport cab ₹420 iou Sam #travel"` with live-parsed preview chips and 1-tap recurring templates.
- **Inline Cell Editing:** Tap any Category, Payer, Split Rule, or Status pill directly in the table to update it without leaving the ledger.
- **Floating Bulk-Action Bar + Multi-Step Undo:** Long-press or multi-select rows to batch-mark Settled, change Category, Flag, Settle Selected, or Delete with an in-memory 25-step Undo stack.

### Deterministic Math, Itemized Receipts & Smart Settle-Up
- **Integer Minor-Unit Arithmetic:** All money is stored as `Long` minor units (paise/cents) with deterministic largest-remainder rounding—zero floating-point penny drift.
- **5 Split Modes + Itemized Line-Splitting:** Equal, Exact (with live remaining delta), Percent, Shares/Ratios (`2:1`), `100% IOU`, plus per-line itemized receipt splitting with proportional GST/tax and tip proration.
- **Min-Cash-Flow Debt Simplification:** Computes balances dynamically from expenses and settlements (never stale cached balance tables) and minimizes transfers across 2–8 members.
- **UPI Deep Link + Level-H QR + WhatsApp Summary:** Launches `upi://pay` intents safely, renders a crisp on-screen Level-H QR code fallback, and copies a clean WhatsApp-ready settlement breakdown. Never auto-marks paid on intent launch.
- **Zero-Permission Media & Backups:** Receipt photos use Android 13–15 Photo Picker (`PickVisualMedia`) copied as WebP into app-private `filesDir/receipts/`. Export/restore `.json`, `.csv`, and Notion-ready `.md` tables via Storage Access Framework (`"wt"` truncate mode).

---

## Building the APK

### Prerequisites
- **JDK 17**
- **Android SDK** (API 35, `minSdk` 26+)
- Android Studio Ladybug+ or Gradle CLI

### Build & Test Locally

```bash
# 1. Run the JUnit 4 engine test suite
./gradlew testDebugUnitTest

# 2. Assemble the runnable debug APK
./gradlew assembleDebug
```

Your compiled APK is output to:

```text
app/build/outputs/apk/debug/app-debug.apk
```

### Automatic APK Build via GitHub Actions
Push this repository to GitHub and `.github/workflows/build-apk.yml` automatically runs `./gradlew testDebugUnitTest assembleDebug` on every push/PR and uploads `splitsheet-debug-apk` as a downloadable workflow artifact.

---

## Project Structure

```text
SplitSheet/
├── .github/workflows/build-apk.yml        # Automated test + debug APK CI
├── docs/screenshots/                      # Light, Dark, Settle-Up/QR, Inspector previews
├── gradle/libs.versions.toml              # Centralized dependency catalog
├── app/src/main/
│   ├── AndroidManifest.xml                # Zero INTERNET / storage permissions + UPI <queries>
│   └── java/com/splitsheet/app/
│       ├── MainActivity.kt                # Edge-to-edge Compose host
│       ├── model/Models.kt                # Pure Kotlin models & Long minor-unit CurrencyCode
│       ├── data/                          # Room 2.6.1 (KSP), DAOs, DataStore PrefsStore, SeedData
│       ├── engine/                        # Pure JVM-testable Split, Settlement, QuickParse, Export, UPI engines
│       └── ui/
│           ├── UiState.kt                 # Unidirectional UI state
│           ├── SplitSheetViewModel.kt     # Reactive Room Flows + 25-step Undo stack
│           ├── SplitSheetApp.kt           # Main scaffold & tab wiring
│           ├── theme/                     # Apple HIG Light/Dark Tokens & Typography (tnum)
│           ├── components/                # BentoHeader, NotionExpenseTable, QuickAddBar, Pickers, BulkBar
│           └── sheets/                    # ExpenseInspectorSheet, SettleUpSheet, SettingsAndBackupSheet
└── app/src/test/java/com/splitsheet/app/engine/
    ├── SplitEngineTest.kt
    ├── SettlementEngineTest.kt
    ├── QuickParseEngineTest.kt
    ├── ExportEngineTest.kt
    └── UpiEngineTest.kt
```

---

## Documentation

- [`DESIGN.md`](DESIGN.md) — Locked Atelier v3.1 + Hallmark visual design system & WCAG contrast tables
- [`ARCHITECTURE.md`](ARCHITECTURE.md) — Package map, integer minor-unit math, and zero-permission Android storage flows
- [`SECURITY.md`](SECURITY.md) — Offline isolation, UPI URI encoding safety, and strict JSON backup validation
- [`AUDIT_REPORT.md`](AUDIT_REPORT.md) — Debloat Code, Hallmark, and Atelier v3.1 verification scorecard
- [`CONTRIBUTING.md`](CONTRIBUTING.md) — Anti-bloat Kotlin style & PR checklist

## License

Licensed under the [MIT License](LICENSE).
