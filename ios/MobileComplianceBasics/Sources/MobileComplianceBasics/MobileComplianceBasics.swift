import Foundation

public final class MobileComplianceBasics {
    public static let shared = MobileComplianceBasics()

    private static let vpnCheckId = ContinuousCheckId(rawValue: "vpn")

    private var vpnProbe: VpnProbe?
    private let defaultScheduler = ContinuousCheckScheduler()
    internal var continuousSchedulerOverride: ContinuousCheckScheduler?
    private var vpnContinuousCheck: (() -> Int)!

    private var continuousScheduler: ContinuousCheckScheduler {
        continuousSchedulerOverride ?? defaultScheduler
    }

    private init() {
        vpnProbe = IOSNetworkVpnProbe()
        vpnContinuousCheck = { [unowned self] in self.checkVpn() }
    }

    internal init(vpnProbe: VpnProbe, scheduler: ContinuousCheckScheduler? = nil) {
        self.vpnProbe = vpnProbe
        self.continuousSchedulerOverride = scheduler
        vpnContinuousCheck = { [unowned self] in self.checkVpn() }
    }

    public func checkVpn() -> Int {
        guard let vpnProbe else {
            return MCBResult.undefined
        }
        return VpnChecker.check(probe: vpnProbe)
    }

    public func startVpnCheck(callback: @escaping (Int) -> Void, intervalMs: Int = 1000) {
        continuousScheduler.start(
            id: Self.vpnCheckId,
            check: vpnContinuousCheck,
            callback: callback,
            intervalMs: intervalMs
        )
    }

    public func stopVpnCheck() {
        continuousScheduler.stop(id: Self.vpnCheckId)
    }

    internal func isVpnCheckRunning() -> Bool {
        continuousScheduler.isRunning(id: Self.vpnCheckId)
    }

    internal func resetForTesting() {
        continuousScheduler.stopAll()
        defaultScheduler.stopAll()
        continuousSchedulerOverride = nil
        vpnProbe = IOSNetworkVpnProbe()
    }

    internal func setVpnProbeForTesting(_ probe: VpnProbe) {
        vpnProbe = probe
    }
}
