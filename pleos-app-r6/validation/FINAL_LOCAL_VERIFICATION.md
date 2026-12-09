# ChargeGuardian R6 — final local verification

Date: 2026-12-09T19:47:44+09:00

| Check | Result | Evidence |
|---|---|---|
| Source integrity | PASS | Original R6 worktree, package and shared-source hashes verified; no existing remote R6 branch |
| Host and Chromium | PASS | 103 Kotlin groups; 8 HTTP tests; 20,000 synthetic stress cases; 4,848 fixture parity; Chromium acceptance passed |
| Mobile R5 build | PASS | Core check, lintDebug, assembleDebug and debug signature verified |
| Pleos Lab R6 build | PASS | Core check, lintDebug, assembleDebug and debug signature verified |
| Bounded SIL repetition | PASS | 120 sequential + 60 burst requests; 30 burst success, 30 expected busy responses; recovery PASS; p50/p95/p99 72.73/83.06/89.83 ms; measured 10.14 s |
| Generic Android emulator boot | PASS | ChargeGuardian_R5_API37_ARM64; generic Android API 37; arm64-v8a |
| Mobile-R5 initial launch | PASS | Installed, Activity start returned OK, process observed, screenshot and initial memory recorded |
| Mobile-R5 UI parity | PASS | Default synthetic stressed result 24.8% and fallback B observed in UI |
| Mobile-R5 local ACK | PASS | Local ACK text observed |
| Mobile-R5 expiry | PASS | Expired/invalidated state observed after review TTL |
| Mobile-R5 process check | PASS | Process remained alive; no FATAL EXCEPTION in observed process log (not exhaustive crash history) |
| Pleos-Lab-R6 initial launch | PASS | Installed, Activity start returned OK, process observed, screenshot and initial memory recorded |
| Pleos-Lab-R6 UI parity | PASS | Default synthetic stressed result 24.8% and fallback B observed in UI |
| Pleos-Lab-R6 local ACK | PASS | Local ACK text observed |
| Pleos-Lab-R6 expiry | PASS | Expired/invalidated state observed after review TTL |
| Pleos-Lab-R6 background relock | PASS | R6 lock restored after Home and relaunch |
| Pleos-Lab-R6 process check | PASS | Process remained alive; no FATAL EXCEPTION in observed process log (not exhaustive crash history) |
| Official Pleos environment | NOT TESTED | Official emulator, SDK, category approval and platform compatibility require separate authorized environment |
| Full manual UI / long-duration soak | NOT TESTED | Only bounded automated cases; not exhaustive UI, accessibility or leak testing |

## Scope
Offline synthetic research only. No official Pleos SDK or vehicle connection, navigation dispatch, real driving or actual charger availability testing.
Generic Android emulator tests are not Pleos compatibility certification.
Debug APKs only; bounded repeat testing is not a long-duration soak or memory-leak certification.
UI automation errors are unverified results, not evidence of an application defect unless independently reproduced.

## Debug artifacts

- Mobile-R5-debug.apk: SHA-256 `605a3ca754d1d69bfa5af483c3b5f2ae7b89c4674d9a043eee3fb0eb31f95329`
- Pleos-Lab-R6-debug.apk: SHA-256 `4c5cb8b249430667aaa9ec6070deb44db9bb98fb255c81d7fe4f49150c457cd6`
