import Foundation

enum VpnChecker {
    static func check(probe: VpnProbe) -> Int {
        switch probe.probe() {
        case .vpnActive:
            return MCBResult.nonCompliant
        case .noVpn:
            return MCBResult.compliant
        case .error:
            return MCBResult.undefined
        }
    }
}
