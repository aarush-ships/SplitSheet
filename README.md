# SplitSheet

<p align="center">
  <strong>The offline-first, zero-permission expense splitter for Android.</strong><br>
  Combines Notion-style spreadsheet clarity with Apple HIG calm. Zero ads, zero accounts, zero cloud servers.
</p>

<p align="center">
  <a href="https://github.com/aarush-ships/SplitSheet/releases/latest">
    <img src="https://img.shields.io/badge/⬇️_Download-Latest_APK_(v1.0.0)-2ea44f?style=for-the-badge&logo=android&logoColor=white" alt="Download APK" />
  </a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android_API_26+-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Language-Kotlin_2.0-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/UI-Jetpack_Compose_Material_3-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Internet_Permission-None_(100%25_Private)-166534?style=flat-square" alt="Zero Internet" />
  <img src="https://img.shields.io/badge/Release-v1.0.0-blue?style=flat-square" alt="Release v1.0.0" />
  <img src="https://img.shields.io/badge/License-MIT-6E6E73?style=flat-square" alt="License" />
</p>

---

## 📌 Pinned APK Download

| Version | Package | Target | Download Link |
| :--- | :--- | :--- | :--- |
| **v1.0.0 (Latest)** | `SplitSheet-v1.0.0.apk` (~18 MB) | Android 8.0+ (API 26+) | [📥 **Direct APK Download**](https://github.com/aarush-ships/SplitSheet/releases/latest/download/SplitSheet-v1.0.0.apk) · [Release Page](https://github.com/aarush-ships/SplitSheet/releases/tag/v1.0.0) |

> **Installation note:** Download the `.apk` file to your Android phone, tap it to install, and allow *"Install unknown apps"* if prompted by your browser or file manager. SplitSheet asks for **no internet permissions** and **no storage permissions**—your data never leaves your phone.

---

## 💡 What is SplitSheet?

Most bill-splitting apps force an awkward trade-off:
- **Commercial apps (like Splitwise)** paywall basic features behind subscriptions, show ads, and force every friend to create an account.
- **Spreadsheets** are great for tabular clarity, but cumbersome on mobile screens when you want to settle up quickly.

**SplitSheet gives you the best of both worlds:**
1. **Spreadsheet speed:** A clean, Notion-style table where you can see every expense, category, payer, and share at a single glance.
2. **Effortless settling:** Smart debt simplification calculates the fewest possible payments, and one tap generates an on-screen UPI QR code or WhatsApp summary.
3. **100% Private & Offline:** Zero login, zero tracking, zero cloud dependencies. It works on flights, road trips, and anywhere without cell reception.

---

## 📱 App Preview

| Light Mode Ledger | Dark Mode & Quick Actions | Settle Up & UPI QR | Itemized Split Inspector |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/01-ledger-light.png" width="220" alt="Light Mode Ledger" /> | <img src="docs/screenshots/02-ledger-dark.png" width="220" alt="Dark Mode Ledger" /> | <img src="docs/screenshots/03-settle-upi-qr.png" width="220" alt="Settle Up UPI QR" /> | <img src="docs/screenshots/04-inspector-itemized.png" width="220" alt="Itemized Inspector" /> |
| *Clean Notion-style grid with sticky titles* | *Batch actions, category filters, dark mode* | *One-tap UPI deep link or Level-H QR* | *Line-by-line item split with tax/tip* |

---

## ✨ Key Features

### 📊 Notion-Style Tabular Ledger
- **Frozen column:** Keep expense names locked in view while horizontally scrolling through Payer, Category, Split Rule, and Status.
- **Inline editing:** Tap any cell (category, payer, status) to change it directly without opening extra screens.
- **Visual balance bar:** A subtle header rail shows group settlement progress in real time.
- **Floating bulk actions:** Select multiple expenses to batch-mark as Settled, change categories, or delete with a 25-step Undo stack.

### 🧮 5 Flexible Split Modes
1. **Equal:** Splits the total evenly among group members.
2. **Exact:** Assign specific amounts to each person with live remaining delta calculations.
3. **Percentage:** Split by customized percentages (must total 100%).
4. **Shares / Ratios:** Split by ratios (e.g., 2:1 or custom weights).
5. **100% IOU:** One person owes the entire amount to another.
- **Itemized receipt splitting:** Break down restaurant bills line-by-line with proportional GST/tax and tip allocation.

### ⚡ Smart Settlement & UPI Integration
- **Min-Cash-Flow algorithm:** Automatically resolves multi-person debt loops into the smallest number of direct transfers.
- **Instant UPI payments:** Tap to launch installed UPI apps (`upi://pay` intent for GPay, PhonePe, Paytm, etc.).
- **Level-H QR code:** Generates a high-contrast on-screen QR code so friends can scan and pay directly phone-to-phone.
- **WhatsApp summary:** One-tap export to share formatted settlement summaries with your group chat.

### 🔒 Zero Permissions & Local Storage
- **Manifest cleanliness:** Absolutely **no** `android.permission.INTERNET`.
- **Private local database:** Powered by SQLite & Room, keeping all records securely on-device.
- **Open exports:** Backup and export anytime to `.json`, `.csv`, or formatted `.md` via Android's native file picker.

---

## 🥊 SplitSheet vs. Alternatives

| Feature | SplitSheet | Splitwise (Free) | Excel / Google Sheets |
| :--- | :---: | :---: | :---: |
| **Price & Ads** | **100% Free, No Ads** | Subscription push, Ads | Free |
| **Accounts Required** | **None** | Mandatory for everyone | Google/Microsoft account |
| **Internet Required** | **No (0 permissions)** | Yes | Yes (for sync) |
| **UI Format** | **Tabular Grid + Mobile-first** | Feed / Card list | Raw desktop table |
| **UPI QR & Deep Link** | **Built-in** | Manual copy-paste | None |
| **Debt Simplification** | **Automatic** | Behind paywall / limited | Complex formulas required |
| **Data Ownership** | **On your device (JSON/CSV export)** | Cloud locked | Drive / Cloud |

---

## 🛠️ Building from Source

If you prefer building the APK yourself:

### Prerequisites
- **JDK 17**
- **Android SDK** (API 35 target, `minSdk` 26+)
- **Android Studio Ladybug+** or Gradle CLI

### Build Steps
```bash
# 1. Clone the repository
git clone https://github.com/aarush-ships/SplitSheet.git
cd SplitSheet

# 2. Run unit tests
./gradlew testDebugUnitTest

# 3. Assemble runnable debug APK
./gradlew assembleDebug
```

The output APK will be generated at:
```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## 🏗️ Architecture & Project Structure

SplitSheet follows Clean Architecture principles with Jetpack Compose Material 3 and Room:

```text
SplitSheet/
├── .github/workflows/
│   └── build-apk.yml          # Automated CI: tests, debug build, and release upload
├── docs/screenshots/          # High-resolution screenshots
├── gradle/libs.versions.toml  # Centralized dependency catalog
└── app/src/main/
    ├── AndroidManifest.xml    # Zero INTERNET permissions + UPI query declarations
    └── java/com/splitsheet/app/
        ├── MainActivity.kt    # Edge-to-edge Jetpack Compose host
        ├── model/             # Immutable data models & minor-unit currency logic
        ├── data/              # Room database (Room 2.6.1), DAOs, DataStore prefs
        ├── engine/            # Pure JVM engines (Splits, Settlement, QuickParse, UPI)
        └── ui/                # UI Layer
            ├── theme/         # Apple HIG & Notion design tokens
            ├── components/    # BentoHeader, NotionExpenseTable, QuickAddBar
            └── sheets/        # ExpenseInspectorSheet, SettleUpSheet, SettingsSheet
```

---

## 📚 Technical Documentation

- [`DESIGN.md`](DESIGN.md) — Visual design tokens, spacing rules, and WCAG contrast ratios.
- [`ARCHITECTURE.md`](ARCHITECTURE.md) — Integer minor-unit math and zero-permission storage architecture.
- [`SECURITY.md`](SECURITY.md) — Offline boundary guarantees and UPI URI sanitization specs.
- [`AUDIT_REPORT.md`](AUDIT_REPORT.md) — Code audit, Hallmark verification, and performance checklist.
- [`CONTRIBUTING.md`](CONTRIBUTING.md) — Development guidelines and PR checklist.

---

## 📄 License

SplitSheet is licensed under the [MIT License](LICENSE).
