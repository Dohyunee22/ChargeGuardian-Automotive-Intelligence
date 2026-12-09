# Runtime SIL Browser Verification

Date: 2026-12-09
Source: e7ce7f00f8a48d6bc49405d1128124114d34ab3d

## Environment

- macOS Apple Silicon
- OpenJDK 21
- Kotlin JVM 2.5.0
- Playwright 1.65.3
- Chromium 159.0.8154.6

## Results

- Kotlin core: 60 groups PASS
- Mobile input: 13 groups PASS
- Robust engine: 16 groups PASS
- Shared integration: 5 groups PASS
- HTTP integration: 8 tests PASS
- Synthetic stress: 20,000 cases PASS
- Shared input matrix: 4,848 cases PASS
- Actual Kotlin browser request: PASS
- ACK: PASS
- Input invalidation: PASS
- Expiry: PASS
- Outage: PASS
- Theme: PASS
- Mobile viewport: PASS
- No page errors during tested sequence

## Limitations

Headless Chromium on macOS.
Not exhaustive cross-browser validation.
Android runtime and real vehicle validation remain pending.
