# Djezzy Wallet — Android (Kotlin / Compose)

A native Android port of the Djezzy Wallet prototype for the Quantel / Djezzy demo. Mock-data only, no backend required — open in Android Studio, sync, run.

**Built by:** KoreMinds India Pvt Ltd
**Stack:** Kotlin 2.0 · Jetpack Compose · Material 3 · Hilt · Room · Navigation Compose · MVVM · Coroutines / StateFlow

---

## Quick start

### Prerequisites
- **Android Studio Ladybug** (2024.2.1) or newer
- **JDK 17** (bundled with Android Studio; the project uses `jvmTarget = 17`)
- **Android SDK 35** installed via SDK Manager (min API 26 = Android 8.0)

### Open & run

1. Unzip the project.
2. In Android Studio: **File → Open** → select the `DjezzyWallet/` folder.
3. Let Gradle sync (first run downloads dependencies — 2–4 min).
4. The gradle wrapper jar is generated on first sync. If sync complains, run from a terminal in the project root:
   ```bash
   gradle wrapper --gradle-version 8.10.2
   ```
5. Pick the `app` run configuration, plug in a device or start an emulator (API 26+), hit **Run** (▶).

### Building a debug APK from the command line

```bash
cd DjezzyWallet
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

### Distributing to the Quantel / Djezzy demo phones

- **Quick share:** the debug APK is sideloadable — share over USB or Google Drive.
- **Firebase App Distribution** (recommended for the client demo):
  ```bash
  ./gradlew assembleDebug appDistributionUploadDebug
  ```
  After adding the `firebase-appdistribution` plugin and a tester group.

---

## Project structure

```
DjezzyWallet/
├── settings.gradle.kts                # Plugin management, included :app
├── build.gradle.kts                   # Root, declares plugin aliases
├── gradle.properties                  # JVM args, AndroidX flags
├── gradle/
│   ├── libs.versions.toml             # Version catalog (single source of truth)
│   └── wrapper/gradle-wrapper.properties
└── app/
    ├── build.gradle.kts               # Module config + dependencies
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── res/                       # Strings, themes, launcher icons, backup rules
        └── java/com/koreminds/djezzywallet/
            ├── DjezzyWalletApp.kt     # @HiltAndroidApp
            ├── MainActivity.kt        # @AndroidEntryPoint + Compose host
            ├── data/
            │   ├── local/
            │   │   ├── AppDatabase.kt
            │   │   ├── entity/        # Wallet, Transaction, Contact, Card, Bill, Loan
            │   │   └── dao/           # One DAO per concern
            │   ├── repository/        # WalletRepository + ContactRepository, etc.
            │   └── mock/MockDataSeeder.kt   # First-run Algerian sample data
            ├── di/
            │   └── DatabaseModule.kt  # Hilt: provides Room + DAOs + seed callback
            ├── ui/
            │   ├── theme/             # Djezzy red, light/dark, M3 type scale
            │   ├── navigation/        # Screen sealed class, NavHost, bottom bar
            │   ├── components/        # WalletCard, TransactionRow, ScreenScaffold…
            │   ├── onboarding/        # SIM-detect / OTP / success
            │   ├── home/              # Dashboard
            │   ├── send/              # P2P (4 screens)
            │   ├── recharge/          # Flexy
            │   ├── bills/             # Sonelgaz, SEAAL, Algérie Télécom
            │   ├── qrpay/             # QR scan + Pay Now/Pay Later choice
            │   ├── bnpl/              # 3× plan + active loans
            │   ├── cards/             # Virtual cards w/ reveal + controls
            │   ├── kyc/               # 3-level upgrade flow (incl. CNIBE scan)
            │   ├── remittance/        # Paris → Algiers detail
            │   ├── ussd/              # Feature-phone simulator
            │   ├── transactions/      # Full history with date grouping
            │   └── profile/           # Settings entry points
            └── util/Money.kt          # French-locale DZD formatter
```

---

## Architecture

**MVVM + Repository + Room + StateFlow**

```
Compose Screen
   ↓ collectAsStateWithLifecycle()
ViewModel  (@HiltViewModel)
   ↓ injected
Repository (@Singleton @Inject constructor)
   ↓
Room DAO  →  AppDatabase (Singleton, provided by Hilt)
                ↓ first-run callback
            MockDataSeeder (populates Karim Boudiaf's wallet + 6 contacts + tx history)
```

- **Single Activity + Compose Navigation.** All screens are composables, routes defined as a sealed class (`Screen.kt`) with type-safe `create(...)` helpers for parameterized routes.
- **Hilt + KSP** for both DI processor and Room processor. No `kapt` anywhere — faster builds.
- **State is unidirectional:** repository exposes `Flow`, VM converts to `StateFlow` via `stateIn`, screen collects with `collectAsStateWithLifecycle`.
- **No GlobalScope.** Side-effects in VMs use `viewModelScope`; in screens use `rememberCoroutineScope`.

---

## What's mocked

This is a demo build — all integrations are stubbed:

| Real-world surface              | Mock implementation                                   |
|---------------------------------|-------------------------------------------------------|
| SIM detection / OTP auto-fill   | Animated splash → "+213 555 12 34 56" → code "7392"   |
| Wallet balance                  | Room row, seeded at 147 500 DZD                       |
| P2P transfer                    | Splits ledger entries, marks unregistered as escrow   |
| Flexy recharge                  | Generates `DJZ-RCH-*` ref, debits wallet              |
| Bill payment (Sonelgaz/SEAAL/AT)| Pre-seeded BillEntity rows, marks `isPaid` on payment |
| QR scan                         | 1.8s "searching" → "simulate successful scan" button  |
| Merchant payment                | Fixed mock `Café Tontonville` · 1 850 DZD             |
| BNPL                            | 3 installments, creates LoanEntity, builds local history |
| Virtual card reveal             | PAN/CVV unmask toggle, freeze + online toggle persist  |
| CNIBE KYC scan                  | 3-phase animation (framing → detected → processing)    |
| Video KYC                       | 10-second countdown                                   |
| Remittance inbound              | Fatima Boudiaf · Paris → 14 800 DZD seeded transaction|
| USSD                            | 5-step *123# flow on a feature-phone-style screen     |
| Biometric prompt                | Visual indicator, no actual BiometricPrompt invocation |

To wire to real APIs later, replace each `*Repository` implementation with one that calls Retrofit/Ktor against the wallet platform (Comviva Mobiquity, Ericsson Wallet Platform, Temenos Infinity Mobile, or custom). The `WalletDao`/Flow contract stays unchanged.

---

## Brand & visual identity

- **Primary red:** `#ED1C24` (Djezzy)
- **Surfaces:** `#FAF8F5` paper light, `#111316` dark
- **Wallet card:** linear gradient red, miniature gold "SIM-chip" motif as signature element
- **Currency:** French locale formatter — "147 500 DZD" with non-breaking thousands separator
- **Typography:** Material 3 type scale; system default (replace with Inter + Geist Mono when offline fonts are bundled)

---

## Known stubs & next steps

For Phase 1 production:

1. **Real SIM detection** via `TelephonyManager.line1Number` + carrier check (needs `READ_PHONE_NUMBERS` permission flow on Android 11+).
2. **OTP auto-fill** via the SMS Retriever API or User Consent API.
3. **Biometric** via `androidx.biometric:biometric:1.2.0` — wrap `SendReviewScreen` confirm with `BiometricPrompt.authenticate(...)`.
4. **CameraX QR scanning** — `androidx.camera:*` + ML Kit `barcode-scanning`. Current screen is a visual placeholder.
5. **Backend** — pick the wallet platform; the `Repository` layer is the boundary.
6. **Localization** — Arabic + Tamazight strings, RTL layout direction switch in the language preference.
7. **Crash reporting + analytics** — Firebase Crashlytics + Analytics.
8. **CI** — GitHub Actions running `./gradlew test lintDebug assembleDebug` per PR.

---

## Demo flow for Quantel & Djezzy

Suggested click-path for the live demo:

1. **Onboarding** → tap through SIM detect (auto OTP).
2. **Home** → look at wallet card + 14 800 DZD remittance promo.
3. **Send** → pick *Yasmine* → 5 000 DZD → confirm. Notice instant ledger update.
4. **Send → Sofiane (unregistered)** → escrow path (amber success screen).
5. **QR scanner** → simulate scan → **Pay in 3×** → review BNPL plan.
6. **Bills** → pay Sonelgaz → balance updates.
7. **Cards** → reveal Visa, toggle freeze, toggle online payments.
8. **KYC upgrade** → CNIBE scan animation → plafond goes to 500 000 DZD live.
9. **Remittance** → show full Paris-→-Algiers detail card.
10. **USSD** → step through *123# for the 30% feature-phone story.

---

## Contact

Anoop Sukumaran — KoreMinds India Pvt Ltd · [koreminds.ai](https://koreminds.ai)
