# Manual test: VPN detection

## Prerequisites

- Built test app for the target platform (see [installation](../../user/installation.md))
- Ability to enable/disable a system or commercial VPN on the device

## Android

1. Install and launch **MCB Test App**
2. With VPN **disabled**, tap **VPN Check (One-time)**
   - Expect green text: *Compliant (no VPN)*
3. Enable a VPN, tap **VPN Check (One-time)** again
   - Expect red text: *Non-compliant (VPN active)*
4. Tap **VPN Check (Continuous)**
   - Button highlights; banner appears at top with live results
5. Tap **VPN Check (Continuous)** again
   - Banner hides; highlight clears
6. Optional error path: enable airplane mode, tap one-time check
   - Expect grey text: *Undefined*

## iOS

Repeat the same steps on the iOS test app (`ios/TestApp`).

## Expected result mapping

| UI color | Code | VPN state |
|----------|------|-----------|
| Green | `0` | No VPN |
| Red | `-1` | VPN active |
| Grey | `1` | Error / unknown |

## Notes

- iOS VPN detection uses `NWPathMonitor` plus active interface inspection (`utun`/`ppp`/`ipsec`) because iOS has no single public “is VPN on” API.
- Results may vary slightly by VPN vendor; document any discrepancies in an issue.
