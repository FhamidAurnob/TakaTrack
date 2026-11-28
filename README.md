<div align="center">

# ৳ Taka Track

**A private, bilingual money tracker built for how Bangladesh actually pays: cash, bKash, Nagad and Rocket.**

Paste or share a bKash/Nagad SMS and it becomes a transaction in one tap. See where your money went, set monthly budgets, and keep everything on your phone.

[![Android CI](https://github.com/FhamidAurnob/TakaTrack/actions/workflows/android.yml/badge.svg)](https://github.com/FhamidAurnob/TakaTrack/actions/workflows/android.yml)
![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![minSdk](https://img.shields.io/badge/minSdk-26-3DDC84?style=flat-square&logo=android&logoColor=white)
![Offline](https://img.shields.io/badge/100%25-offline-0EA5A4?style=flat-square)
![English | বাংলা](https://img.shields.io/badge/Language-English%20%7C%20%E0%A6%AC%E0%A6%BE%E0%A6%82%E0%A6%B2%E0%A6%BE-F59E0B?style=flat-square)

</div>

## ✨ Features

### 📩 SMS to transaction in one tap
- Paste a bKash, Nagad or Rocket message, or **share it from your Messages app** straight into Taka Track
- Reads the amount, fee, type (received, cash in, cash out, send money, payment, recharge, bill pay), TrxID, date and phone number
- Fees are counted as spending, so you see what a cash-out really cost
- Warns you if a TrxID was already added, so nothing is counted twice
- **No SMS permission.** The app only sees what you choose to paste

### 📊 Know where your money went
- Gradient balance card with income, expense and savings rate for the month
- Animated **spending donut** by category, with shares and totals
- **Daily spending bars** for the month, today highlighted
- Browse past months

### 🎯 Budgets that warn you early
- Monthly limit per category with animated progress bars
- Warning at 80%, alert when you go over, shown right on the home screen

### 🧾 History
- Grouped by day with daily net totals
- Search notes and categories, filter by income or expense
- Tap any transaction to edit or delete it

### 🌐 Made for Bangladesh
- Full **English and বাংলা** interface, including Bangla digits (৳১,২৫০)
- South Asian number grouping: ৳1,00,000 not ৳100,000
- Payment methods: Cash, bKash, Nagad, Rocket, Bank, Card
- Categories like Rent, Mobile recharge, Family and Send money

### 🔒 Private by design
- No internet permission. Your data lives in one file on your phone
- **Export to CSV** whenever you want your data in a spreadsheet
- Light, dark or system theme

## 🧱 Tech stack

| Layer | Technology |
|---|---|
| UI | Kotlin, Jetpack Compose, Material 3, custom Canvas charts |
| Architecture | MVVM with `AndroidViewModel` and `StateFlow`; pure-Kotlin domain layer |
| Storage | Private JSON file with atomic writes (temp file + rename) |
| Money | Stored as paisa (`Long`), never floating point |
| Testing | JUnit unit tests for the SMS parser, money formatting and monthly summaries |
| CI | GitHub Actions: unit tests + debug APK on every push |

## 🗂️ Project structure

```
app/src/main/java/com/fhamid/takatrack/
├── domain/        # Pure Kotlin, fully unit tested
│   ├── Models.kt      Transaction, Category, Method, Budget
│   ├── Money.kt       paisa parsing/formatting, Bangla digits, 1,00,000 grouping
│   ├── SmsParser.kt   bKash / Nagad / Rocket message reader
│   └── Summary.kt     month totals, category shares, budget progress, daily bars
├── data/
│   └── LedgerStore.kt JSON persistence
└── ui/            # Compose screens, sheets, charts, theme, EN/BN strings
```

## 🚀 Getting started

1. Open the project in **Android Studio** (Narwhal or newer).
2. Let Gradle sync, then press **Run ▶** on a device or emulator (Android 8.0+).
3. To explore quickly: **Settings → Load sample data**.

Run the unit tests:

```bash
./gradlew testDebugUnitTest
```

Or grab the latest debug APK from the **Artifacts** of the newest [Actions run](https://github.com/FhamidAurnob/TakaTrack/actions).

## 🛣️ Roadmap

- [ ] Room database and recurring transactions (rent, salary)
- [ ] Home-screen widget with today's spending
- [ ] Monthly report as a shareable image
- [ ] Encrypted Google Drive backup
- [ ] Play Store release

## 👤 Author

**Fhamid Mottaki Aurnob** · Built in Dhaka, Bangladesh
[Portfolio](https://fhamid.netlify.app) · [LinkedIn](https://www.linkedin.com/in/fhamid-aurnob-115a8915a) · [GitHub](https://github.com/FhamidAurnob)
