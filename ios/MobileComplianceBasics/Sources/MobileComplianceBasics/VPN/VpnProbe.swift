import Foundation

public enum VpnProbeOutcome {
    case vpnActive
    case noVpn
    case error
}

public protocol VpnProbe {
    func probe() -> VpnProbeOutcome
}
