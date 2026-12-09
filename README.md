# ChargeGuardian AI — Automotive Intelligence

**Engineering R6 · Shared Kotlin Core · Mobile / Pleos Lab / Runtime SIL**

[한국어](README_KR.md) · [Architecture](#04-system-architecture) · [Verification](#07-verification-evidence) · [Run locally](#08-build-and-reproduce) · [Development history](#09-engineering-history)

> Offline automotive software research prototype. All recommendation inputs and outputs are synthetic fixtures. Pleos Lab is a Pleos-targeted development prototype, not a certified Pleos application. Do not use these estimates for driving, charging or vehicle control.

<!-- CG_R6_README_PORTFOLIO_V2 -->
<!-- CG_R6_FINAL -->

## 01. Project overview

ChargeGuardian investigates how an EV energy-decision interface can remain understandable and internally consistent when battery assumptions, charger observations, fallback availability and application state change. The original technical proposal evolved into a shared Kotlin decision engine, native Android mobile application, a separate landscape-oriented Pleos Lab and a local runtime software-in-the-loop (SIL) environment.

The engineering priority is **decision integrity before recommendation**: validate the input, evaluate the primary and directed fallback fixtures, explain exclusions, and allow a local review only while the result is current. A simulated acknowledgement is not confirmation that a physical charger or vehicle executed a command.

| Mobile Android R5 | Pleos Lab R6 | Runtime SIL |
| --- | --- | --- |
| Native Kotlin/Compose mobile research UI; separate read-only online directory | Native Kotlin/Compose offline lab, wide/narrow layouts, default locked | Browser UI calling the actual Kotlin engine through a loopback-only HTTP service |
| [Source & build](mobile-android-v1.0/) | [Source & build](pleos-app-r6/) | [Source & run](engineering-r4/) |

## 02. Engineering principles

The methodology transfers lessons from embedded interface engineering (including Accessible Dial), not its private source code or hardware evidence.

| Principle | ChargeGuardian implementation |
| --- | --- |
| One source of truth | Compile the same `RobustEngine`, `ReviewSession` and bounded `MobileR4Input` into the Android core and JVM laboratory. R6 references the existing Gradle core module; no duplicated decision engine. |
| Separate intent from confirmation | Revision-bound preview and local ACK; reject stale/conflicting updates and expire reviews after 30 seconds. Neither action dispatches vehicle or navigation commands. |
| Fail explicitly | Distinguish `PROPOSED`, `DEGRADED`, `BLOCKED`; missing, invalid, stale and unavailable fixture data do not silently become eligible. Strict fallback is the default. |
| Reproduce before changing | Deterministic fixtures, seeded stress cases, independent arithmetic checks, host/HTTP/browser regression and evidence logs. |
| Design as a system | Dark, White and High Contrast themes, labeled values and statuses, consistent review semantics, layout adaptation; accessibility is a design goal, not a measured user-study result. |
| Bound work and isolate failures | Loopback origin checks, bounded server connections/JVM concurrency, timeouts, cancellation of obsolete browser requests and input invalidation. |
| Preserve the baseline | Additive development branches, source SHA-256 checks, build/lint/signature verification, explicit test boundaries and historical records. |

## 03. Mathematical and state model

The baseline energy model uses battery capacity, initial SoC, distance, efficiency and consumption multiplier. The robust layer applies a bounded synthetic stress multiplier and failure-wait energy term. Directed station-to-station fixture legs and cumulative arrival times are evaluated independently of the origin; reverse routes are not inferred.

For illustration, travel energy is proportional to distance divided by efficiency, scaled by the multiplier; waiting energy is idle power multiplied by waiting duration in hours. The model converts energy to SoC using the configured capacity. `RobustEngine` implements the precise bounds, transformed scenario and eligibility checks. These assumptions are not calibrated prediction intervals or real vehicle measurements.

```mermaid
flowchart TD
    I[Validated synthetic input] --> E[Baseline eligibility and energy estimate]
    E --> S[Stress-aware evaluation]
    S --> F[Directed fallback and cumulative ETA]
    F --> P{Policy and fixture evidence}
    P -->|Eligible with fallback| R[PROPOSED]
    P -->|Relaxed policy only| D[DEGRADED: no preview]
    P -->|Invalid or insufficient evidence| B[BLOCKED]
    R --> V[Revision-bound preview]
    V --> A[Local acknowledgement]
    V --> X[Invalidate: edit / expiry / conflict]
    A --> X
```

[Engine](engineering-r4/src/RobustEngine.kt) · [Review reducer](engineering-r4/src/ReviewSession.kt) · [Input contract](engineering-r4/src/MobileR4Input.kt) · [Algorithm background](docs/ALGORITHMS.md)

## 04. System architecture

```mermaid
flowchart TB
    M[Mobile Android R5 / Compose] --> A[MobileR4Input]
    P[Pleos Lab R6 / Compose] --> B[Bench: lab lock and lifecycle]
    B --> A
    W[Runtime SIL browser] --> H[Loopback HTTP / bounded JVM]
    H --> C[LabCli]
    C --> A
    subgraph K[Shared Kotlin domain]
        A --> F[MockProvider / synthetic scenario]
        F --> R[RobustEngine + baseline Engine]
        R --> S[ReviewSession]
    end
    S --> M
    S --> B
    S --> C
    C --> H
    H --> W
    M -. independent read-only directory .-> O[Public station and weather lookup]
    T[Host regression / HTTP / UI checks] -. verification .-> K
```

The mobile directory is separate from the synthetic recommendation pipeline. The browser creates a scripted review trace per request; it is not a persistent remote session. Pleos Lab has no network permission, vehicle telemetry or route dispatch. Its mock enable switch is not an actual parked-state detector.

| Layer | Implementation / source |
| --- | --- |
| Domain and input validation | [`mobile-android-v1.0/core`](mobile-android-v1.0/core/) + [`engineering-r4/src`](engineering-r4/src/) |
| Android mobile | [`mobile-android-v1.0/app`](mobile-android-v1.0/app/) |
| Pleos-targeted research UI | [`pleos-app-r6/app`](pleos-app-r6/app/) |
| Runtime SIL | [`engineering-r4/lab`](engineering-r4/lab/) — Python HTTP, HTML/CSS/JS, actual Kotlin/JVM execution |
| Test suites | [`engineering-r4/tests`](engineering-r4/tests/) · [`pleos-app-r6/tests`](pleos-app-r6/tests/) |
| Toolchain | JDK 17, Gradle 9.3.1, AGP 9.1.1, Kotlin Compose 2.2.10, compile SDK 37.0; R6 target SDK 34 / min SDK 28. Host CLI tested separately on JDK 21 / Kotlin JVM 2.5.0. |

## 05. Interaction and visual identity

A restrained, Bauhaus-influenced visual language emphasizes numerical hierarchy, geometry and meaningful status feedback instead of decoration. The same concepts are presented through different screen layouts, rather than stretching the mobile UI to fit every platform.

| Feature | Implemented scope |
| --- | --- |
| Shared fixture input | SoC, capacity, efficiency, reserve, multiplier, connector, event and stress parameters |
| Results | Nominal/stressed SoC, candidate and fallback fixtures, exclusion reasons, review status |
| Review | Preview, local ACK, invalidation and expiry; no actual dispatch |
| Pleos Lab | Wide layout at 760 dp or above; narrow two-tab layout; 56 dp primary controls; explicit laboratory lock; background/recreation resets review |
| SIL | Scenario presets, energy bars, historical JSON export, obsolete-request cancellation, responsive viewport and themes |

[Current SIL](engineering-r4/README.md) · [Pleos Lab design and acceptance checklist](pleos-app-r6/validation/ACCEPTANCE.md) · [Historical static demo](browser-demo/README.md) (precomputed results, not the runtime SIL)

## 06. Integration and troubleshooting

| Issue | Engineering response | Evidence boundary |
| --- | --- | --- |
| Separate recommendation implementations | Shared core and common adapter | Host parity, Android compilation |
| Late, stale or conflicting state | Immutable snapshots, revisions, local review expiry, input invalidation | Boundary and browser tests |
| Loopback page rejected | Permit top-level document navigation; retain restrictive API/Origin policy | HTTP and Chromium tests |
| Excess JVM work | Bounded connections and engine slots, request timeouts | Source and bounded test; no ECU timing claim |
| Missing Android SDK package | Install command-line tools; discover `platforms;android-37.0` | Mac build transcript |
| Gradle 9 discovers no JUnit tests | Explicit executable Kotlin check dependencies, scoped empty-discovery setting | Successful core check, Lint and APK build |
| Pleos integration risk | Separate additive R6 project referencing existing core; no vendor SDK dependency | Host checks and generic Android build, not Pleos certification |

[Engineering decisions](engineering-r4/docs/ENGINEERING_RECORD.md) · [R5 integration ADRs](engineering-r4/docs/INTEGRATION_R5.md) · [Traceability](engineering-r4/docs/TRACEABILITY.md)

## 07. Verification evidence

Previously recorded local results (2026-12-09, before final closeout):

| Verification | Recorded result | Scope |
| --- | ---: | --- |
| Baseline core + mobile + r4 + r5 + R6 Lab | **103/103 groups PASS** | Executable Kotlin host checks (60 + 13 + 16 + 5 + 9) |
| HTTP integration | **8/8 PASS** | Local runtime SIL |
| Fixed comparison / seeded stress | 1,212 / 20,000 cases | Synthetic fixtures, not independent real journeys |
| Adapter parity | 4,848 combinations | 12 events × 4 plugs × 101 integer SoC values; common code, not independent prediction accuracy |
| Mobile R5 build / Lint / debug signature | PASS | Local Mac build, 63 s |
| Pleos Lab R6 build / Lint / debug signature | PASS | Local Mac build, 28 s |
| Chromium SIL acceptance | PASS | Recorded R5 macOS sequence: Kotlin request, ACK trace, invalidation, expiry, outage, themes, mobile viewport |

### Final local run outcomes

| Check | Status |
| --- | --- |
| Host and Chromium | PASS |
| Mobile R5 build | PASS |
| Pleos Lab R6 build | PASS |
| Bounded SIL repetition | PASS |
| Generic Android emulator boot | PASS |
| Mobile-R5 initial launch | PASS |
| Mobile-R5 UI parity | PASS |
| Mobile-R5 local ACK | PASS |
| Mobile-R5 expiry | PASS |
| Mobile-R5 process check | PASS |
| Pleos-Lab-R6 initial launch | PASS |
| Pleos-Lab-R6 UI parity | PASS |
| Pleos-Lab-R6 local ACK | PASS |
| Pleos-Lab-R6 expiry | PASS |
| Pleos-Lab-R6 background relock | PASS |
| Pleos-Lab-R6 process check | PASS |
| Official Pleos environment | NOT TESTED |
| Full manual UI / long-duration soak | NOT TESTED |

[Final local verification record](pleos-app-r6/validation/FINAL_LOCAL_VERIFICATION.md) · [R6 host evidence](pleos-app-r6/validation/HOST_RESULTS.txt) · [R5 Android build](engineering-r4/validation/ANDROID_R5_BUILD_20261209.md) · [R5 browser acceptance](engineering-r4/validation/BROWSER_R5_MACOS_20261209.md) · [R5 CI](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/actions/runs/48277884869)

The final record is generated from actual script outcomes, not a planned test list. Local debug APK hashes, bounded SIL latency and emulator outcomes are recorded only where observed. A passing build does not imply successful runtime interaction. Generic Android emulator acceptance is not official Pleos compatibility. No long-duration soak, real-world performance, user study, functional safety, live charger availability or trained AI accuracy is established.


### Hosted CI provisioning

The initial R6 hosted build failed at SDK provisioning (`sdkmanager: command not found`, exit 127), after the host/browser step. The workflow now installs Google's version-pinned Linux command-line tools, verifies their SHA-256, configures an isolated SDK root and validates required packages before the two Android builds. This is a configuration correction, not a remote PASS assertion. [Original failed run](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/actions/runs/48284798900) · [Current R6 workflow runs](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/actions/workflows/chargeguardian-final-r6.yml?query=branch%3Aengineering%2Fr6-pleos-lab-20261209).

## 08. Build and reproduce

Use the full repository with JDK 17, the pinned Gradle distribution and the configured Android SDK. For host/SIL tests use the Kotlin CLI and Python 3; optional browser checks require Playwright and Chromium. Build Android projects sequentially because both reference the same core module.

```bash
# From repository root — host + HTTP regression
bash pleos-app-r6/scripts/check.sh

# Optional real browser acceptance (Playwright/Chromium installed)
CG_BROWSER_TEST=1 bash pleos-app-r6/scripts/check.sh

# Runtime SIL (open the printed loopback address locally)
bash engineering-r4/scripts/run-lab.sh 8766
```

```bash
# From repository root; configured Gradle on PATH
(cd mobile-android-v1.0 && gradle --no-daemon :core:check :app:lintDebug :app:assembleDebug)
(cd pleos-app-r6 && gradle --no-daemon :core:check :app:lintDebug :app:assembleDebug)
```

[Bounded SIL repetition test](pleos-app-r6/scripts/endurance.py) · [R6 host workflow](.github/workflows/chargeguardian-r6-lab.yml) · [Final build/browser workflow](.github/workflows/chargeguardian-final-r6.yml) (configuration is not proof of a successful remote run; consult [Actions](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/actions)). No public APK or SDK credentials are required. Use development emulators only.

## 09. Engineering history

| Milestone | Scope |
| --- | --- |
| Original technical design | [Requirements](docs/REQUIREMENTS.md), [architecture](docs/ARCHITECTURE.md), [data engineering](docs/DATA_ENGINEERING.md), [AI research plan](docs/AI_MODEL.md) |
| Audited v0.3.1 | [Historical native source and verification](pleos-app-v0.3.1/) |
| Resilience / Assurance / Portfolio R3 | [Resilience](pleos-resilience-lab/) · [Assurance R2](pleos-assurance-lab-r2/) · [Portfolio R3](pleos-portfolio-r3/) |
| R4 | Stress-aware fallback and revision-bound review; runtime Kotlin SIL |
| R5 | Android integration, shared input contract, redesigned runtime SIL, local Android build and browser evidence |
| R6 | Additive Pleos-targeted offline Lab, lifecycle/lock adapter and shared validation; final closeout records |

[Previous root README — archived in Git at R5 baseline](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/blob/67d72d7/README.md) · [Original changelog](CHANGELOG.md) · [Contribution scope](CONTRIBUTIONS.md)

## 10. Research and deployment boundaries

This is independent software research, not an OEM-affiliated product. The original predictive AI and vehicle integration designs remain research plans; no trained model is claimed in the shared R6 engine. Official Pleos SDK access, platform restrictions, official emulator compatibility, app distribution and real vehicle validation are separate, unverified scopes. No actual vehicle telemetry or control is provided by the Pleos Lab. Keep the SIL loopback-only; do not deploy it as a public service. The final automation publishes source and sanitized verification summaries on the R6 development branch only; no merge, force push, public debug APK or release.
