# VPN detection

The SDK implements VPN detection as a wrapper around the system API on Android
and iOS.

VPN detection is available in 
[synchronous one-time and continuous](./architecture.md) forms.

## Active VPN definition

"Active VPN" means presence of a network that is using VPN transport. In that 
sense, the SDK makes no distinction between commercial or corporate VPNs, 
always-on and on-demand VPNs.
