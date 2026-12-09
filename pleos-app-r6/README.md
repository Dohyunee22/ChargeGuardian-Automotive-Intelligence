# ChargeGuardian R6 | Pleos-targeted offline lab

Research prototype, not a Pleos-certified app. Run only in development emulators. No vehicle telemetry, live charger data, route dispatch, control, network permission, SDK key or Pleos SDK is included. The mock enable switch is not a real parked-state detector. Never use this build to make driving or charging decisions. No distraction-optimized activity is declared. Actual automotive compatibility, platform restrictions and distribution eligibility remain unverified.

## Architecture

```
Mobile Android UI ─┐
Runtime SIL / CLI ─┼─ MobileR4Input → RobustEngine + ReviewSession
Pleos Lab UI ─ Bench┘
```

The standalone Gradle project points `:core` at `../mobile-android-v1.0/core`; that module uses `../engineering-r4/src`. No engine sources are copied. The existing mobile project and web laboratory are unchanged. Both app variants use distinct application IDs. Build them sequentially (shared core directory).

## Design

- Wide screen (>=760 dp): input/stress panels and results side-by-side; narrow screen: two tabs.
- Dark, White, Contrast; textual statuses; 56 dp primary controls; scroll and system insets.
- Explicit laboratory access, default locked, local numeric inputs and 12 fixture events.
- Nominal/stress model output, fallback fixture, exclusions, revision and 30-second review.
- Input changes and exit discard old review; activity stop/recreation resets the lab. ACK is local only.

## Build / validate

Use the same verified JDK 17 / Gradle 9.3.1 / AGP 9.1.1 / Kotlin Compose 2.2.10 / compile SDK 37 setup as R5. Target SDK 34 is a prototype choice for the documented Pleos emulator API 34; min SDK 28. Target SDK does not establish Pleos compatibility or market eligibility. The host test script uses Kotlin CLI, also tested with 1.9.0.

From repository root: `bash pleos-app-r6/scripts/check.sh`.
From `pleos-app-r6`: `gradle --no-daemon :core:check :app:lintDebug :app:assembleDebug` (use pinned Gradle). Optional browser regression: `CG_BROWSER_TEST=1 bash pleos-app-r6/scripts/check.sh` with Playwright installed.

Tested locally in the authoring environment: host checks only (see validation/HOST_RESULTS.txt). APK compile/lint/signature, actual UI, generic emulator, official Pleos Connect emulator and SDK remain unverified until independently run. The new CI workflow runs host tests, not APK builds.

## Official developer references

- https://document.pleos.ai/docs/pleos-only/getting-started
- https://document.pleos.ai/docs/connect/guide/getting-started/application-development/setup-connect-sdk-emulator
- https://document.pleos.ai/docs/pleos-only/create-my-project
- https://developer.android.com/training/cars/parked/automotive-os

SDK onboarding and access require the official process. Do not put credentials in source or Git. This package is intentionally a mock-only research build; official integration is a separate milestone.
