# Agent notes

- Kotlin + Jetpack Compose app, single module `:app`, package `com.citi.mobile`. See README.md for the screen/route map and brand tokens.
- Before pushing: `./gradlew assembleDebug testDebugUnitTest lintDebug` must pass.
- Use the theme tokens in `ui/theme` and shared composables in `ui/components` (`CitiPrimaryButton`, `CitiSecondaryButton`, `CitiCard`, `CitiTopBar`, `InitialBadge`, `SectionLabel`, `CitiLogo`, `CitiBottomBar`). Don't hardcode brand colors in screens.
- All demo data comes from `data/MockBank.kt`; formatting helpers are in `data/Format.kt`. Screen-local state (selections, toggles, entered amounts) stays in the screen; there is no persistence.
- Each screen lives in its own `feature/<name>` package. Keep the public screen composable signature used by `navigation/CitiNavHost.kt` unchanged.
- Never use the word "Fernway" (the unbranded mockup's name); the brand is Citi.
- `settings.gradle.kts` lists a Google-hosted Maven Central mirror first because repo.maven.apache.org intermittently returns HTTP 429.
