# Engineering decisions / development record

Recorded 2026-12-09, after the code changes. This is a retrospective technical record, not a backdated engineering notebook. The implementation was AI-assisted; human review and acceptance are still necessary. Existing project contribution history is retained unchanged.

## Problem and design contract

The original project's nominal distance and freshness checks are useful but a failed first charging attempt can consume auxiliary energy and time. A fallback that passes a nominal calculation may not pass a more conservative assumption. A newer input can also invalidate a displayed proposal. The r4 layer examines both issues without changing the prior engine.

For initial SoC s, usable capacity C, efficiency eta, existing consumption multiplier m, additional stress fraction u, primary leg distance dA, fallback distance dAB, failure wait w minutes and assumed auxiliary power P (kW):

- E_A = dA / eta × m × (1+u)
- E_AB = dAB / eta × m × (1+u) + P × w / 60
- s_A = s - 100 × E_A / C
- s_B = s_A - 100 × E_AB / C
- t_B = t_A + w + t_AB

The engine converts the idle energy to equivalent km only inside the transformed fixture; the UI reports actual original primary ETA and cumulative fallback ETA. Reserve feasibility, access window, connector and snapshot freshness precede scoring. No extra energy multiplier above the existing model's 3.0 bound is accepted. No future availability is inferred from a current observation. Strict mode requires a feasible directed fallback under the same assumptions; relaxed mode may show a degraded result but cannot preview it. The reserve comparison inherits the base engine's 1e-9 tolerance. No waiting time or reserve value here is real-world guidance.

## ADR register

| ADR | Decision | Alternative and trade-off |
|---|---|---|
| R4-01 | Add a separate layer using existing mobile core at compile time | Rewriting Engine would invalidate historical snapshots and exported UI evidence; additive design preserves them, but native integration is pending. |
| R4-02 | Model travel stress plus failure waiting | Nominal estimate alone omits auxiliary load; conservative assumed margins reduce proposal coverage, but are not a calibrated uncertainty interval. |
| R4-03 | Require fallback by default | Ranking-only preference allows primary-only proposals; strict mode deliberately withholds more decisions. |
| R4-04 | Evaluate directed A→B leg and cumulative arrival | Origin→B distance is not a substitute for A→B; requires explicit graph edges and may block sparse fixtures. |
| R4-05 | Validate and freeze snapshot; bound numeric ranges and sizes | Mutable UI references and unbounded inputs risk inconsistent decisions. Copying costs memory; small fixture bounds are inherited. |
| R4-06 | Revision-bound preview + explicit local acknowledgement | Automatically accepting an old proposal is simpler but cannot model conflicts, duplicates and expiry. No actual actuation or authorization token. |
| R4-07 | Invalidate preview on conflicts and stale inputs; recover via newer revision | Retaining optimistic preview is more convenient but can conceal inconsistent state. Duplicate events do not extend the 30 s synthetic TTL. |
| R4-08 | Runtime Kotlin SIL over loopback HTTP | Previous exported JSON is fast and static; runtime model handles fractional SoC and stress policy, at JVM process startup cost. |
| R4-09 | Explicit source and limitations in UI | Avoids conflating offline simulation, live data directory, real vehicle APIs and trained AI. |
| R4-10 | Separate independent arithmetic invariants from baseline parity | A matching implementation alone can reproduce the same bug. The new arithmetic oracle independently checks primary and fallback energy. |
| R4-11 | Bound server input and disallow external host/origin; no request logs | Local lab, not production API. No authentication, TLS or production service assurance. |
| R4-12 | Append-only Git branch, source manifest, CI and logs | Preserve previous releases and evidence; do not force push or overwrite divergent changes. |

## Troubleshooting / evidence trail

| Issue | Action | Evidence |
|---|---|---|
| Nominal energy can omit failure waiting | Transform fallback leg energy and ETA; verify with independently computed kWh equation | `RobustChecks`: independent energy calculation, wait changes window |
| Primary feasible but fallback infeasible | Strict mode blocks; relaxed mode is explicit degraded | reserve and no-fallback tests |
| Snapshot observation is stale, absent or future | Use existing core freshness and stricter configurable threshold | freshness, provider faults, legacy core checks |
| Graph ambiguity or asymmetric links | Baseline rejects duplicate/invalid edges; directed fallback fixture | malformed and asymmetric tests |
| Stale revision, conflict or expired preview | Clear preview and acknowledgement, require newer revision for recovery | ReviewSession tests |
| Mutable data aliasing | Freeze nested inputs; verify mutation isolation | immutable snapshot test |
| Old result could survive form change | Clear displayed choices, abort request and use client revision guard; trace explicitly labels initial historical result | source inspection; browser acceptance pending |
| Unexpected HTTP input / missing local JVM | Bound query shape, timeout, loopback host allowlist, safe status responses | HTTP tests |
| Browser verification blocked | Chromium navigation returned ERR_BLOCKED_BY_ADMINISTRATOR; do not bypass policy | BROWSER_STATUS.txt; optional local acceptance script |

## Quantitative results and boundaries

Default stress policy: extra consumption 20%, 10 min failure wait, 1.5 kW assumed auxiliary load; 900 s snapshot age cap. At synthetic SoC 32%, C=60 kWh, eta=5 km/kWh, station A distance 18 km, A→B 12 km: nominal A 26%, stressed A 24.8%, stressed B 19.583333...%, cumulative B ETA 47 min. These are deterministic computations, not measurements.

Fixed grid (12 events × 101 integer SoC values): original engine selected a candidate in 753 cases; strict stressed policy selected 156; relaxed policy showed 579 degraded cases. Of stress-eligible nearest selections, 156 have a fallback; strict selections with fallback also 156. The fixed grid does not establish a superiority over nearest selection. A separate constructed asymmetric graph demonstrates different choices. No statistical inference from these fixtures.

Remaining: real vehicle/route data with consent, actual energy and availability calibration, chronological holdout/model calibration, independent Android/Pleos build and platform acceptance, reproducible latency characterization and security review. No model has been trained in r4. No SDK interfaces added. The UI is a lab, not an automotive driving UI.
