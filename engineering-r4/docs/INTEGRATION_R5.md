# Integration r5 — shared r4 engine and local SIL

Date: 2026-12-09. Baseline: remote r4 commit `d24ae29` reported in the user's push transcript. This is a source integration, not an Android APK release or vehicle integration. Existing r4 engine and ReviewSession logic are retained. Earlier Pleos and static browser releases are preserved.

## Architecture and input contract

```mermaid
flowchart TD
    A[Native Android Compose UI] --> C[MobileR4Input / MobileInput]
    B[Local browser UI] --> H[Loopback HTTP / LabCli]
    H --> C
    C --> D[MockProvider / validated synthetic scenario]
    D --> E[RobustEngine / baseline Engine]
    E --> F[ReviewSession]
    F --> A
    F --> H
    H --> B
    A -. separately user-triggered .-> I[Read-only public station directory and regional weather]
```

Android Gradle core compiles the actual `engineering-r4/src` directory with the existing mobile Kotlin core; no duplicate engine files. The Compose simulation tab evaluates `MobileR4Input` and `ReviewSession` directly on-device. The local web lab sends the same vehicle inputs and stress policy to the Kotlin CLI. The CLI executes the selected synthetic review sequence; its trace is not a persistent server-side review session. The Android user can explicitly preview and acknowledge a proposed result; these are UI-only actions, not navigation or vehicle commands. On any input change, the Android review is discarded; on timeout or invalid state it is not presented as active. The elapsed-realtime clock avoids wall-clock jumps. The local browser aborts superseded requests, discards late responses, and clears stale UI. Browser export is explicitly a historical simulation result, including inputs, trace and round-trip time (not a measured ECU latency).

## Design decisions and troubleshooting

| ID | Problem / decision | Implementation | Evidence / scope |
|---|---|---|---|
| R5-01 | Two recommendation code paths | Android Gradle source set and JVM CLI share `RobustEngine`, `ReviewSession`, `MobileR4Input` | Kotlin host tests; Android compile pending |
| R5-02 | Different input contracts | Common bounded vehicle/stress adapter; old 7-field CLI and HTTP contract retained | 12×4×101 synthetic adapter cases, expanded API parity |
| R5-03 | Cross-site navigation wrongly rejected | Allow only top-level document navigation for `/`, on exact loopback Host; reject external Origin and cross-/same-site API/asset requests | HTTP navigation/host/origin tests; Safari acceptance pending |
| R5-04 | Stale or conflicting UI state | Clear on edit; input-keyed Android state; 30-second expiry; revision-bound preview/ACK; browser abort and request generation | Core state boundary tests; UI runtime acceptance separate |
| R5-05 | Browser preconnection and expensive JVM requests | Bounded local HTTP threads (8 connections), two concurrent engine invocations, connection/JVM timeouts | HTTP regression; no load benchmark claimed |
| R5-06 | Inaccessible or ambiguous result | Dark/White/Contrast, explicit status, labeled energy bars, candidate/exclusion details and trace, presets and JSON export | Browser acceptance script; actual browser status recorded separately |
| R5-07 | Unintended data mixing | Existing online directory kept separate; no real routing, vehicle, charger or AI inference integration | Source inspection; online provider device acceptance pending |
| R5-08 | Unsafe deployment or overwritten history | Patch on new branch from exact r4 ancestry; source hashes, repeatable checks and remote byte comparison | Local patch reapplication test; remote push runs on owner Mac |

## Verification boundaries

`validation/INTEGRATION_RESULTS.txt` records actual host/JVM/HTTP checks from the build environment. `validation/BROWSER_INTEGRATION_STATUS.txt` separately records browser acceptance. The 4,848 cases cover adapter repeatability and strict fallback invariants across all twelve events, four plug choices, and integer SoC values 0–100. They are synthetic, not road tests. CCS1/CCS2 and AC1/AC2 map to the baseline fixture connector categories, not proof of real-world connector compatibility. Strict policy blocks missing fallback; relaxed policy can show degraded results, but these cannot be acknowledged as proposed. No actual charging success rate or safety claim.

Android source integration is implemented, but no SDK/Gradle dependency resolution, Compose compilation, APK, emulator, phone, or live service validation was available in the build environment. Build from the full repository with the existing pinned SDK configuration. Run `bash mobile-android-v1.0/scripts/build-mobile.sh` with a compatible Gradle/JDK/SDK installed. The original standalone v1.0 archive helper is for the archived v1.0 ZIP, not the integrated repository. No Pleos SDK or actual vehicle control is added. Keep the local SIL loopback-only; it cannot be deployed unchanged as a static Netlify app.
