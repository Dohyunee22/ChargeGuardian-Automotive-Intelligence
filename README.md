# ChargeGuardian AI

<!-- CG_R6_FINAL -->
## Engineering R6 — multi-platform research closeout

One shared Kotlin fixture engine, Mobile Android R5, Pleos Lab R6 and Runtime SIL. Older sections below retain historical status; see the current verification record for measured results and limitations.

- [Pleos Lab R6 source and instructions](pleos-app-r6/README.md)
- [Final local verification record](pleos-app-r6/validation/FINAL_LOCAL_VERIFICATION.md)
- [Reproducible bounded SIL repetition test](pleos-app-r6/scripts/endurance.py)
- [Mobile source](mobile-android-v1.0/README.md) · [Runtime SIL](engineering-r4/README.md)
- [CI definition](.github/workflows/chargeguardian-final-r6.yml) (remote outcome is separate from local results)

Debug research APKs only; synthetic data, no official Pleos SDK certification, no live vehicle control, no real driving or charging suitability claim.
<!-- END_CG_R6_FINAL -->


## Engineering r5 — integrated Android + runtime SIL

The mobile simulation tab now directly compiles and calls the shared r4 Kotlin engine and review reducer. The local browser lab uses the same bounded vehicle/stress input adapter, with redesigned status, energy comparison, scenario presets, fault trace and simulation JSON export. Loopback-only access remains enforced; top-level navigation to the local document is permitted. Existing online directory and historical Pleos/static demo releases are preserved.

- [Integration architecture, ADRs and validation boundaries](engineering-r4/docs/INTEGRATION_R5.md)
- [Host integration test transcript](engineering-r4/validation/INTEGRATION_RESULTS.txt) · [Browser status](engineering-r4/validation/BROWSER_INTEGRATION_STATUS.txt)
- [Android source and build instructions](mobile-android-v1.0/README.md) · [Runtime SIL](engineering-r4/README.md)

Source-integrated, simulation-only. Android APK/device acceptance and live vehicle/charger integration are not claimed. The r4 entry and older releases below are historical records.

<!-- CG_ENGINEERING_R4 -->
## Engineering r4 — stress-aware fallback and decision integrity

Additive offline research layer, reusing the existing mobile Kotlin core without rewriting historical Android or browser-demo releases.

- Conservative synthetic travel and failure-wait energy model, directed fallback and cumulative ETA checks.
- Strict/relaxed policy with explicit blocked/degraded states; revision-bound preview and local acknowledgement.
- Local runtime SIL: every request executes Kotlin, rather than reading precomputed fixture outputs.
- Host verification: 60 baseline core groups, 13 baseline mobile groups, 16 new r4 groups and 6 HTTP tests passed in the recorded environment. The r4 suite includes 1,212 fixed cases and 20,000 seeded stress cases.
- [r4 source, run instructions and validation](engineering-r4/README.md) · [Engineering decisions](engineering-r4/docs/ENGINEERING_RECORD.md) · [Requirements traceability](engineering-r4/docs/TRACEABILITY.md)

Simulation only. Browser acceptance was blocked in the test environment; Android/Pleos integration, actual vehicle measurements and trained AI are not claimed. The old releases below are retained as historical and separately runnable artifacts.
<!-- END_CG_ENGINEERING_R4 -->


<!-- CG_MOBILE_V1 -->
## Connected Intelligence — Android Mobile (v1.0 baseline / r5 integration)

Native Android research application for offline vehicle simulation and read-only online data exploration. The mobile application is separate from the Pleos Automotive prototype and browser demonstration.

| Engineering component | Implementation scope |
|---|---|
| Vehicle input | Manual SoC, usable capacity, efficiency, reserve, consumption multiplier and connector type |
| Simulation | Shared r4 Kotlin source, 12 synthetic scenarios, stress policy, fallback evaluation and local review |
| Station directory | User-selected public city-centre areas, OpenStreetMap/Overpass, exact connector-tag matching |
| Regional weather | Open-Meteo model data; independent from synthetic energy estimates |
| Interface | Dark, White and High Contrast themes; mobile scroll layout |
| Privacy | No GPS permission, no embedded API credentials, no vehicle-control APIs |
| Platform | API 37 target configuration, minSdk 28; Android build and device acceptance pending |

**Recorded v1.0 baseline host validation:** 60 core check groups and 13 mobile check groups passed. The current macOS build attempt has verified JDK 17 but stopped before Android compilation because the SDK Command-line Tools are not installed or not detected. No APK or device acceptance is claimed.

- [Mobile source and build instructions](mobile-android-v1.0/README.md)
- [Data boundary and privacy](mobile-android-v1.0/docs/DATA_AND_PRIVACY.md)
- [Device acceptance checklist](mobile-android-v1.0/docs/ACCEPTANCE.md)
- [Recorded host test results](mobile-android-v1.0/validation/CORE_RESULTS.txt)
- [Build status](mobile-android-v1.0/validation/BUILD_STATUS.txt)
- [Archived v1.0 macOS APK build helper (requires original v1.0 ZIP)](mobile-android-v1.0/scripts/build-apk-from-archive-macos.sh)

Map directory metadata does not establish charger availability, actual driving range, or verified compatibility. Use the research simulator only in a non-driving setting. Native Android/Pleos execution and live service integration require separate validation.
<!-- END_CG_MOBILE_V1 -->


<!-- CG_BROWSER_DEMO -->
## Runtime demonstration — Browser Lab

**Automotive Intelligence · r3 Kotlin fixture outputs · offline simulation**

![ChargeGuardian dark overview](browser-demo/screenshots/01-overview-dark.png)

![ChargeGuardian white overview](browser-demo/screenshots/04-overview-white.png)

[Evidence screen](browser-demo/screenshots/02-evidence.png) · [Policy comparison](browser-demo/screenshots/03-comparison.png) · [Mobile high contrast](browser-demo/screenshots/05-mobile-contrast.png)

[Browser demo source and run instructions](browser-demo/README.md) · [Browser test results](browser-demo/BROWSER_TEST_RESULTS.txt)

These are actual Chromium captures of a separate offline browser demo using 1,212 exported Kotlin fixture results. They are not native Android or Pleos emulator captures. Actual platform integration and APK validation remain pending.
<!-- END_CG_BROWSER_DEMO -->


<!-- CHARGEGUARDIAN_PORTFOLIO_R3 -->
## Latest engineering portfolio — UI & SDK Preparation r3

**Native Android laboratory prototype · Kotlin / Compose · software assurance · independent automotive research**

The November 2026 technical proposal and earlier milestones are retained below. This is the latest integrated source and documentation release; the recommendation and API baseline remains 0.4.0.

| Area | Deliverable |
|---|---|
| Presentation | Overview, Evidence, Compare and System pages; three palettes and responsive layout |
| State consistency | Revision-bound presentation checks; stale or conflicting results withheld |
| SDK preparation | Isolated dependency probe; official SDK coordinates documented; resolution pending |
| Algorithms and research | Directed graph, fallback evaluation, common-domain and compound-case analysis |
| Recorded host regression | 60 Kotlin groups + 27 HTTP tests + 11 resilience + 15 assurance/gate = 113 |

### Latest source and documentation

- [Complete r3 project](pleos-portfolio-r3/)
- [UI and SDK audit](pleos-portfolio-r3/docs/R3_UI_SDK_AUDIT.md)
- [SDK dependency probe](pleos-portfolio-r3/sdk-probe/)
- [Engineering portfolio](pleos-portfolio-r3/docs/ENGINEERING_PORTFOLIO.md) · [한국어 개발 기록](pleos-portfolio-r3/docs/PORTFOLIO_KO.md)
- [OEM comparison](pleos-portfolio-r3/docs/OEM_COMPARISON.md) · [Architecture](pleos-portfolio-r3/docs/ARCHITECTURE.md) · [Algorithms](pleos-portfolio-r3/docs/ALGORITHMS.md)
- [Requirements](pleos-portfolio-r3/docs/REQUIREMENTS_TRACEABILITY.md) · [API contract](pleos-portfolio-r3/docs/API_CONTRACT.md)
- [Resilience](pleos-portfolio-r3/docs/RESILIENCE_RESEARCH.md) · [Assurance](pleos-portfolio-r3/docs/ASSURANCE_CASE.md) · [Release readiness](pleos-portfolio-r3/docs/RELEASE_READINESS.md)
- [Development history](pleos-portfolio-r3/docs/CHANGELOG.md) · [Contribution scope](pleos-portfolio-r3/CONTRIBUTIONS.md)
- [Archived r3 regression log](pleos-portfolio-r3/validation/R3_HOST_REGRESSION.txt) · [Environment preflight](pleos-portfolio-r3/validation/R3_ENVIRONMENT_PREFLIGHT.txt)

Simulation-only stationary laboratory source. Android APK compilation, lint, SDK artifact resolution, SDK API integration, emulator acceptance and real-world validation remain pending. No product release, real driving guidance or safety certification is claimed. Earlier milestones remain historical evidence, not separate current releases.

---
<!-- END_CHARGEGUARDIAN_PORTFOLIO_R3 -->


<!-- CHARGEGUARDIAN_ASSURANCE_R2 -->
## Historical engineering portfolio — Assurance Lab r2

**Automotive intelligence research · Kotlin / Android Automotive · graph algorithms · software assurance**

The original November 2026 design has evolved through mock MVP, Engineering, Audited, GraphLab, Resilience and Assurance milestones. The current Android/API baseline is 0.4.0; r2 adds offline research and verification evidence without changing that baseline.

| Area | Deliverable |
|---|---|
| Application | Native Kotlin/Compose source; stationary simulation only |
| Algorithm | Eligibility, directional fallback, evidence-aware ranking and graph indexing |
| Software reliability | Revision-bound state, strict local API contracts, regression and boundary checks |
| Research | Synthetic availability experiment, comparator, common-domain and compound-case audits |
| Verification | Archived 56 Kotlin groups + 27 API + 11 r1 + 12 r2 + 3 gate tests (109 total) |

### Source and full technical documentation

- [Complete latest application and research source](pleos-assurance-lab-r2/)
- [Engineering portfolio and full development rationale](pleos-assurance-lab-r2/docs/ENGINEERING_PORTFOLIO.md)
- [한국어 개발 종합 기록](pleos-assurance-lab-r2/docs/PORTFOLIO_KO.md)
- [OEM public feature review and differentiation](pleos-assurance-lab-r2/docs/OEM_COMPARISON.md)
- [Architecture](pleos-assurance-lab-r2/docs/ARCHITECTURE.md) · [Algorithms](pleos-assurance-lab-r2/docs/ALGORITHMS.md) · [Requirements](pleos-assurance-lab-r2/docs/REQUIREMENTS_TRACEABILITY.md)
- [GraphLab comparison](pleos-assurance-lab-r2/docs/EXTENSION_REVIEW.md) · [Resilience](pleos-assurance-lab-r2/docs/RESILIENCE_RESEARCH.md) · [Assurance](pleos-assurance-lab-r2/docs/ASSURANCE_CASE.md)
- [API contract](pleos-assurance-lab-r2/docs/API_CONTRACT.md) · [Prediction research](pleos-assurance-lab-r2/docs/AI_RESEARCH.md) · [UI plan](pleos-assurance-lab-r2/docs/UI_AND_PLEOS.md)
- [Development history](pleos-assurance-lab-r2/docs/CHANGELOG.md) · [Release readiness](pleos-assurance-lab-r2/docs/RELEASE_READINESS.md) · [Archived host gate](pleos-assurance-lab-r2/validation/R2_HOST_GATE.txt)
- [Project scope and responsibility](pleos-assurance-lab-r2/CONTRIBUTIONS.md)

The archived tests establish only host behavior on synthetic inputs. Android APK build, lint, Pleos emulator acceptance, SDK/data integration and real-world validation are not completed. No actual charging success, vehicle control, safety certification, OEM affiliation or product release is claimed. Earlier design documentation below is retained as historical context.

---
<!-- END_CHARGEGUARDIAN_ASSURANCE_R2 -->


## Latest Research — Resilience Lab

An extension of the ChargeGuardian AI project
focused on common-domain failure analysis,
fallback resilience and reproducible simulation.

### Engineering Scope

- Common-domain failure modeling
- Directed graph resilience evaluation
- Explicit uncovered scenario analysis
- Independent reference-model comparison
- Deterministic regression tests
- Public automotive feature comparison

### Validation

- 11 new resilience tests passed
- 300 seeded reference comparison cases
- 100-node and 9,900-edge synthetic graph
- 50 SHA-256 manifest entries verified

### Source and Documentation

- [Complete implementation](pleos-resilience-lab/)
- [Technical documentation](pleos-resilience-lab/README.md)
- [Research methodology](pleos-resilience-lab/docs/RESILIENCE_RESEARCH.md)
- [Validation results](pleos-resilience-lab/validation/RESILIENCE_RESULTS.txt)

This is an offline research extension.
No real vehicle integration or production
safety guarantee is claimed.


## Latest Implementation — Audited Edition v0.3.1

**December 2, 2026 | Native Android Automotive Research Prototype**

The original November 2026 technical proposal has been
extended into a modular software research prototype.

This section supersedes earlier implementation-status
descriptions for the latest release.

### Engineering Deliverables

| Component | Implementation |
|---|---|
| Android UI | Kotlin and Jetpack Compose source |
| Recommendation | Independent Kotlin domain engine |
| Energy modeling | Arrival SoC and fallback reachability |
| Data validation | Strict input and observation checks |
| State management | Revision-bound state transitions |
| Backend | FastAPI simulation contract |
| Research | Synthetic availability prediction experiment |
| Verification | Automated checks and integrity manifests |

### Recorded Validation Results

| Verification | Result |
|---|---:|
| Kotlin core check groups | 52/52 PASS |
| API contract tests | 26/26 PASS |
| Independent reference comparisons | 600 |
| API boundary combinations | 120 |
| Release manifest entries | 43/43 PASS |

### Latest Application Source

- [Android Engineering Edition](pleos-app-v0.3.1/)
- [Application Documentation](pleos-app-v0.3.1/README.md)
- [System Architecture](pleos-app-v0.3.1/docs/ARCHITECTURE.md)
- [Algorithms](pleos-app-v0.3.1/docs/ALGORITHMS.md)
- [API Contract](pleos-app-v0.3.1/docs/API_CONTRACT.md)
- [AI Research](pleos-app-v0.3.1/docs/AI_RESEARCH.md)
- [Requirements Traceability](pleos-app-v0.3.1/docs/REQUIREMENTS_TRACEABILITY.md)
- [Release Audit](pleos-app-v0.3.1/docs/RELEASE_AUDIT.md)
- [Supplemental Audit](pleos-app-v0.3.1/docs/SUPPLEMENTAL_AUDIT.md)
- [Core Test Results](pleos-app-v0.3.1/validation/CORE_RESULTS.txt)
- [API Test Results](pleos-app-v0.3.1/validation/API_RESULTS.txt)
- [Development History](pleos-app-v0.3.1/docs/CHANGELOG.md)

### Implementation Scope

This release is a simulation-only research prototype.

Android APK compilation, Pleos SDK integration,
emulator acceptance testing and actual vehicle
validation remain pending.

No production AI prediction accuracy, real driving
safety or charging availability guarantee is claimed.

---



## Pleos Connect Android Application

**New implementation milestone — December 2, 2026**

The repository now includes a native Android
prototype based on Kotlin and Jetpack Compose.

- Independent Kotlin recommendation engine
- Simulated vehicle and charger data
- Battery energy estimation
- Fallback-aware charging evaluation
- Six simulation event modes
- Fourteen passing core test groups

[Android Application Source](pleos-app/)

[Application Documentation](pleos-app/README.md)

[Core Validation Results](pleos-app/validation/CORE_RESULTS.txt)

The Android build and Pleos emulator integration
remain pending. No live vehicle or trained AI
model is included.



### Intelligent EV Charging Decision Support

![Domain](https://img.shields.io/badge/Domain-Automotive_Software-143C43)
![Architecture](https://img.shields.io/badge/Architecture-Modular-168D88)
![Python](https://img.shields.io/badge/Planned_Backend-Python_FastAPI-3776AB)
![Kotlin](https://img.shields.io/badge/Planned_App-Kotlin-7F52FF)
![AI](https://img.shields.io/badge/AI-Model_Design-168D88)
![Status](https://img.shields.io/badge/Status-Technical_Design-D4A017)

> An EV charging decision-support system designed
> to evaluate charging risk, battery reachability,
> and alternative charging routes.

## 01. Project Overview

ChargeGuardian AI is an independent automotive
software design project.

The project was prepared in November 2026
for a Hyundai Motor Group vehicle application
development competition.

Its purpose is to support EV drivers by combining
vehicle battery information, charging infrastructure
data, estimated travel energy, and uncertainty-aware
charging recommendations.

The principal design concept is to evaluate not
only whether a vehicle can reach a charging station,
but also whether an alternative station remains
reachable if the primary charging attempt fails.

## 02. Project Information

| Category | Description |
|---|---|
| Project | ChargeGuardian AI |
| Date | November 15, 2026 |
| Development type | Independent project |
| Role | Planning and system design |
| Domain | Automotive software and EV charging |
| Platform target | Pleos Connect |
| Planned frontend | Kotlin / Jetpack Compose |
| Planned backend | Python / FastAPI |
| Planned AI | Statistical models / LightGBM |
| Current status | Technical design and validation planning |

## 03. Problem Definition

Charging station availability can change between
the time of search and the time of arrival.

A station that appears available may become occupied
or unavailable before the driver arrives.

Furthermore, distance alone does not determine
whether a charging station is suitable.

The proposed system considers:

- Battery state of charge.
- Estimated route energy consumption.
- Charger compatibility.
- Operating and accessibility conditions.
- Charger status and observation freshness.
- Alternative charging station reachability.
- Uncertainty in external data.

## 04. Core Design Principles

### Arrival-Aware Availability

Evaluate charging availability in the context
of the expected arrival time.

### Fallback-Aware Routing

Evaluate whether another charging station remains
reachable if the primary charging attempt fails.

### Context-Aware Replanning

Reassess recommendations when vehicle conditions
or charging infrastructure observations change.

### Evidence-Aware Explanation

Distinguish observed information, estimated values,
simulation inputs, and unknown data.

## 05. Proposed System Architecture

```mermaid
flowchart TD
    V[Vehicle Data Provider] --> A[Data Integration]
    S[Charging Infrastructure Provider] --> A
    M[Mock Data Providers] --> A
    A --> N[Validation and Normalization]
    N --> F[Eligibility Filter]
    F --> E[Energy Estimator]
    E --> R[Risk Engine]
    R --> B[Fallback Evaluation]
    B --> Q[Recommendation Engine]
    Q --> U[Automotive UI]
    U --> P[Navigation Adapter]
    S --> D[Observation Storage]
    D --> R
    U --> C[Context Reassessment]
    C --> Q
```

## 06. Planned Technology Stack

| Layer | Technology |
|---|---|
| Automotive application | Kotlin |
| User interface | Jetpack Compose |
| Vehicle information | Pleos Vehicle SDK |
| Location | FusedLocation SDK / Mock |
| Navigation | NaviHelper SDK |
| Voice guidance | TextToSpeech SDK, subject to support |
| Backend | Python FastAPI |
| Initial storage | JSON / SQLite |
| Extended storage | PostgreSQL |
| Data processing | Pandas |
| Statistical learning | scikit-learn |
| Future prediction | LightGBM |
| Version control | Git / GitHub |

The listed SDKs and frameworks represent
the planned development architecture.

Actual vehicle integration and API support
remain subject to verification.

## 07. Recommendation Engine

The proposed recommendation pipeline consists of:

1. Verify vehicle and charging data provenance.
2. Exclude incompatible charging infrastructure.
3. Check operating hours and access conditions.
4. Estimate arrival battery state of charge.
5. Exclude energy-infeasible candidates.
6. Evaluate observed status and uncertainty.
7. Evaluate alternative station reachability.
8. Return primary and fallback recommendations.
9. Reassess when meaningful changes occur.

## 08. Mathematical Modeling

Estimated travel energy:

    E_route = distance / efficiency

Estimated arrival SoC:

    SoC_arrival = SoC_initial
                  - 100 * E_route / E_usable

Fallback feasibility condition:

    E_remaining_A >= E_A_to_B + E_reserve

These equations define a simplified design model.
They do not establish real-world driving safety.

## 09. Illustrative Scenario

Assumed simulation inputs:

| Variable | Value |
|---|---:|
| Initial battery SoC | 32% |
| Usable battery capacity | 60 kWh |
| Estimated efficiency | 5 km/kWh |
| Distance to primary station | 18 km |
| Additional fallback distance | 12 km |
| Assumed reserve | 10% |

Illustrative calculation:

| Stage | Estimated result |
|---|---:|
| Energy consumed to Station A | 3.6 kWh |
| Arrival SoC at Station A | 26% |
| Additional energy to Station B | 2.4 kWh |
| Arrival SoC at Station B | 22% |
| Remaining margin above reserve | 12 percentage points |

This is a hypothetical calculation, not
a measurement from a real vehicle.

Energy feasibility alone does not establish
charging station availability.

## 10. Data Engineering

The design separates station-level metadata
from individual charger observations.

Three time concepts are distinguished:

- status_changed_at
- fetched_at
- last_observed_at

A successful API request does not establish
that every charger has been recently observed.

Unknown and incomplete information is
represented explicitly.

## 11. AI Development Strategy

The initial recommendation system is designed
as a deterministic rule-based engine.

A future machine-learning model would estimate
charger availability at the expected arrival time.

Planned model evaluation includes:

- State-transition probability baseline.
- LightGBM comparison.
- Chronological train-validation splitting.
- Brier score.
- Probability calibration.
- Data leakage prevention.

Charging availability and actual charging
success are treated as distinct outcomes.

No trained AI model or measured prediction
accuracy is claimed at the current stage.

## 12. Automotive UX and Safety

The application design separates parked
and driving-restricted interface states.

Detailed comparison and configuration
are intended for parked operation.

In-motion information and navigation requests
remain subject to platform policy and user approval.

No vehicle motion control or physical charging
equipment control is included.

## 13. Reliability and Exception Handling

The proposed exception policy covers:

- Missing battery information.
- Unsupported vehicle SDK capabilities.
- Unavailable or stale location data.
- Public API timeouts.
- Incomplete charger observations.
- No eligible charging station.
- Insufficient fallback energy.
- Navigation request failure.
- Repeated recommendation changes.

Unknown conditions are reported rather than
converted into unsupported certainty.

## 14. Technical Documentation

- [Requirements](docs/REQUIREMENTS.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Algorithms](docs/ALGORITHMS.md)
- [Data Engineering](docs/DATA_ENGINEERING.md)
- [AI Model Design](docs/AI_MODEL.md)
- [Vehicle Integration](docs/VEHICLE_INTEGRATION.md)
- [Automotive UX](docs/UX_DESIGN.md)
- [Engineering Decisions](docs/ENGINEERING_DECISIONS.md)
- [Validation Plan](validation/TEST_PLAN.md)
- [Development Roadmap](docs/ROADMAP.md)
- [Limitations](docs/LIMITATIONS.md)
- [Individual Contributions](CONTRIBUTIONS.md)

## 15. Individual Contributions

This independent project covers:

- Product concept and problem definition.
- Functional and non-functional requirements.
- Automotive software architecture.
- Mathematical energy modeling.
- Charging recommendation algorithm design.
- Data integration architecture.
- AI modeling and evaluation strategy.
- Vehicle SDK integration planning.
- User interface and exception policy design.
- Functional verification planning.
- Technical documentation.

## 16. Development Status

The documented design milestone includes:

- Technical design specification.
- Application concept.
- Proposed system architecture.
- Mathematical recommendation model.
- Data engineering design.
- Interface concept.
- Twelve planned validation scenarios.

Application implementation, vehicle integration,
live infrastructure data collection and AI model
training remain separate development milestones.

## 17. Related Engineering Projects

- [Accessible Dial](https://github.com/Dohyunee22/Accessible-Dial)
- [FPGA Digital Door Lock](https://github.com/Dohyunee22/FPGA-Digital-Door-Lock)

---

Independent Engineering Design Portfolio / 2026

This repository is an independent technical
design summary, not an official Hyundai Motor
Group product or an approved driving tool.
