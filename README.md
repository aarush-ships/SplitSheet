# SplitSheet

<p align="center">
  <strong>Offline-first, zero-permission expense splitting for Android.</strong><br>
  Engineered with Notion-grade tabular clarity and Apple Human Interface Guidelines restraint.<br>
  Zero advertisements. Zero account requirements. Zero telemetry.
</p>

<p align="center">
  <a href="https://github.com/aarush-ships/SplitSheet/releases/latest">
    <img src="https://img.shields.io/badge/Download_APK-v1.0.0-0969da?style=for-the-badge&logo=android&logoColor=white" alt="Download APK" />
  </a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android_8.0+_(API_26+)-24292f?style=flat-square&logo=android&logoColor=white" alt="Platform" />
  <img src="https://img.shields.io/badge/Language-Kotlin_2.0-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Language" />
  <img src="https://img.shields.io/badge/UI-Jetpack_Compose_Material_3-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="UI" />
  <img src="https://img.shields.io/badge/Network_Permission-None_(Isolated)-0969da?style=flat-square" alt="Network Permission: None" />
  <img src="https://img.shields.io/badge/Build-Passing-2ea44f?style=flat-square" alt="Build Status" />
  <img src="https://img.shields.io/badge/License-MIT-57606a?style=flat-square" alt="License" />
</p>

---

## Binary Distribution

SplitSheet is distributed as a standalone APK verified through automated GitHub Actions CI builds.

| Specification | Details |
| :--- | :--- |
| **Current Version** | `v1.0.0` (Stable) |
| **Package Name** | `SplitSheet-v1.0.0.apk` |
| **Binary Size** | 17.6 MB (18,418,074 bytes) |
| **Minimum SDK** | Android 8.0 (API level 26) |
| **Target SDK** | Android 15 (API level 35) |
| **SHA-256 Checksum** | `6a4ab482abd14a9d26808d6187aec9cb389380f24ad947f6eb7b0f2591afae81` |
| **Downloads** | [Direct APK Download](https://github.com/aarush-ships/SplitSheet/releases/latest/download/SplitSheet-v1.0.0.apk) &middot; [Release Notes](https://github.com/aarush-ships/SplitSheet/releases/tag/v1.0.0) |

> **Installation Guide:** Transfer or download the APK directly to an Android device. Open the package and approve "Install unknown apps" when prompted by the operating system. Because SplitSheet does not request network permissions, installation requires no trust delegation beyond local device verification.

---

## Overview

Traditional expense splitters enforce severe compromises: commercial utilities gate core calculation workflows behind recurring subscriptions, inject full-screen advertisements, and harvest behavioral data. Conversely, spreadsheets offer full ownership and tabular clarity but suffer from poor ergonomic usability and manual math overhead on mobile devices.

SplitSheet resolves this disparity by delivering a desktop-class tabular ledger directly onto Android:

1. **Tabular Density:** View descriptions, categories, payers, allocations, and settlement states simultaneously within a horizontally continuous ledger.
2. **Deterministic Arithmetic:** All calculations operate over 64-bit integer minor units (paise/cents) to eliminate IEEE-754 floating-point drift.
3. **Hardware Isolation:** The application manifest contains no `android.permission.INTERNET` declaration, preventing data exfiltration at the operating system level.
4. **Frictionless Settlement:** Built-in graph-based debt simplification minimizes transaction count, dispatching payments via local UPI intents or high-contrast QR generation.

---

## Interface Showcase

| Light Mode Ledger | Dark Mode & Quick Actions | Settlement & UPI QR | Itemized Split Inspector |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/01-ledger-light.png" width="220" alt="SplitSheet Light Mode Ledger" /> | <img src="docs/screenshots/02-ledger-dark.png" width="220" alt="SplitSheet Dark Mode Ledger" /> | <img src="docs/screenshots/03-settle-upi-qr.png" width="220" alt="SplitSheet Settlement QR" /> | <img src="docs/screenshots/04-inspector-itemized.png" width="220" alt="SplitSheet Itemized Inspector" /> |
| *Tabular ledger with sticky title column* | *Multi-select batch bar with in-memory undo* | *Level-H QR code and UPI intent launcher* | *Per-item receipt division with tax proration* |

---

## Core Engineering Principles

### 1. Zero-Permission Security Boundary
SplitSheet enforces privacy via OS-level sandbox isolation rather than policy promises:
- The `AndroidManifest.xml` deliberately excludes `android.permission.INTERNET` and external storage permissions.
- Media attachment imports utilize the platform visual media picker (`PickVisualMedia`), copying selected assets directly into isolated internal application storage.
- Backup import and export workflows utilize Android's Storage Access Framework (`ACTION_CREATE_DOCUMENT`), avoiding legacy runtime storage permissions entirely.

### 2. High-Density Tabular Ledger
- **Frozen Anchor Column:** The primary expense identifier remains stationary while secondary attributes (Payer, Category, Split Type, Net Amount, Status) scroll horizontally.
- **Inline Cell Editing:** Payer, category, and status pills accept direct tap input for in-place modifications without full-screen navigation transitions.
- **Tabular Numerals:** Currency values use fixed-pitch numeric glyphs (`tnum`) to guarantee vertical decimal alignment across all rows.
- **Transactional Undo:** A bounded 25-step in-memory command stack enables immediate reversal of bulk modifications, status changes, and deletions.

### 3. Comprehensive Split Engines
The engine supports five foundational distribution models alongside line-item receipt breakdown:

| Mode | Distribution Logic | Validation Constraint |
| :--- | :--- | :--- |
| **Equal** | Total amount divided uniformly across active members. | Largest-remainder algorithm handles residual minor units. |
| **Exact** | Custom values assigned per participant. | Sum of values must equal line item total exactly. |
| **Percentage** | Weighted proportional allocation. | Cumulative percentages must equal exactly 100.0%. |
| **Shares / Ratios** | Arbitrary weighting ratios (e.g., 2:1:1). | Ratios converted to integer quotas with deterministic rounding. |
| **100% IOU** | Direct individual liability. | Exactly one debtor and one creditor. |
| **Itemized Receipt** | Sub-item assignment with proportional tax and tip. | Line subtotals and fees reconciled to invoice aggregate. |

### 4. Min-Cash-Flow Debt Simplification
Group ledgers frequently accumulate circular debt chains (e.g., A owes B, B owes C, C owes A). SplitSheet evaluates the entire net balance vector across participants and computes the minimal set of bilateral cash transfers required to clear all balances:
- Computes each participant's signed net balance: $B_i = \sum \text{Paid} - \sum \text{Owed}$.
- Iteratively pairs the maximum creditor with the maximum debtor until all obligations reach zero.
- Reduces an $N$-person settlement network from up to $\frac{N(N-1)}{2}$ transactions to at most $N-1$ direct transfers.

### 5. Native Payment Integration
- **UPI Deep Link Generation:** Constructs strict RFC-compliant `upi://pay` URIs to hand off transactions directly to installed banking and payment clients (Google Pay, PhonePe, Paytm, BHIM).
- **Offline Level-H QR Rendering:** Generates on-device visual QR codes adhering to highest error correction standards, enabling peer-to-peer scanning in low-connectivity environments.
- **Zero Intermediary Fees:** Payments execute peer-to-peer over the national rail without platform processing surcharges or payment gateway dependencies.

---

## Technical Comparison

| Architectural Dimension | SplitSheet | Commercial Splitters | Spreadsheet Solutions |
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
│   └── screenshots/               # Architectural interface captures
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

## Technical Documentation

Additional technical specifications are documented across the repository:

- [`ARCHITECTURE.md`](ARCHITECTURE.md) &mdash; Data flow, Room schema design, and concurrency model.
- [`DESIGN.md`](DESIGN.md) &mdash; Apple HIG design tokens, spacing scales, and WCAG contrast conformance.
- [`SECURITY.md`](SECURITY.md) &mdash; Offline threat model and input sanitization specifications.
- [`AUDIT_REPORT.md`](AUDIT_REPORT.md) &mdash; Static analysis results and code verification checklist.
- [`CONTRIBUTING.md`](CONTRIBUTING.md) &mdash; Code conventions, test standards, and pull request guidelines.

---

## License

SplitSheet is released under the terms of the [MIT License](LICENSE).

<!-- more-from-aarush-ships -->

---

<p align="center">
  Built by <a href="https://github.com/aarush-ships"><strong>Aarush Gupta</strong></a> · <a href="https://github.com/aarush-ships?tab=repositories">See all projects</a>
</p>

<p align="center"><sub><strong>Developer tools:</strong> <a href="https://github.com/aarush-ships/mcpfort">MCP Fort</a> · <a href="https://github.com/aarush-ships/branchaudit">BranchAudit</a> · <a href="https://github.com/aarush-ships/jlc-lint">jlc-lint</a><br><strong>Android apps:</strong> <a href="https://github.com/aarush-ships/monoalarm">MonoAlarm</a> · <a href="https://github.com/aarush-ships/monofocus">MonoFocus</a> · <a href="https://github.com/aarush-ships/MonoSpend">MonoSpend</a> · <a href="https://github.com/aarush-ships/shrinkjet">ShrinkJet</a> · <a href="https://github.com/aarush-ships/Split-sheet">SplitSheet</a><br><strong>Self-hosted:</strong> <a href="https://github.com/aarush-ships/partigo">PartiGo</a></sub></p>
