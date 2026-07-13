# Installation

## Android (AAR)

1. Build or obtain `sdk-release.aar` from `android/sdk/build/outputs/aar/`
2. Copy the AAR into your app's `libs/` directory
3. Add to your app `build.gradle.kts`:

```kotlin
dependencies {
    implementation(files("libs/sdk-release.aar"))
    implementation("androidx.core:core-ktx:1.15.0")
}
```

4. Initialize the SDK in `Application.onCreate()`:

```kotlin
MobileComplianceBasics.init(this)
```

For active call detection, also request `READ_PHONE_STATE` at runtime before invoking
`checkActiveCall()` or `startActiveCallCheck()`. See [active call detection](active-call-detection.md).

**Requirements:** `minSdk 24`, Java 17 toolchain for building.

## iOS (DYLIB)

1. Build the release dylib:

```bash
scripts/build-ios.sh
```

Artifact: `ios/MobileComplianceBasics/.build/arm64-apple-macosx/release/libMobileComplianceBasics.dylib`

2. Add the Swift package to your Xcode project:

- File → Add Package Dependencies → Add Local…
- Select `ios/MobileComplianceBasics`

Or link the built dylib directly and embed/sign it in your app target.

3. Import and use:

```swift
import MobileComplianceBasics

let result = MobileComplianceBasics.shared.checkVpn()
```

**Requirements:** iOS 14.0+

## Test applications

| Platform | Location | How to run |
|----------|----------|------------|
| Android | `android/test-app` | Open in Android Studio or `./gradlew :test-app:installDebug` |
| iOS | `ios/TestApp/MCBTestApp.xcodeproj` | Open in Xcode, select a simulator, Run |

Both apps exercise the real SDK (not mocks) and expose VPN and active call one-time and continuous checks.

Build the test apps from the repository root:

```bash
scripts/build-android-test-app.sh
scripts/build-ios-test-app.sh
```

For a physical iOS device build, set `MCB_IOS_TEST_APP_SDK=iphoneos` before running the iOS script.
