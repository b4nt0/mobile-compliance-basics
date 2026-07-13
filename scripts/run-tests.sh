#!/usr/bin/env bash

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=lib/common.sh
source "${SCRIPT_DIR}/lib/common.sh"
set -euo pipefail

cd "${REPO_ROOT}/android"
./gradlew :sdk:testDebugUnitTest --no-daemon

cd "${REPO_ROOT}/ios/MobileComplianceBasics"
swift test --disable-swift-testing
