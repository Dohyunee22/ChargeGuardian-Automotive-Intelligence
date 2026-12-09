# Android r5 Build Verification

Date: 2026-12-09
Baseline: 29937704221d73bacf0b03f2cdb0403b4050c85b

## Toolchain

- macOS Apple Silicon
- JDK 17
- Gradle 9.3.1
- AGP 9.1.1
- Kotlin Gradle Plugin 2.2.10
- Android SDK 37.0

## Troubleshooting

- Installed missing Android command-line tools.
- Resolved API 37 platform package identifier.
- Corrected Gradle 9 test discovery configuration.
- Retained all executable Kotlin verification tasks.

## Results

- Core checks: PASS
- Android compilation: PASS
- Android lintDebug: PASS
- Android assembleDebug: PASS
- APK signature scheme v2: PASS
- Build duration: 63 seconds
- Gradle tasks: 52

## APK SHA-256

605a3ca754d1d69bfa5af483c3b5f2ae7b89c4674d9a043eee3fb0eb31f95329

## Limitations

Debug APK only.
Android device and emulator execution not yet verified.
No actual vehicle or Pleos runtime validation.
Results recorded from local build output.
