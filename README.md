<p align="center"><img src="docs/logo.svg" width="112" height="112" alt="SplitSheet logo"></p>

<h1 align="center">SplitSheet</h1>

<p align="center"><strong>Offline expense splitting for Android, laid out like a spreadsheet. No ads, no account, no internet permission.</strong></p>

<p align="center">
  <a href="https://github.com/aarush-ships/SplitSheet/actions/workflows/build-apk.yml"><img alt="Build" src="https://img.shields.io/github/actions/workflow/status/aarush-ships/SplitSheet/build-apk.yml?branch=main&color=1D4ED8&style=flat-square&label=build"></a>
  <a href="https://github.com/aarush-ships/SplitSheet/releases/latest"><img alt="Release" src="https://img.shields.io/github/v/release/aarush-ships/SplitSheet?color=1D4ED8&style=flat-square&label=release"></a>
  <img alt="Android 8.0+" src="https://img.shields.io/badge/android-8.0%2B-1D4ED8?style=flat-square">
  <img alt="Kotlin" src="https://img.shields.io/badge/kotlin-Jetpack%20Compose-1D4ED8?style=flat-square">
  <a href="#how-it-works"><img alt="No internet permission" src="https://img.shields.io/badge/internet%20permission-none-1D4ED8?style=flat-square"></a>
  <a href="LICENSE"><img alt="License: MIT" src="https://img.shields.io/badge/license-MIT-1D4ED8?style=flat-square"></a>
  <a href="https://github.com/aarush-ships/SplitSheet/stargazers"><img alt="Stars" src="https://img.shields.io/github/stars/aarush-ships/SplitSheet?color=1D4ED8&style=flat-square"></a>
</p>

<p align="center"><a href="https://github.com/aarush-ships/SplitSheet/releases/latest">Download APK</a> · <a href="#interface-showcase">Screenshots</a> · <a href="#how-it-works">How it works</a> · <a href="#build-and-development">Build</a></p>

---

## Download

SplitSheet ships as a standalone APK, built by GitHub Actions.

| Specification | Details |
| :--- | :--- |
| **Current Version** | `v1.0.0` (Stable) |
| **Package Name** | `SplitSheet-v1.0.0.apk` |
| **Binary Size** | 17.6 MB (18,418,074 bytes) |
| **Minimum SDK** | Android 8.0 (API level 26) |
| **Target SDK** | Android 15 (API level 35) |
| **SHA-256 Checksum** | `6a4ab482abd14a9d26808d6187aec9cb389380f24ad947f6eb7b0f2591afae81` |
| **Downloads** | [Direct APK Download](https://github.com/aarush-ships/SplitSheet/releases/latest/download/SplitSheet-v1.0.0.apk) &middot; [Release Notes](https://github.com/aarush-ships/SplitSheet/releases/tag/v1.0.0) |

> **Installing:** Download the APK on your phone, open it, and allow "Install unknown apps" when Android asks.

---

## Overview

Most expense splitters want an account, show ads, or lock features behind a subscription. A shared spreadsheet avoids that, but doing the math on a phone is painful.

SplitSheet sits in between: a spreadsheet-style ledger that does the math for you and never leaves your phone.

1. **See everything in one table:** description, category, payer, split and status, side by side.
2. **Exact math:** amounts are stored as whole paise/cents, so splits always add up to the total.
3. **No internet permission:** the app can't send your data anywhere, because Android won't let it.
4. **Settle up quickly:** it works out the fewest payments needed, then opens your UPI app or shows a QR code.

---

## Interface Showcase

| Light Mode Ledger | Dark Mode & Quick Actions | Settlement & UPI QR | Itemized Split Inspector |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/01-ledger-light.png" width="220" alt="SplitSheet Light Mode Ledger" /> | <img src="docs/screenshots/02-ledger-dark.png" width="220" alt="SplitSheet Dark Mode Ledger" /> | <img src="docs/screenshots/03-settle-upi-qr.png" width="220" alt="SplitSheet Settlement QR" /> | <img src="docs/screenshots/04-inspector-itemized.png" width="220" alt="SplitSheet Itemized Inspector" /> |
| *Tabular ledger with sticky title column* | *Multi-select batch bar with in-memory undo* | *Level-H QR code and UPI intent launcher* | *Per-item receipt division with tax proration* |

---

## How It Works

### 1. No permissions to worry about
- The `AndroidManifest.xml` deliberately excludes `android.permission.INTERNET` and external storage permissions.
- Receipt photos come in through the system photo picker (`PickVisualMedia`) and are copied into the app's private storage.
- Backups and exports use the system file picker (`ACTION_CREATE_DOCUMENT`), so no storage permission is needed.

### 2. The ledger
- **Pinned first column:** the expense name stays put while the other columns scroll sideways.
- **Edit in place:** tap a payer, category or status to change it without leaving the table.
- **Aligned numbers:** amounts use tabular figures so decimals line up.
- **Undo:** the last 25 edits, deletes and bulk changes can be undone.

### 3. Split modes
Five ways to split, plus itemized receipts:

| Mode | Distribution Logic | Validation Constraint |
| :--- | :--- | :--- |
| **Equal** | Total amount divided uniformly across active members. | Largest-remainder algorithm handles residual minor units. |
| **Exact** | Custom values assigned per participant. | Sum of values must equal line item total exactly. |
| **Percentage** | Weighted proportional allocation. | Cumulative percentages must equal exactly 100.0%. |
| **Shares / Ratios** | Arbitrary weighting ratios (e.g., 2:1:1). | Ratios converted to integer quotas with deterministic rounding. |
| **100% IOU** | Direct individual liability. | Exactly one debtor and one creditor. |
| **Itemized Receipt** | Sub-item assignment with proportional tax and tip. | Line subtotals and fees reconciled to invoice aggregate. |

### 4. Fewer payments to settle up
Groups end up with debt loops (A owes B, B owes C, C owes A). SplitSheet nets everyone's balance and suggests a short list of payments that clears it:
- Computes each participant's signed net balance: $B_i = \sum \text{Paid} - \sum \text{Owed}$.
- Iteratively pairs the maximum creditor with the maximum debtor until all obligations reach zero.
- Reduces an $N$-person settlement network from up to $\frac{N(N-1)}{2}$ transactions to at most $N-1$ direct transfers.

### 5. Paying through UPI
- **UPI links:** builds a `upi://pay` link that opens Google Pay, PhonePe, Paytm, BHIM or any other UPI app.
- **QR codes:** draws the QR on the device, so it works without signal.
- **No middleman:** money goes straight between people; SplitSheet never touches it.

---

## Compared With Other Options

| | SplitSheet | Commercial Splitters | Spreadsheet Solutions |
| :--- | :--- | :--- | :--- |
| **Licensing** | Open Source (MIT) | Proprietary | Proprietary / SaaS |
| **Cost Model** | Free, No Ads | Subscription Tiers | Platform Fee |
| **Account Requirement** | None | Mandatory for all users | Workspace Login |
| **Network Dependency** | None (100% Offline) | Permanent Cloud Sync | Internet Connection |
| **Data Residency** | Local SQLite Database | Remote Commercial Cloud | Cloud Storage Provider |
| **Form Factor** | Mobile Tabular Grid | Vertical Card List | Desktop-Optimized Table |
| **Debt Simplification** | Automatic, Local | Paywalled or Cloud-Computed | Complex Formula Setup |
| **Payment Handoff** | Native UPI & QR Code | Manual or Third-Party Link | None |
| **Data Export** | JSON, CSV, Markdown | Restricted or Metered | Native File Formats |

---

## Build and Development

### Prerequisites
- Java Development Kit (JDK) 17
- Android SDK Platform 35
- Gradle 8.9 (Wrapper provided)

### Local Build Steps
Clone the repository and build the debug APK via the Gradle wrapper:

```bash
# Clone the repository
git clone https://github.com/aarush-ships/SplitSheet.git
cd SplitSheet

# Execute JVM engine unit test suite
./gradlew testDebugUnitTest

# Assemble runnable debug APK
./gradlew assembleDebug
```

The compiled binary is written to:
```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## Architecture & Directory Structure

```text
SplitSheet/
├── .github/
│   └── workflows/
│       └── build-apk.yml          # GitHub Actions CI/CD pipeline
├── docs/
│   └── screenshots/               # README screenshots
├── gradle/
│   └── libs.versions.toml         # Version catalog and dependency definitions
└── app/
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml# Zero-permission manifest declaration
        │   └── java/com/splitsheet/app/
        │       ├── MainActivity.kt# Edge-to-edge Compose host activity
        │       ├── model/         # Immutable domain models and minor-unit value objects
        │       ├── data/          # Room 2.6.1 database, entity DAOs, DataStore
        │       ├── engine/        # Pure JVM calculation engines (Split, Settle, UPI)
        │       └── ui/            # Jetpack Compose UI layer
        │           ├── theme/     # Typography, layout tokens, and color palettes
        │           ├── components/# BentoHeader, NotionExpenseTable, QuickAddBar
        │           └── sheets/    # InspectorSheet, SettleUpSheet, SettingsSheet
        └── test/
            └── java/com/splitsheet/app/engine/
                ├── SplitEngineTest.kt
                ├── SettlementEngineTest.kt
                ├── QuickParseEngineTest.kt
                ├── ExportEngineTest.kt
                └── UpiEngineTest.kt
```

---

## Docs

More detail lives in these files:

- [`ARCHITECTURE.md`](ARCHITECTURE.md) &mdash; Data flow, Room schema design, and concurrency model.
- [`DESIGN.md`](DESIGN.md) &mdash; Colors, spacing and contrast targets.
- [`SECURITY.md`](SECURITY.md) &mdash; Offline threat model and input sanitization specifications.
- [`CONTRIBUTING.md`](CONTRIBUTING.md) &mdash; Code conventions, test standards, and pull request guidelines.

---

## License

SplitSheet is released under the terms of the [MIT License](LICENSE).

<!-- more-from-aarush-ships -->

---

<p align="center">
  Built by <a href="https://github.com/aarush-ships"><strong>Aarush Gupta</strong></a> · <a href="https://github.com/aarush-ships?tab=repositories">See all projects</a>
</p>

<p align="center"><sub><strong>Developer tools:</strong> <a href="https://github.com/aarush-ships/mcpfort">MCP Fort</a> · <a href="https://github.com/aarush-ships/branchaudit">BranchAudit</a> · <a href="https://github.com/aarush-ships/jlc-lint">jlc-lint</a><br><strong>Android apps:</strong> <a href="https://github.com/aarush-ships/monoalarm">MonoAlarm</a> · <a href="https://github.com/aarush-ships/monofocus">MonoFocus</a> · <a href="https://github.com/aarush-ships/MonoSpend">MonoSpend</a> · <a href="https://github.com/aarush-ships/shrinkjet">ShrinkJet</a><br><strong>Self-hosted:</strong> <a href="https://github.com/aarush-ships/partigo">PartiGo</a></sub></p>
