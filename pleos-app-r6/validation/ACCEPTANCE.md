# R6 acceptance matrix

| ID | Scope | Expected | Authoring status |
|---|---|---|---|
| H01 | Existing core/mobile/r4/integration | 94 groups pass | PASS |
| H02 | HTTP regressions | 8 tests pass | PASS |
| H03 | Bench state and input parity | 9 groups pass, 4,848 fixture cases | PASS |
| A01 | Gradle core check, lint, APK assembly | exit 0 | pending |
| A02 | APK signature / SHA-256 | valid debug signature | pending |
| A03 | Generic Android emulator | launch, no crash, initial lock | pending |
| A04 | Narrow and wide viewport | tab / two-column layout; no clipping | pending |
| A05 | Themes, font scaling | readable, labels and controls usable | pending |
| A06 | Normal fixture | 32% SoC, stress 24.8%, backup B in default model | pending |
| A07 | ACK and exact expiry | local only; 30s expiry; re-evaluate | pending |
| A08 | Input change and lock | clear prior result/token, no stale ACK | pending |
| A09 | Offline, missing data, no fallback | no preview for blocked/degraded | pending |
| A10 | App background / rotation | old session not retained | pending |
| P01 | Official Pleos emulator and platform restrictions | separate official environment validation | pending |

No real driving or real vehicle testing is authorized by these results. Synthetic cases are not real journeys. Host parity demonstrates common code behavior, not Android UI or independent prediction accuracy.
