# ChargeGuardian AI

**Synthetic EV energy model and fallback-candidate evaluation** · Kotlin / Jetpack Compose / Python / JVM

[한국어](README_KR.md) · [Changelog](CHANGELOG.md)

An offline software research prototype that evaluates synthetic energy constraints and alternative charging candidates when a primary candidate becomes unavailable. Changes to inputs invalidate review of earlier results. The current model is deterministic arithmetic and rules, not a trained AI model. **Not for real driving or charging decisions, vehicle control, or live vehicle data.** Mobile R5 and Pleos Lab R6 are Android research apps; the latter targets a Pleos-style research use case but has not been verified on the official SDK or emulator.

## 1. Design decisions

| Problem | Design choice | Scope |
| --- | --- | --- |
| Primary candidate may become unavailable | Eligibility checks and directed fallback evaluation | Rule-based evaluation of synthetic graphs; no proof of global optimality |
| A reviewed result may become stale | Preview and local ACK bound to an input revision, with expiry | Local review only, no vehicle command |
| Different platforms may disagree | Reuse Kotlin source across Android and browser execution | Common-code parity, not independent prediction accuracy |

## 2. Architecture and call direction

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

## 3. Implementation entry points

| Implementation | Responsibility | Source |
| --- | --- | --- |
| `Engine` / `MockProvider` | Base inputs, observations, eligibility, synthetic scenarios | [Engine.kt](mobile-android-v1.0/core/src/main/kotlin/com/chargeguardian/core/Engine.kt) |
| `RobustEngine` | Additional consumption, waiting conditions, directed fallback evaluation | [RobustEngine.kt](engineering-r4/src/RobustEngine.kt) |
| `MobileR4Input` | Shared input adapter | [MobileR4Input.kt](engineering-r4/src/MobileR4Input.kt) |
| `ReviewSession` | Revision-bound review, local ACK and expiry | [ReviewSession.kt](engineering-r4/src/ReviewSession.kt) |
| Local browser execution | HTTP request → Kotlin CLI → result display | [server.py](engineering-r4/lab/server.py) · [app.js](engineering-r4/lab/app.js) · [CLI source](engineering-r4/src/) |
| R6 application state | Experiment lock and lifecycle | [Bench.kt](pleos-app-r6/app/src/main/java/com/chargeguardian/pleoslab/Bench.kt) |

### Model and review state

The basic relations are `E = (distance / efficiency) × multiplier` and `SoC_arr = SoC_initial − 100 × E / capacity`. The stress layer considers synthetic extra consumption and waiting energy. Exact limits and ranking rules are defined by the implementation, not by a calibrated confidence interval or physical safety threshold.

```mermaid
flowchart LR
    A[Synthetic input] --> B[Evaluation]
    B --> D{Policy result}
    D -->|Eligible| P[PROPOSED]
    D -->|Relaxed| G[DEGRADED]
    D -->|Insufficient| X[BLOCKED]
    P --> V[Preview]
    V --> K[Local ACK]
    V --> N[Input change / conflict / expiry]
    K --> N
```

The recorded review TTL is 30 seconds. ACK confirms a local review of synthetic results, not charger or vehicle execution.

## 4. Tests and recorded results

| Check | Recorded outcome | Scope / limitation |
| --- | ---: | --- |
| Kotlin executable checks | 103/103 groups | 60 + 13 + 16 + 5 + 9 groups; not assertion count or code coverage |
| Fixed comparison | 1,212 cases | Synthetic fixtures |
| Seeded stress | 20,000 cases | Synthetic arithmetic invariants; not exhaustive branches or real-world performance |
| Input parity | 4,848 cases | 12 events × 4 plugs × 101 integer SoC values; shared implementation |
| HTTP integration | 8/8 | Selected loopback API cases |
| Chromium / Android | PASS | Selected browser and generic Android emulator scenarios; not exhaustive UI acceptance |
| APK / lint / debug signature | Both apps PASS | Build and artifact integrity, not distribution approval |

| Review target | Test source |
| --- | --- |
| Base candidate evaluation and separate reference computation | [EngineChecks](mobile-android-v1.0/core/src/test/kotlin/com/chargeguardian/core/EngineChecks.kt) · [ReferenceChecks](mobile-android-v1.0/core/src/test/kotlin/com/chargeguardian/core/ReferenceChecks.kt) |
| Stress, input and state integration | [RobustChecks](engineering-r4/tests/RobustChecks.kt) · [IntegrationChecks](engineering-r4/tests/IntegrationChecks.kt) |
| HTTP and browser | [test_lab.py](engineering-r4/tests/test_lab.py) · [browser_check.py](engineering-r4/tests/browser_check.py) |
| R6 application state | [BenchChecks](pleos-app-r6/tests/BenchChecks.kt) |
| Bounded repetition | [endurance.py](pleos-app-r6/scripts/endurance.py) |

The earlier core source's `ReferenceChecks` contains a separate enumerator and expected-value calculation for 600 restricted integer synthetic fixtures. This is a reference comparison of specific model rules, not an independent real charging dataset. An independent full R6 code review, branch coverage, mutation testing and complexity measurement have not been established. The table reports historical runs, not a new execution during this documentation revision.

### Bounded repetition and CI

Mac loopback latency for 120 sequential requests: p50 72.73 ms / p95 83.06 ms / p99 89.83 ms. Of 60 burst requests, 30 completed and 30 returned the expected Busy (503); recovery was observed. The complete bounded run lasted 10.14 s. It does not establish sustained throughput, leak freedom, long-duration reliability or ECU latency.

[Final local record](pleos-app-r6/validation/FINAL_LOCAL_VERIFICATION.md) · [Host results](pleos-app-r6/validation/HOST_RESULTS.txt) · [R5 Android build](engineering-r4/validation/ANDROID_R5_BUILD_20261209.md) · [R5 browser check](engineering-r4/validation/BROWSER_R5_MACOS_20261209.md)

[Final CI success](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/actions/runs/48286086876) — tested code revision `8c65709`; no new test run is claimed for this README edit.

## 5. Design and debugging records

| Problem | Change | Evidence |
| --- | --- | --- |
| Duplicate platform computations | Shared Kotlin source and input contract | [R5 integration record](engineering-r4/docs/INTEGRATION_R5.md) |
| Local page access and overlapping JVM requests | Separate page/API validation, bounded concurrent execution | HTTP, Chromium and bounded repetition records |
| Hosted SDK provisioning failed | Pin command-line tools, verify checksum, configure SDK path | [Failed CI](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/actions/runs/48284798900) → [passing CI](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/actions/runs/48286086876) |

## 6. UI and reproduction

[Mobile R5](mobile-android-v1.0/README.md) · [Pleos Lab R6](pleos-app-r6/README.md) · [Browser lab](engineering-r4/README.md) · [Historical R3 UI](browser-demo/README.md)

No official Pleos runtime screenshot is available. Earlier R3 browser captures and generated concept images are not R6 runtime evidence. R6 includes wide/narrow research layouts and an application lifecycle lock.

```bash
# Repository root, development environment only
bash pleos-app-r6/scripts/check.sh
CG_BROWSER_TEST=1 bash pleos-app-r6/scripts/check.sh
bash engineering-r4/scripts/run-lab.sh 8766
```

Android build requires JDK 17, Gradle 9.3.1 and configured SDK. Host/browser tests require Kotlin CLI, Python and Playwright/Chromium. Build the two apps sequentially because they reference the shared core.

[Host CI](.github/workflows/chargeguardian-r6-lab.yml) · [Build CI](.github/workflows/chargeguardian-final-r6.yml)

## 7. History and contribution scope

Initial design → [Audited v0.3.1](pleos-app-v0.3.1/) → [Resilience](pleos-resilience-lab/) → [Assurance R2](pleos-assurance-lab-r2/) → [Portfolio R3](pleos-portfolio-r3/) → R4 stress/review → R5 shared core → R6 separate research UI and build/runtime verification.

[Requirements](docs/REQUIREMENTS.md) · [Original architecture](docs/ARCHITECTURE.md) · [Algorithms](docs/ALGORITHMS.md) · [AI research plan](docs/AI_MODEL.md) · [Contributions](CONTRIBUTIONS.md)

This independent project used AI-assisted coding and documentation. Proposed code and documentation require review against implementation and observed results; AI use does not establish correctness. Contribution and AI assistance should be explained against the development records and Git history. No independent senior code audit is claimed. Code entry points are a review guide, not a complete quality assessment.

**Open review items:** module cohesion/coupling, oracle independence, mutation/branch coverage, computational complexity, real-data validation, official Pleos SDK/emulator, long-duration operation and user evaluation. This is a synthetic research simulator, not an OEM product or certified safety system.


[Previous complete README (pre-edit commit)](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/blob/da14ebea9907b445d59d51931f9d1c5789067ade/README.md)
