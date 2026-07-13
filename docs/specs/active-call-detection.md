# Active call detection

The SDK implements active call detection as a wrapper around the system telephony API on Android
and iOS.

Active call detection is available in 
[synchronous one-time and continuous](./architecture.md) forms.

## Purpose

In many fraud schemes, an attacker calls the victim on the phone and 
instructs them on navigating the application to make the victim disclose 
confidential information or grant access to their digital assets.

Active call detection helps applications prevent access to critical screens
and actions during a call.

## Active call definition

Active call means an active voice conversation on the phone or another telephony
application.

For implementation purposes, a call is considered active when it has not ended —
including ringing, dialing, connected, and on-hold states.

## Platform implementation

### Android

Uses a two-tier strategy:

1. **Primary:** `TelecomManager.isInCall()` when `READ_PHONE_STATE` is granted. Covers
   cellular calls and most VoIP apps integrated with the Android Telecom framework.
2. **Fallback:** `TelephonyManager.getCallState()` when permission is not granted
   (best-effort). `CALL_STATE_RINGING` and `CALL_STATE_OFFHOOK` map to an active call;
   `CALL_STATE_IDLE` maps to no call. On API 29+ this path typically still requires
   `READ_PHONE_STATE` and returns an undefined result when access is denied.

The SDK declares `READ_PHONE_STATE` in its manifest; the host application must request
the permission at runtime for reliable detection.

### iOS

Uses `CXCallObserver` from CallKit. A call is active when any observed `CXCall` has
`hasEnded == false`. This covers cellular calls and VoIP apps that integrate with CallKit.

No special entitlement or Info.plist key is required for passive call-state observation.

## Limitations

- **Permission-dependent (Android):** Without `READ_PHONE_STATE`, detection is unreliable
  and may return an undefined result.
- **VoIP coverage:** Apps that do not integrate with CallKit (iOS) or the Telecom framework
  (Android) may not be detected.
- **Devices without telephony:** Tablets and other devices without cellular hardware may
  only detect VoIP calls that use the platform telephony integration.
