# Mobile acceptance checklist

Host result is not Android or production verification. Run the following after Gradle sync and APK build.

| ID | Device acceptance case | Expected outcome |
|---|---|---|
| M01 | Install and launch on Android 17 | App opens without automotive feature requirement |
| M02 | Enter 32, 60, 5, 10, 1 and CCS1 | Synthetic A arrival 26%, B fallback 22% |
| M03 | Enter malformed, empty or out-of-range numbers | No synthetic proposal; input validation shown |
| M04 | Change connector to AC1 | Synthetic fixture C, not CCS candidates |
| M05 | Offline and missing-vehicle events | No synthetic recommendation |
| M06 | Rotate screen and resize | Inputs remain; keyboard and system bars do not hide content |
| M07 | Airplane mode and tap directory query | Error displayed; no synthetic rows presented as live results |
| M08 | Query selected public region on network | Directory and separate weather results or explicit error; timestamps and attribution visible |
| M09 | Switch region during request | Old results do not replace new region's state |
| M10 | Select connector-only filter | Only exact positive tag metadata displayed; unknowns never promoted |
| M11 | Query returns empty list | No claim that physical chargers do not exist |
| M12 | Launch official map / OSM detail | External browser opens or readable error appears |
| M13 | Theme and enlarged font | Dark, White, Contrast; scroll without clipping |
| M14 | Inspect network logs in controlled test | Only public preset coordinates and requested fields; no battery/profile payload |
| M15 | Observe Android 17 permission prompts | No GPS or vehicle permissions requested by this app |
| M16 | Kill and restart app | No automatic network query on restart |

All device tests remain pending. No claim of production readiness or certified safety.


## r5 integration acceptance (pending device test)

- Open full repository project with shared source directory; Gradle core checks, lint and debug APK build must pass.
- Default 32% / 60 kWh / 5 km/kWh / 10% reserve / multiplier 1 / 20% stress / 10 min wait / 1.5 kW: compare default CLI result with Android result (primary stressed 24.8%).
- Validate every input field, all twelve events, strict/relaxed fallback, blocked and degraded cases, and reset after changing a field or leaving the simulation tab.
- Preview only proposed candidates; acknowledge once within 30 seconds. After expiry and after backgrounding, no outdated preview may be accepted. Confirm no real vehicle action.
- Verify Dark, White and Contrast, touch targets, portrait scrolling, screen reader announcements, and read-only online directory independence.
