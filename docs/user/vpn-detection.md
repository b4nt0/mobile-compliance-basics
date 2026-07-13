# VPN detection

## API

All functions are on the SDK singleton:

- Android: `MobileComplianceBasics`
- iOS: `MobileComplianceBasics.shared`

### `checkVpn()`

Runs a one-time synchronous VPN compliance check.

**Returns:** `Int`

| Value | Constant | Meaning |
|------:|----------|---------|
| `0` | `MCB_COMPLIANT` | No active VPN transport detected |
| `-1` | `MCB_NON_COMPLIANT` | Active VPN transport detected |
| `1` | `MCB_UNDEFINED` | Probe error or SDK not initialized (Android) |

### `startVpnCheck(callback, intervalMs)`

Starts continuous VPN checking until `stopVpnCheck()` is called.

- **callback:** receives the same integer codes as `checkVpn()`
- **intervalMs:** polling interval in milliseconds (default `1000`)
- If a VPN check is already running, calling `startVpnCheck` again is a no-op

### `stopVpnCheck()`

Stops the continuous VPN check.

## Android setup

Call once during application startup:

```kotlin
MobileComplianceBasics.init(applicationContext)
```

## Example

```kotlin
val result = MobileComplianceBasics.checkVpn()
when (result) {
    MCBResult.MCB_COMPLIANT -> { /* no VPN */ }
    MCBResult.MCB_NON_COMPLIANT -> { /* VPN active */ }
    MCBResult.MCB_UNDEFINED -> { /* error */ }
}
```

```swift
let result = MobileComplianceBasics.shared.checkVpn()
switch result {
case MCBResult.compliant: break
case MCBResult.nonCompliant: break
default: break
}
```
