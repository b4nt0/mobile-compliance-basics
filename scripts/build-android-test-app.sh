#!/usr/bin/env bash

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=lib/common.sh
source "${SCRIPT_DIR}/lib/common.sh"
set -euo pipefail

ANDROID_DIR="${REPO_ROOT}/android"
APK_DIR="${ANDROID_DIR}/test-app/build/outputs/apk/debug"

cd "${ANDROID_DIR}"
./gradlew :test-app:assembleDebug --no-daemon

APK="${APK_DIR}/test-app-debug.apk"
if [[ ! -f "${APK}" ]]; then
  echo "APK not found at ${APK}" >&2
  exit 1
fi

echo "Android test app APK: ${APK}"
