#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
TMP="$(mktemp -d)"; trap 'rm -rf "$TMP"' EXIT
kotlinc mobile-android-v1.0/core/src/main/kotlin/com/chargeguardian/core/*.kt engineering-r4/src/*.kt -include-runtime -d "$TMP/lab.jar"
python3 engineering-r4/lab/server.py --jar "$TMP/lab.jar" --port "${1:-8765}"
