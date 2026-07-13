#!/usr/bin/env bash

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=lib/common.sh
source "${SCRIPT_DIR}/lib/common.sh"
set -euo pipefail

ANDROID_DIR="${REPO_ROOT}/android"
COVERAGE_THRESHOLD="${MCB_COVERAGE_THRESHOLD:-95}"

cd "${ANDROID_DIR}"
./gradlew :sdk:testDebugUnitTest :sdk:jacocoTestReport :sdk:assembleRelease :test-app:assembleDebug --no-daemon

python3 - <<PY
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

report = next(Path("${ANDROID_DIR}/sdk/build/reports").rglob("jacocoTestReport.xml"))
for counter in ET.parse(report).getroot().findall("counter"):
    if counter.attrib.get("type") == "LINE":
        missed = int(counter.attrib["missed"])
        covered = int(counter.attrib["covered"])
        total = missed + covered
        pct = (covered / total * 100) if total else 0
        print(f"Android SDK line coverage: {pct:.1f}% ({covered}/{total})")
        if pct < ${COVERAGE_THRESHOLD}:
            print(f"Coverage below threshold (${COVERAGE_THRESHOLD}%)", file=sys.stderr)
            sys.exit(1)
PY

echo "Android AAR: ${ANDROID_DIR}/sdk/build/outputs/aar/sdk-release.aar"
