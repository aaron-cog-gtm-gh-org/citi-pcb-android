# Citi Mobile (Android)

A Citi-branded mobile banking demo app built with Kotlin and Jetpack Compose (Material 3). All data is static mock data; there is no backend.

## Screens

| Route | Screen | Package |
| --- | --- | --- |
| `sign_in` | Sign in | `feature/signin` |
| `verify` | 2-step verification | `feature/verify` |
| `home` | Accounts home | `feature/home` |
| `account/{accountId}` | Account (checking/savings) detail | `feature/account` |
| `spending` | Spending categories | `feature/spending` |
| `transfer?payee={payeeId}` | Transfer money (select → review → done) | `feature/transfer` |
| `card` | Card controls | `feature/card` |
| `deposit` | Mobile check deposit | `feature/deposit` |
| `profile` | Profile | `feature/profile` |

Navigation lives in `navigation/CitiNavHost.kt`. Sign in → 2-step verification → Accounts home.

## Build and run

Requires JDK 17 and the Android SDK (platform 35, build-tools 35). Point `local.properties` at your SDK (`sdk.dir=...`) or set `ANDROID_HOME`.

```bash
./gradlew assembleDebug           # build APK
./gradlew testDebugUnitTest       # JVM unit tests
./gradlew lintDebug               # Android lint
./gradlew installDebug            # install on a running emulator/device
adb shell am start -n com.citi.mobile/.MainActivity
```

## Brand

Design tokens are in `ui/theme`:

| Token | Hex | Use |
| --- | --- | --- |
| `CitiNavy` | `#101630` | Headers, dark surfaces, primary text |
| `CitiBlue` | `#345ADB` | Buttons, links, selected states |
| `CitiLogoBlue` | `#003B70` | Logo and brand accents |
| `CitiRed` | `#D9261C` | Logo arc, destructive actions, errors (use sparingly) |
| `CitiSky` | `#67B5E1` | Secondary accent |
| `CitiBackground` | `#F4F6FA` | Screen background |

Typography is Inter (`res/font`, SIL Open Font License). The Citi wordmark is `CitiLogo` (`onDark = true` for the white variant).
