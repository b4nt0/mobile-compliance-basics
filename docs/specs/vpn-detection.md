# VPN detection

The SDK implements VPN detection as a wrapper around the system API on Android
and iOS.

VPN detection is available in 
[synchronous one-time and continuous](./architecture.md) forms.

## Active VPN definition

"Active VPN" means presence of a network that is using VPN transport. In that 
sense, the SDK makes no distinction between commercial or corporate VPNs, 
always-on and on-demand VPNs.

## Platform implementation

### Android

Uses `ConnectivityManager` and `NetworkCapabilities.hasTransport(TRANSPORT_VPN)` on the active network.

### iOS

iOS has no single public API that reports whether any VPN is active. The SDK therefore combines:

1. **Primary:** `NWPathMonitor` — inspects whether the active path uses VPN-style interfaces
2. **Supplementary:** `getifaddrs` — scans for active `utun` (except `utun0`), `ppp`, `ipsec`, and `tap` interfaces

If the path monitor returns a definitive result, it takes precedence. Otherwise the interface scan is used as a fallback.
