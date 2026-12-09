# ChargeGuardian Mobile — Connected Intelligence

Native Android mobile research application. Separate from the Pleos vehicle prototype, with a shared deterministic Kotlin simulation engine, editable vehicle inputs, and an explicitly separate online charging-station directory.

## r5 integration (mobile v1.1 source)

Open this folder **inside the full repository**, not as a standalone copy. The core Gradle module includes `../engineering-r4/src` relative to the mobile project root. The simulation tab now directly executes `MobileR4Input`, `RobustEngine` and `ReviewSession`, with explicit local evaluation, preview and ACK, input invalidation and 30-second expiry. Existing directory/weather functions are unchanged. The v1.0 standalone archive helper is historical; for r5 use `bash scripts/build-mobile.sh` from the repository project. No APK build or device acceptance is claimed. See [r5 integration record](../engineering-r4/docs/INTEGRATION_R5.md).

## Features

- Editable synthetic battery SoC, usable capacity, efficiency, reserve, consumption multiplier, and connector type.
- Twelve offline synthetic events, stress-aware on-device fallback evaluation, exclusion reasons and local review.
- Manual selection of eight public Korean city-centre search areas (2 km radius, maximum 150 returned map objects).
- OpenStreetMap directory via Overpass: operator, opening-hours tags, access tags, address when available, and exact connector tag filtering (CCS1, CCS2, AC1, AC2).
- Missing socket metadata is UNKNOWN, never inferred compatible or incompatible. The directory does not rank actual driving routes or guarantee availability.
- Official Korean EV charging portal link for current operational status; no API key in the app.
- Optional regional weather-model display via Open-Meteo, not automatically applied to energy estimates.
- Dark, White, and Contrast themes; portrait/scroll layout; no GPS permissions or vehicle-control APIs.

## Build and phone testing

| Item | Configuration |
|---|---|
| Android Studio | Panda 3 Patch 1 (2025.3.3 Patch 1) or newer compatible release |
| Android SDK | API 37, Android 17 |
| AGP | 9.1.1 |
| Gradle | 9.3.1 |
| Kotlin / Compose compiler plugin | 2.2.10 |
| JDK | 17 |
| Minimum SDK | 28 |
| Application ID | `com.chargeguardian.mobile` |

Open this directory in Android Studio, install SDK API 37 in SDK Manager and select JDK 17. Set the Gradle distribution to 9.3.1. This package does not contain a Gradle wrapper binary. With compatible Gradle installed, generate the wrapper using `gradle wrapper --gradle-version 9.3.1` or select a local Gradle distribution. Sync the project, select the `app` run configuration and use an Android 17 emulator or a connected test device with the owner's authorization. Use Android Studio's Run command for installation; a debug build is not a signed production release. Alternatively run `bash scripts/build-mobile.sh`. The APK path is `app/build/outputs/apk/debug/app-debug.apk` if the build succeeds.

## Verification

Run `bash scripts/check-core.sh` with Kotlin CLI and Java. Recorded host result: 60 existing core check groups and 13 new mobile-input/connector groups passed. See `validation/CORE_RESULTS.txt`.

Android compilation, lint, actual Android 17 installation, device UI, and external API requests have not been verified in the host environment. No APK is included. The directory and weather requests use HTTPS with bounded responses and connection/read timeouts; provider availability and data completeness are not guaranteed. Test the online interface on a device before presenting it as verified. See [acceptance checklist](docs/ACCEPTANCE.md).

## Data and privacy

Only a user-selected public city-centre coordinate is sent in online requests; vehicle inputs are not sent. Network providers receive ordinary network metadata including IP addresses. No automatic location detection, persistent search history, VIN, real battery telemetry, or analytics. Input fields may be restored by Android saved-instance state; app backup is disabled. Network calls are user-triggered. Data is read-only and separate from synthetic simulation. See [data contract](docs/DATA_AND_PRIVACY.md).

## References

- Android 17 SDK: https://developer.android.com/about/versions/17/setup-sdk
- AGP 9.1.1: https://developer.android.com/build/releases/agp-9-1-0-release-notes
- Built-in Kotlin: https://developer.android.com/build/migrate-to-built-in-kotlin
- OpenStreetMap contributors (ODbL): https://www.openstreetmap.org/copyright
- OSM charging-station tags: https://wiki.openstreetmap.org/wiki/Tag:amenity%3Dcharging_station
- Overpass: https://wiki.openstreetmap.org/wiki/Overpass_API
- Open-Meteo: https://open-meteo.com/en/docs
- Korean public EV data: https://www.data.go.kr/data/15076352/openapi.do
- Official EV map: https://ev.or.kr/nportal/monitor/evMap.do?p_etc=Y

Use only while parked or in a non-driving setting. This is a research simulator, not a real vehicle range estimator, route planner, charging-availability service, or production automotive safety system.
