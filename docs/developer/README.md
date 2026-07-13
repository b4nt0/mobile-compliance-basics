# Mobile compliance basics SDK developer documentation

This directory contains documentation for the developers of this SDK:

- Setting up the development environment
- Running tests
- Contributing

## Machine-local environment

Build scripts under [`scripts/`](../scripts/) source an optional, **gitignored**
file at [`scripts/local.env.sh`](../scripts/local.env.sh). Use this for
workstation-specific setup such as SDKMAN Java selection or `ANDROID_HOME`.

1. Copy [`scripts/local.env.example`](../scripts/local.env.example) to
   `scripts/local.env.sh`
2. Uncomment and adjust the settings you need
3. Run build scripts normally — they load `scripts/lib/common.sh`, which
   sources your local file when present

## Requirements

| Tool | Version |
|------|---------|
| Java | 17+ (Android Gradle) |
| Android SDK | API 24+ |
| Xcode | iOS 14+ SDK |
| Swift | 5.9+ |

## Building

```bash
scripts/build-all.sh              # Android AAR + iOS dylib, tests, coverage gates
scripts/run-tests.sh              # Tests only
scripts/build-android.sh          # SDK AAR + tests + coverage
scripts/build-ios.sh              # SDK dylib + tests + coverage
scripts/build-android-test-app.sh # Android test app APK
scripts/build-ios-test-app.sh     # iOS test app (.app bundle)
```

Coverage threshold defaults to **95%** (`MCB_COVERAGE_THRESHOLD` to override).

## Manual tests

- [VPN detection](manual-tests/vpn-detection.md)

## Project layout

```text
android/          # Kotlin SDK + test app
ios/              # Swift package + test app
scripts/          # Build and test scripts
docs/specs/       # Implementation specifications
docs/user/        # Integrator documentation
```
