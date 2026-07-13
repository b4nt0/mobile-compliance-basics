# Manual test: Active call detection

## Prerequisites

- Built test app for the target platform (see [installation](../../user/installation.md))
- A phone or second device to place or receive a test call
- On Android: grant `READ_PHONE_STATE` when prompted by the test app

## Android

1. Install and launch **MCB Test App**
2. Grant **READ_PHONE_STATE** if prompted
3. With no active call, tap **Active Call Check (One-time)**
   - Expect green text: *Compliant (no call)*
4. Place or receive a call, tap **Active Call Check (One-time)** again
   - Expect red text: *Non-compliant (call active)*
5. End the call, tap **Active Call Check (One-time)** again
   - Expect green text: *Compliant (no call)*
6. Tap **Active Call Check (Continuous)**
   - Button highlights; banner appears at top with live results
7. Tap **Active Call Check (Continuous)** again
   - Banner hides; highlight clears
8. Error path: deny `READ_PHONE_STATE`, tap one-time check
   - Expect grey text: *Undefined* (on API 29+)

## iOS

Repeat the same steps on the iOS test app (`ios/TestApp`).

## Expected result mapping

| UI color | Code | Call state |
|----------|------|------------|
| Green | `0` | No active call |
| Red | `-1` | Active call |
| Grey | `1` | Error / unknown |

## Notes

- iOS uses `CXCallObserver` from CallKit; VoIP apps that do not integrate with CallKit may not be detected.
- Android uses `TelecomManager.isInCall()` when permission is granted, with a `TelephonyManager` fallback otherwise.
- Starting a continuous VPN check stops an active-call continuous check and vice versa (single continuous check per SDK scheduler).
