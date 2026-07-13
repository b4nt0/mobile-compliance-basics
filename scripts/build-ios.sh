#!/usr/bin/env bash

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=lib/common.sh
source "${SCRIPT_DIR}/lib/common.sh"
set -euo pipefail

IOS_SDK_DIR="${REPO_ROOT}/ios/MobileComplianceBasics"
COVERAGE_THRESHOLD="${MCB_COVERAGE_THRESHOLD:-95}"

cd "${IOS_SDK_DIR}"

swift test --enable-code-coverage 2>&1

PROFDATA="${IOS_SDK_DIR}/.build/arm64-apple-macosx/debug/codecov/default.profdata"
DYLIB="${IOS_SDK_DIR}/.build/arm64-apple-macosx/debug/libMobileComplianceBasics.dylib"

if [[ ! -f "${PROFDATA}" ]]; then
  echo "Coverage profile not found at ${PROFDATA}" >&2
  exit 1
fi

REPORT=$(xcrun llvm-cov report "${DYLIB}" -instr-profile="${PROFDATA}")
echo "${REPORT}"

PCT=$(python3 - <<PY
import re, sys
report = sys.stdin.read()
for line in report.splitlines():
    if line.startswith("TOTAL"):
        parts = line.split()
        for token in reversed(parts):
            if token.endswith("%"):
                print(token.replace("%", ""))
                break
PY
<<< "${REPORT}")
if [[ -n "${PCT}" ]]; then
  echo "iOS SDK line coverage: ${PCT}%"
  python3 - <<PY
import sys
pct = float("${PCT}")
threshold = float("${COVERAGE_THRESHOLD}")
if pct < threshold:
    print(f"Coverage below threshold ({threshold}%)", file=sys.stderr)
    sys.exit(1)
PY
fi

swift build -c release
RELEASE_DYLIB="${IOS_SDK_DIR}/.build/arm64-apple-macosx/release/libMobileComplianceBasics.dylib"
echo "iOS dylib: ${RELEASE_DYLIB}"
