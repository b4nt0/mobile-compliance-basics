# Mobile compliance basics SDK user documentation

Documentation for developers integrating the SDK:

- [Installation](installation.md)
- [VPN detection API](vpn-detection.md)
- [Active call detection API](active-call-detection.md)

## Quick start

**Android:** initialize once, then call `MobileComplianceBasics.checkVpn()` or `checkActiveCall()`.

**iOS:** import `MobileComplianceBasics`, use `MobileComplianceBasics.shared.checkVpn()` or `checkActiveCall()`.

See [installation](installation.md) for AAR/DYLIB setup.
