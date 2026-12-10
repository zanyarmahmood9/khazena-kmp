# Khazena

A Kotlin Multiplatform + Compose Multiplatform app for Android and iOS, with two sides in one app:

- **Customer**: browse stores, search, save places, join memberships, show a member QR code ("Scan me"), keep a wallet, leave reviews and get notifications.
- **Business**: scan a member's QR code, build a bill and issue a receipt, manage services and categories, view reports, and edit the store profile and offers.

The app speaks **Kurdish Sorani (`ckb`)**, **Arabic (`ar`)** and **English (`en`)**. Kurdish and Arabic are right-to-left.

> **Status:** there is no backend yet. Every repository is a fake or in-memory one, seeded with demo data (`core/data/demo`). Its APIs are shaped for a later move to Supabase, for example with cursor pagination.

## Tech stack

| Area | Library |
|---|---|
| UI | Compose Multiplatform, Material 3 |
| Navigation | Type-safe Navigation Compose |
| DI | Koin |
| Async | Coroutines / Flow |
| Persistence | DataStore Preferences |
| Networking | Ktor (OkHttp on Android, Darwin on iOS) |
| Images | Coil 3 |
| Animations | Compottie (Lottie) |
| QR codes | QRose to generate them; ML Kit + CameraX (Android) and AVFoundation (iOS) to scan them |
| Dates | kotlinx-datetime |
| Serialization | kotlinx-serialization |

Versions are in [`gradle/libs.versions.toml`](gradle/libs.versions.toml).

## Project structure

```
androidApp/          Android entry point (Application, MainActivity)
iosApp/              iOS entry point (Xcode project)
shared/              App shell: App.kt, AppNavHost, tab shells, root Koin graph
build-logic/         Gradle convention plugins
core/
  domain/            Shared models and repository interfaces (language, city, session, app status…)
  data/              Shared implementations: DataStore repos, demo ledgers, fake merchant/app status
  presentation/      UiText, formatting, ObserveAsEvents, navigation helpers, city/language sheets, permissions
  designsystem/      Theme, colours, type, motion, haptics, and components (buttons, cards, sheets, tab bar…)
feature/
  onboarding/  chooseside/                          presentation only
  home/  store/  search/  review/  wallet/          domain / data / presentation
  membership/  scanme/  notifications/  profile/    domain / data / presentation
  business/
    home/  scan/  services/  reports/  profile/     domain / data / presentation
```

Each feature is split into layers:

- **domain**: models and repository interfaces. Pure Kotlin.
- **data**: repository implementations. Fakes for now.
- **presentation**: MVI screens. Each has `State`, `Action`, `Event`, a `ViewModel` and a Root/Screen composable pair, plus a Koin module and a navigation graph.

### Convention plugins

Module build files stay small. The shared configuration lives in `build-logic/convention`:

| Plugin id | Used for |
|---|---|
| `com.khazena.convention.android.application` | `:androidApp` |
| `com.khazena.convention.kmp.library` | Pure KMP modules (`domain`) |
| `com.khazena.convention.kmp.data` | `data` modules |
| `com.khazena.convention.cmp.library` | Compose libraries (`core:designsystem`, `core:presentation`) |
| `com.khazena.convention.cmp.feature` | Feature `presentation` modules |
| `com.khazena.convention.cmp.camera` | Modules that need the camera (CameraX + ML Kit) |

To configure a new kind of module, add a convention plugin rather than per-module config.

## Running

**Android**

```bash
./gradlew :androidApp:installDebug
```

Or use the `androidApp` run configuration in Android Studio.

**iOS**: open `iosApp/iosApp.xcodeproj` in Xcode and run it. The shared framework is built from `:shared` as part of the Xcode build.

## Tests

Tests live in `commonTest` and use `kotlin-test` and `kotlinx-coroutines-test`.

```bash
./gradlew allTests                          # every module, every target
./gradlew :core:data:testAndroidHostTest    # one module, JVM host
./gradlew :shared:iosSimulatorArm64Test     # iOS simulator
```

## Conventions

- **Motion by default**: screens and state changes are animated. Tokens are in `core/designsystem/Motion.kt`.
- **Selective haptics**: only taps that change state get haptic feedback, through `rememberHapticClick` / `rememberHapticToggle`.
- **Scrollable chip rows** keep the selected chip centred.
- **Durations** use `kotlin.time.Duration` overloads, never raw `Long` milliseconds.
- **Icons** are Phosphor Bold. The tab bar uses custom two-tone icons.
- **Strings** are Compose resources (`composeResources/values{,-ar,-ckb}/strings.xml`), one set per module that needs them.
