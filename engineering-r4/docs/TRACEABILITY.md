# Requirements and validation traceability

| Requirement | Code | Check / status |
|---|---|---|
| R4-F01: existing baseline unchanged | mobile core + baseline hash | 60 core / 13 mobile groups rerun, source checks |
| R4-F02: stress reserve and waiting energy | RobustEngine | independent calculation, reserve, closing-time tests |
| R4-F03: directed fallback, strict and degraded | RobustEngine | asymmetric, no-fallback, zero-stress parity |
| R4-F04: input/data integrity | base Engine + RobustEngine | invalid policy, provider failures, ambiguous graph, freshness |
| R4-F05: immutable revision and preview lifecycle | ReviewSession | ACK, stale/conflict/expiry, duplicate, wrong revision, alias isolation |
| R4-F06: runtime local SIL | LabCli + lab/server.py | 6 HTTP tests including actual JVM result and error cases |
| R4-F07: stale UI suppression | lab/app.js | code inspection; optional browser test provided; execution blocked by environment |
| R4-F08: repeatable stress grid | RobustChecks | 1,212 fixed cases; 20,000 seeded synthetic cases with arithmetic and ordering invariants |
| R4-N01: bounded local inputs and no persistence | server.py | allowlisted routes/host, malformed input and cache headers |
| R4-N02: version and source provenance | baseline SHA, Git patch | verify exact core dependency bytes, preserve historical source |
| R4-N03: automated verification | .github/workflows/chargeguardian-r4.yml | workflow supplied; remote run not yet verified |
| R4-N04: real vehicle/Android/Pleos | outside r4 | NOT TESTED; native and actual integrations unchanged |

Host check groups, HTTP tests and generated cases are different units; do not sum them into a field success rate. Existing baseline test groups are regression evidence, not new independent tests. Random cases vary scenario events, SoC, capacity, efficiency, reserve and stress policy over fixed mock topology; they are not 20,000 distinct routes. Local process overhead has not been benchmarked. The loopback server is a single-user research tool, not a hardened public API. Review ACK is local and simulated. No inference of functional safety, patent novelty or actual charging success.
