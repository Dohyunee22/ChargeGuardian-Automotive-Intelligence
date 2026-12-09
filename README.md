<div align="center">

# ChargeGuardian AI

**EV energy modelling and fallback-candidate evaluation**

Kotlin · Jetpack Compose · Python · JVM · Android

**Engineering R6 / 2026.12.09**

[한국어](README_KR.md) · [Architecture](#architecture) · [Validation](#validation) · [Run locally](#reproduce) · [Engineering history](#engineering-history) · [Debugging](#debugging-and-design-decisions)

[Verified R6 baseline](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/commit/8c65709df3f36fdc902e8b116bbd94d82f254035) · [Passing build & browser CI](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/actions/runs/48286086876)

</div>

---

ChargeGuardian investigates a practical EV software question: **can a charging recommendation remain consistent when energy assumptions, charger observations, fallback options and review state change?** It evaluates primary and fallback candidates under synthetic energy constraints, exposes exclusion reasons and prevents obsolete results from being acknowledged.

The project is an independent, AI-assisted software research prototype. Its current engine is deterministic and model-based, not a trained AI predictor. All energy decisions are based on synthetic fixtures; the software is not intended for actual driving, charging or vehicle control. Pleos Lab is a Pleos-targeted research UI, not an officially integrated or certified Pleos application.

## At a glance

| Kotlin host checks | Seeded stress cases | Input parity matrix | SIL p95 |
| :---: | :---: | :---: | :---: |
| **103 / 103** | **20,000** | **4,848** | **83.06 ms** |

| Platform | Implementation | Verified scope |
| --- | --- | --- |
| [Mobile Android R5](mobile-android-v1.0/README.md) | Native mobile UI, shared engine, independent read-only directory | APK, lint, emulator launch and selected review flows |
| [Pleos Lab R6](pleos-app-r6/README.md) | Landscape-oriented offline research UI, same engine, lab lock | APK, lint, generic Android emulator and selected review flows |
| [Runtime SIL](engineering-r4/README.md) | Browser UI invoking the actual Kotlin/JVM engine over loopback HTTP | HTTP, Chromium and bounded request repetition |

The figures above are software test results on synthetic data. They are not measured driving range, model accuracy or vehicle/ECU latency.

## Engineering problem

An apparently reachable charger may be incompatible, inaccessible, based on stale observations or lack an energy-feasible alternative. A valid recommendation may also become invalid when its input changes. ChargeGuardian treats these as separate engineering problems rather than combining them into a single opaque score.

| Design problem | Technical response |
| --- | --- |
| Eligibility before ranking | Validate compatibility, access, observations and energy constraints before evaluating candidates. |
| Primary charger failure | Evaluate directed charger-to-charger legs, waiting energy, remaining reserve and cumulative travel time. |
| Uncertain or missing evidence | Distinguish `PROPOSED`, `DEGRADED` and `BLOCKED`; strict fallback is the default. Degraded results cannot be previewed. |
| Stale decisions | Bind review to a revision; invalidate on edits, conflicts or expiry rather than reusing old acknowledgements. |
| Platform divergence | Reuse the same Kotlin domain engine and input contract; isolate presentation and provider responsibilities. |

## Debugging and design decisions

### 1. Evaluate alternatives when the primary candidate fails

Checking the primary candidate alone cannot explain whether a subsequent synthetic leg remains feasible when that candidate is unavailable. `RobustEngine` evaluates directed legs between candidates with additional consumption and waiting energy. Eligibility checks precede candidate ranking; the strict policy limits review when an alternative is not established. This is rule-based evaluation on a synthetic graph, not a globally optimal solver or a guarantee of charging success.

| Evidence | Recorded scope |
| --- | --- |
| Eligibility and reference calculations | [EngineChecks.kt](mobile-android-v1.0/core/src/test/kotlin/com/chargeguardian/core/EngineChecks.kt), [ReferenceChecks.kt](mobile-android-v1.0/core/src/test/kotlin/com/chargeguardian/core/ReferenceChecks.kt) |
| Stress and fallback cases | [RobustChecks.kt](engineering-r4/tests/RobustChecks.kt) |
| Seeded stress | 20,000 synthetic arithmetic-invariant cases |

### 2. Prevent confirmation of obsolete results

An input edit can make a previously displayed result obsolete. `ReviewSession` binds Preview and local ACK to a revision and invalidates review on edits, conflicts or expiry. R6 `Bench` applies the experimental lock at startup and on return from the background. ACK is not an acknowledgement from a physical device.

[ReviewSession.kt](engineering-r4/src/ReviewSession.kt) · [IntegrationChecks.kt](engineering-r4/tests/IntegrationChecks.kt) · [BenchChecks.kt](pleos-app-r6/tests/BenchChecks.kt).

### 3. Keep browser and Android calculations consistent

The earlier browser demo displayed precomputed fixtures. R4 forwards loopback HTTP requests to a Kotlin/JVM CLI and returns results calculated for the request. R5 and R6 refer to the same Kotlin core and input adapter. A 4,848-combination parity matrix checks consistency for shared inputs, not the accuracy of independent predictive models.

[Input adapter](engineering-r4/src/MobileR4Input.kt) · [Local server](engineering-r4/lab/server.py) · [Browser checks](engineering-r4/tests/browser_check.py).

### 4. Resolve build and runtime failures

Local document navigation and API access are treated separately. Connections and JVM execution are bounded; the concentrated-request test observed explicit Busy responses and subsequent recovery. Android build work addressed Gradle 9 test discovery and SDK provisioning. Hosted CI initially failed because `sdkmanager` was missing; explicit command-line tool provisioning, checksum validation and SDK paths resolved the recorded failure without removing the existing checks.

| Evidence | Result |
| --- | --- |
| Bounded repetition | 120 sequential requests, 60 concentrated requests; 30 normal and 30 Busy, followed by recovery |
| Hosted build | [Initial failure](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/actions/runs/48284798900) → [Passing run](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/actions/runs/48286086876) |

[Integration record](engineering-r4/docs/INTEGRATION_R5.md) · [Repetition test](pleos-app-r6/scripts/endurance.py)

## Architecture

Arrows indicate logical data flow from input through evaluation and review. UI return paths are omitted. This is not a function call graph or compile-time dependency graph.

```mermaid
flowchart TB
    M[Android Mobile R5] --> I[MobileR4Input]
    P[Pleos Lab R6] --> B[Bench / experiment lock]
    B --> I
    W[Browser UI] --> H[Loopback HTTP]
    H --> C[LabCli / JVM]
    C --> I
    I --> F[MockProvider / synthetic inputs]
    F --> E[Engine / RobustEngine]
    E --> R[ReviewSession / local review]
```

The mobile app's read-only public station/weather lookup is separate from synthetic evaluation. Browser HTTP requests execute a local JVM calculation and return the review trace. The Pleos Lab lock is internal application state, not a vehicle parked-state detector or automotive safety feature.

### Source and module responsibilities

| Implementation | Responsibility | Source |
| --- | --- | --- |
| `Engine` / `MockProvider` | Base inputs, observations, eligibility, synthetic scenarios | [Engine.kt](mobile-android-v1.0/core/src/main/kotlin/com/chargeguardian/core/Engine.kt) |
| `RobustEngine` | Additional consumption, waiting conditions, directed fallback evaluation | [RobustEngine.kt](engineering-r4/src/RobustEngine.kt) |
| `MobileR4Input` | Shared input adapter | [MobileR4Input.kt](engineering-r4/src/MobileR4Input.kt) |
| `ReviewSession` | Revision-bound review, local ACK and expiry | [ReviewSession.kt](engineering-r4/src/ReviewSession.kt) |
| Local browser execution | HTTP request → Kotlin CLI → result display | [server.py](engineering-r4/lab/server.py) · [app.js](engineering-r4/lab/app.js) · [CLI source](engineering-r4/src/) |
| R6 application state | Experiment lock and lifecycle | [Bench.kt](pleos-app-r6/app/src/main/java/com/chargeguardian/pleoslab/Bench.kt) |

## Decision model

The baseline travel estimate uses distance `d` (km), efficiency `η` (km/kWh), usable capacity `C` (kWh), initial SoC `s₀` (%) and a consumption multiplier `m`. The following expressions illustrate the energy accounting; the exact bounds and fixture transformations are implemented in the engine.

```text
E_travel  = (d / η) × m
E_wait    = P_idle × t_wait_hours
SoC_arr   = s₀ − 100 × E_travel / C
```

The robust layer applies additional consumption and waiting assumptions when evaluating primary and directed fallback legs. It checks reserve feasibility on the appropriate leg and evaluates the fallback independently of the origin. These are model assumptions, not calibrated uncertainty intervals or empirical safety margins.

```mermaid
flowchart LR
    A[Validated input] --> B[Eligibility]
    B --> C[Stress and fallback]
    C --> D{Policy outcome}
    D -->|Eligible| E[PROPOSED]
    D -->|Relaxed policy| F[DEGRADED]
    D -->|Insufficient evidence| G[BLOCKED]
    E --> H[Preview]
    H --> I[Local ACK]
    H --> J[Invalidate]
    I --> J
```

A preview is tied to its revision. The review window is 30 seconds; input changes and conflicting or expired updates invalidate the review. ACK is an acknowledgement inside the research UI, not confirmation of a real charger or vehicle command.

[Baseline mathematical design](docs/ALGORITHMS.md) · [R5 integration decisions](engineering-r4/docs/INTEGRATION_R5.md)

## Interaction design

The Bauhaus-influenced visual language emphasizes readable numerical hierarchy, restrained geometry and explicit status rather than decoration. The three interfaces share the same decision semantics but adapt to different screen sizes and usage contexts.

| Mobile / Pleos Lab | Runtime SIL |
| --- | --- |
| Dark, White and High Contrast; manual fixture parameters; nominal/stressed SoC; fallback and exclusion reasons; local review | Scenario presets; energy comparison bars; candidate evidence; review trace; historical JSON export; cancellation of superseded requests |
| Pleos Lab: two-column layout at ≥760 dp, narrow two-tab layout, initial lab lock and lifecycle reset | Loopback-only access; bounded connections and JVM invocations; timeouts and explicit busy responses |

<details>
<summary>Historical R3 visual study (actual browser screenshots, not R6 emulator captures)</summary>

| Dark | White |
| --- | --- |
| ![R3 dark overview](browser-demo/screenshots/01-overview-dark.png) | ![R3 white overview](browser-demo/screenshots/04-overview-white.png) |

[R3 static demonstration](browser-demo/README.md) · [Pleos Lab acceptance criteria](pleos-app-r6/validation/ACCEPTANCE.md)

</details>

## Validation

### Software and platform verification

| Evidence | Result | Scope |
| --- | ---: | --- |
| Kotlin executable checks | 103/103 PASS | 60 core + 13 mobile + 16 r4 + 5 integration + 9 R6 Lab |
| Fixed comparison grid | 1,212 cases | Synthetic common-domain comparison |
| Seeded stress | 20,000 PASS | Synthetic inputs and independent arithmetic invariants |
| Input parity | 4,848 PASS | 12 events × 4 connector choices × 101 integer SoC values |
| HTTP integration | 8/8 PASS | Local transport and input handling |
| Chromium acceptance | PASS | Actual Kotlin call, review trace, expiry, invalidation, outage, themes and mobile viewport |
| Mobile R5 & Pleos Lab R6 | PASS | Android compilation, lint, debug APK signature, generic ARM64 emulator launch and selected UI cases |
| Cross-platform UI check | PASS | Default synthetic stressed SoC **24.8%**, fallback B observed in both Android apps; local ACK and expiry |
| Hosted build & browser CI | SUCCESS | [Run 48286086876](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/actions/runs/48286086876), verified baseline `8c65709` |

### Bounded SIL performance

| p50 | p95 | p99 | Elapsed |
| :---: | :---: | :---: | :---: |
| 72.73 ms | 83.06 ms | 89.83 ms | 10.14 s |

120 sequential requests and 60 burst requests were exercised on the local Mac. The burst produced 30 successful responses and 30 expected busy responses; recovery was verified. This measures loopback software response in a short test, not sustained throughput, memory-leak freedom, long-duration reliability or ECU timing.

**Evidence:** [Final local verification record](pleos-app-r6/validation/FINAL_LOCAL_VERIFICATION.md) · [R6 host log](pleos-app-r6/validation/HOST_RESULTS.txt) · [R5 Android build](engineering-r4/validation/ANDROID_R5_BUILD_20261209.md) · [R5 browser test](engineering-r4/validation/BROWSER_R5_MACOS_20261209.md) · [Final hosted CI](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/actions/runs/48286086876)

The historical local report preceded the hosted CI correction; the linked subsequent run is the evidence for remote success. The test counts overlap across suites and must not be summed as independent journeys.

### Test entry points and interpretation

| Review target | Test source |
| --- | --- |
| Base candidate evaluation and separate reference computation | [EngineChecks](mobile-android-v1.0/core/src/test/kotlin/com/chargeguardian/core/EngineChecks.kt) · [ReferenceChecks](mobile-android-v1.0/core/src/test/kotlin/com/chargeguardian/core/ReferenceChecks.kt) |
| Stress, input and state integration | [RobustChecks](engineering-r4/tests/RobustChecks.kt) · [IntegrationChecks](engineering-r4/tests/IntegrationChecks.kt) |
| HTTP and browser | [test_lab.py](engineering-r4/tests/test_lab.py) · [browser_check.py](engineering-r4/tests/browser_check.py) |
| R6 application state | [BenchChecks](pleos-app-r6/tests/BenchChecks.kt) |
| Bounded repetition | [endurance.py](pleos-app-r6/scripts/endurance.py) |

The earlier core source's `ReferenceChecks` contains a separate enumerator and expected-value calculation for 600 restricted integer synthetic fixtures. This is a reference comparison of specific model rules, not an independent real charging dataset. An independent full R6 code review, branch coverage, mutation testing and complexity measurement have not been established. The table reports historical runs, not a new execution during this documentation revision.

## Reproduce

Use the full repository, JDK 17, Gradle 9.3.1, Android Gradle Plugin 9.1.1, Kotlin Gradle Plugin 2.2.10 and configured Android SDK 37.0. R6 Lab targets API 34 with min SDK 28. Host scripts also require Kotlin CLI and Python 3; browser checks require Playwright and Chromium. Build the Android modules sequentially because they share the core.

```bash
# Repository root: host and HTTP regression
bash pleos-app-r6/scripts/check.sh

# Host, HTTP and Chromium
CG_BROWSER_TEST=1 bash pleos-app-r6/scripts/check.sh

# Actual Kotlin runtime SIL: open the printed local address
bash engineering-r4/scripts/run-lab.sh 8766
```

```bash
# Pinned Gradle on PATH; configured SDK
(cd mobile-android-v1.0 && gradle --no-daemon :core:check :app:lintDebug :app:assembleDebug)
(cd pleos-app-r6 && gradle --no-daemon :core:check :app:lintDebug :app:assembleDebug)
```

[Repetition test source](pleos-app-r6/scripts/endurance.py) · [R6 host workflow](.github/workflows/chargeguardian-r6-lab.yml) · [Full build & browser workflow](.github/workflows/chargeguardian-final-r6.yml)

## Engineering history

| Phase | Engineering focus |
| --- | --- |
| Initial design | Requirements, energy model, provider abstraction, data quality and prediction research plan |
| [Audited v0.3.1](pleos-app-v0.3.1/) | Native prototype and audit |
| [Resilience](pleos-resilience-lab/) / [Assurance R2](pleos-assurance-lab-r2/) / [Portfolio R3](pleos-portfolio-r3/) | Directed graphs, uncertainty and resilience experiments, UI evidence |
| R4 | Stress-aware fallback and revision-bound review; actual Kotlin runtime lab |
| R5 | Shared engine in Android, runtime SIL redesign, APK and browser verification |
| R6 | Separate Pleos-targeted lab, emulator validation, bounded performance and successful hosted CI |

[Requirements](docs/REQUIREMENTS.md) · [Initial architecture](docs/ARCHITECTURE.md) · [Data engineering](docs/DATA_ENGINEERING.md) · [AI research plan](docs/AI_MODEL.md) · [Changelog](CHANGELOG.md) · [Historical R5 README](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/blob/67d72d7/README.md)

## Scope and limitations

This is an independent research prototype, not an OEM product. The verified software baseline is `8c65709`; subsequent documentation changes are not new test executions. The development workflow included AI-assisted coding and documentation; the linked records identify the scope and environment of executed verification.

Official Pleos SDK integration and emulator acceptance, app-store approval, real vehicle testing, trained-model accuracy, long-duration soak testing, comprehensive accessibility/user studies and automotive functional safety certification remain unverified. Use only a development environment with synthetic inputs. Keep Runtime SIL loopback-only. Debug APK signatures verify artifact integrity, not production readiness.


An independent audit of the complete latest R6 source, branch coverage, mutation testing and complexity measurement have not been completed. The source links are review entry points.
