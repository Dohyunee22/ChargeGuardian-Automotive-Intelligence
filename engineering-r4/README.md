# ChargeGuardian AI — Engineering r4

**Decision integrity · stress-aware fallback · local SIL** | 2026-12-09

Offline automotive software research only. All stations, route distances, observations and vehicle values are synthetic. No actual navigation, charger control, vehicle SDK, predictive AI or functional-safety certification. Do not use for driving or charging decisions.

기존 2026-12-07 소스 스냅샷 `8811b879b589f3f3cd63af9001b3c8444361e4d8`에 추가하는 독립 검증 계층. Accessible Dial에서 사용한 설계/검증 방법론을 이식하되 그 프로젝트의 소스나 비공개 증빙을 복제하지 않는다. 기존 Android UI, API, browser-demo, 릴리스 이력 및 기여 문서는 변경하지 않는다.

## Run

Requirements: JDK 17+ (tested JDK 21), Kotlin CLI 1.9.0 (tested), Python 3.10+. No external runtime dependencies for core/HTTP checks.

From repository root:

```bash
bash engineering-r4/scripts/check.sh
bash engineering-r4/scripts/run-lab.sh
```

Open `http://127.0.0.1:8765/` locally after the terminal prints the address. Stop with Ctrl+C. Optional port argument; loopback binding only. The server compiles the same `mobile-android-v1.0/core` source, calls the JVM on each bounded request, and returns a scenario result and a scripted local review trace. It does not use the older browser demo's exported JSON. No persistent sessions or actual ACK to a vehicle; trace runs independently per request.

Optional browser acceptance (on a supported machine): install Playwright in an isolated Python environment, run `python -m playwright install chromium`, then `CG_BROWSER_TEST=1 bash engineering-r4/scripts/check.sh`. `CG_CHROMIUM` optionally selects a locally installed executable. Browser runtime was blocked in the generation environment; see validation status.

## Architecture

```mermaid
flowchart TD
    A[MockProvider / fixed synthetic fixtures] --> B[Existing Kotlin Engine: validate and filter]
    P[Bounded stress policy] --> C[RobustEngine: travel margin and failure-wait energy]
    B --> C
    C --> D[Directed fallback evaluation]
    D --> E[Proposed / degraded / blocked]
    E --> F[Revision-bound ReviewSession]
    F --> G[LabCli / JSON trace]
    G --> H[Loopback HTTP / UI]
    T[Host tests + independent arithmetic checks] --> C
    T --> F
```

Existing mobile core is a compile-time source dependency; no copy or generated data fork. `RobustEngine` evaluates a transformed synthetic scenario through the existing engine. `ReviewSession` models immutable revision acceptance, preview, local acknowledgement and invalidation. The UI clears prior displayed results on input changes, ignores old responses, and labels initial estimates as historical when a trace invalidates them. r4 is not wired into the native Android or Pleos UI yet.

## Validation and documentation

- [Engineering decision log and troubleshooting](docs/ENGINEERING_RECORD.md)
- [Requirements, tests, limitations](docs/TRACEABILITY.md)
- [Host + HTTP results](validation/HOST_RESULTS.txt)
- [Browser status](validation/BROWSER_STATUS.txt)
- [Source baseline SHA-256](validation/BASELINE_CORE.sha256)

The fixed 1,212-case comparison and 20,000 seeded stress cases use synthetic data. These are not independent road trips, probabilities or measured success rates. An energy margin is an assumption, not a proven bound. No claim of improved real-world safety or efficiency.
