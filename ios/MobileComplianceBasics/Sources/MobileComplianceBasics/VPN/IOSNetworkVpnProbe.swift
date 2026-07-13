import Foundation
import Network

public final class IOSNetworkVpnProbe: VpnProbe {
    private let interfaceScanner: () -> Bool
    private let pathUsesVpn: () -> Bool?

    public init() {
        self.interfaceScanner = IOSNetworkVpnProbe.scanVpnInterfaces
        self.pathUsesVpn = IOSNetworkVpnProbe.checkPathForVpn
    }

    init(
        interfaceScanner: @escaping () -> Bool,
        pathUsesVpn: @escaping () -> Bool?
    ) {
        self.interfaceScanner = interfaceScanner
        self.pathUsesVpn = pathUsesVpn
    }

    public func probe() -> VpnProbeOutcome {
        if let pathResult = pathUsesVpn() {
            return pathResult ? .vpnActive : .noVpn
        }

        if interfaceScanner() {
            return .vpnActive
        }

        return .noVpn
    }

    static func scanVpnInterfaces() -> Bool {
        var addresses: UnsafeMutablePointer<ifaddrs>?
        guard getifaddrs(&addresses) == 0, let firstAddress = addresses else {
            return false
        }
        defer { freeifaddrs(addresses) }

        var pointer: UnsafeMutablePointer<ifaddrs>? = firstAddress
        while let current = pointer {
            let name = String(cString: current.pointee.ifa_name)
            if isVpnInterfaceName(name), isInterfaceUp(current.pointee) {
                return true
            }
            pointer = current.pointee.ifa_next
        }
        return false
    }

    static func checkPathForVpn() -> Bool? {
        let semaphore = DispatchSemaphore(value: 0)
        let monitor = NWPathMonitor()
        var result: Bool?

        monitor.pathUpdateHandler = { path in
            if path.status == .unsatisfied {
                result = false
            } else {
                result = path.availableInterfaces.contains { interface in
                    isVpnInterfaceName(interface.name)
                }
            }
            semaphore.signal()
        }

        let queue = DispatchQueue(label: "mcb.vpn.path.monitor")
        monitor.start(queue: queue)
        _ = semaphore.wait(timeout: .now() + 1.0)
        monitor.cancel()
        return result
    }

    static func isVpnInterfaceName(_ name: String) -> Bool {
        let lowered = name.lowercased()
        if lowered.hasPrefix("utun") {
            return lowered != "utun0"
        }
        return lowered.hasPrefix("ppp")
            || lowered.hasPrefix("ipsec")
            || lowered.hasPrefix("tap")
    }

    private static func isInterfaceUp(_ interface: ifaddrs) -> Bool {
        let flags = Int32(interface.ifa_flags)
        return (flags & IFF_UP) != 0 && (flags & IFF_RUNNING) != 0
    }
}

#if DEBUG
extension IOSNetworkVpnProbe {
    static func evaluatePathInterfaces(_ interfaces: [NWInterface]) -> Bool {
        interfaces.contains { isVpnInterfaceName($0.name) }
    }
}
#endif
