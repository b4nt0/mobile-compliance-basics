# Active call detection

## API

All functions are on the SDK singleton:

- Android: `MobileComplianceBasics`
- iOS: `MobileComplianceBasics.shared`

### `checkActiveCall()`

Runs a one-time synchronous active call compliance check.

**Returns:** `Int`

| Value | Constant | Meaning |
|------:|----------|---------|
| `0` | `MCB_COMPLIANT` | No active call detected |
| `-1` | `MCB_NON_COMPLIANT` | Active call detected |
| `1` | `MCB_UNDEFINED` | Probe error or SDK not initialized (Android) |

### `startActiveCallCheck(callback, intervalMs)`

Starts continuous active call checking until `stopActiveCallCheck()` is called.

- **callback:** receives the same integer codes as `checkActiveCall()`
- **intervalMs:** polling interval in milliseconds (default `1000`)
- If an active call check is already running, calling `startActiveCallCheck` again is a no-op

### `stopActiveCallCheck()`

Stops the continuous active call check.

## Android setup

Call once during application startup:

```kotlin
MobileComplianceBasics.init(applicationContext)
```

Request `READ_PHONE_STATE` at runtime before calling active call checks for reliable results:

```kotlin
if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE)
    != PackageManager.PERMISSION_GRANTED
) {
    ActivityCompat.requestPermissions(activity, arrayOf(Manifest.permission.READ_PHONE_STATE), requestCode)
}
```

Without this permission, the SDK falls back to `TelephonyManager.getCallState()`, which may return
`MCB_UNDEFINED` on modern Android versions.

## Example

```kotlin
val result = MobileComplianceBasics.checkActiveCall()
when (result) {
    MCBResult.MCB_COMPLIANT -> { /* no call */ }
    MCBResult.MCB_NON_COMPLIANT -> { /* call active */ }
    MCBResult.MCB_UNDEFINED -> { /* error */ }
}
```

```swift
let result = MobileComplianceBasics.shared.checkActiveCall()
switch result {
case MCBResult.compliant: break
case MCBResult.nonCompliant: break
default: break
}
```
