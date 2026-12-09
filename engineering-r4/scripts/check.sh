#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
TMP="$(mktemp -d)"; trap 'rm -rf "$TMP"' EXIT
BASE=mobile-android-v1.0/core/src
kotlinc "$BASE"/main/kotlin/com/chargeguardian/core/*.kt "$BASE"/test/kotlin/com/chargeguardian/core/*.kt engineering-r4/src/*.kt engineering-r4/tests/*.kt -include-runtime -d "$TMP/checks.jar"
for class in EngineChecksKt MobileChecksKt RobustChecks IntegrationChecks; do java -cp "$TMP/checks.jar" "com.chargeguardian.core.$class"; done
python3 engineering-r4/tests/test_lab.py "$TMP/checks.jar"
if [ "${CG_BROWSER_TEST:-0}" = 1 ]; then python3 engineering-r4/tests/browser_check.py "$TMP/checks.jar"; fi
