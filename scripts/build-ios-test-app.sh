#!/usr/bin/env bash

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=lib/common.sh
source "${SCRIPT_DIR}/lib/common.sh"
set -euo pipefail

TEST_APP_DIR="${REPO_ROOT}/ios/TestApp"
DERIVED_DATA="${TEST_APP_DIR}/build"
PROJECT="${TEST_APP_DIR}/MCBTestApp.xcodeproj"
SCHEME="TestApp"
SDK="${MCB_IOS_TEST_APP_SDK:-iphonesimulator}"

xcodebuild \
  -project "${PROJECT}" \
  -scheme "${SCHEME}" \
  -sdk "${SDK}" \
  -configuration Debug \
  -derivedDataPath "${DERIVED_DATA}" \
  build

APP_SUFFIX="iphonesimulator"
if [[ "${SDK}" == iphoneos* ]]; then
  APP_SUFFIX="iphoneos"
fi

APP="${DERIVED_DATA}/Build/Products/Debug-${APP_SUFFIX}/TestApp.app"
if [[ ! -d "${APP}" ]]; then
  echo "Test app bundle not found at ${APP}" >&2
  exit 1
fi

echo "iOS test app: ${APP}"
