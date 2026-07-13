import Foundation

public final class MobileComplianceBasics {
    public static let shared = MobileComplianceBasics()

    private static let vpnCheckId = ContinuousCheckId(rawValue: "vpn")
    private static let activeCallCheckId = ContinuousCheckId(rawValue: "activeCall")

    private var vpnProbe: VpnProbe?
    private var activeCallProbe: ActiveCallProbe?
    private let defaultScheduler = ContinuousCheckScheduler()
    internal var continuousSchedulerOverride: ContinuousCheckScheduler?
    private var vpnContinuousCheck: (() -> Int)!
    private var activeCallContinuousCheck: (() -> Int)!

    private var continuousScheduler: ContinuousCheckScheduler {
        continuousSchedulerOverride ?? defaultScheduler
    }

    private init() {
        vpnProbe = IOSNetworkVpnProbe()
        activeCallProbe = IOSActiveCallProbe()
        vpnContinuousCheck = { [unowned self] in self.checkVpn() }
        activeCallContinuousCheck = { [unowned self] in self.checkActiveCall() }
    }

    internal init(
        vpnProbe: VpnProbe,
        activeCallProbe: ActiveCallProbe = IOSActiveCallProbe(),
        scheduler: ContinuousCheckScheduler? = nil
    ) {
        self.vpnProbe = vpnProbe
        self.activeCallProbe = activeCallProbe
        self.continuousSchedulerOverride = scheduler
        vpnContinuousCheck = { [unowned self] in self.checkVpn() }
        activeCallContinuousCheck = { [unowned self] in self.checkActiveCall() }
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

    public func checkActiveCall() -> Int {
        guard let activeCallProbe else {
            return MCBResult.undefined
        }
        return ActiveCallChecker.check(probe: activeCallProbe)
    }

    public func startActiveCallCheck(callback: @escaping (Int) -> Void, intervalMs: Int = 1000) {
        continuousScheduler.start(
            id: Self.activeCallCheckId,
            check: activeCallContinuousCheck,
            callback: callback,
            intervalMs: intervalMs
        )
    }

    public func stopActiveCallCheck() {
        continuousScheduler.stop(id: Self.activeCallCheckId)
    }

    internal func isActiveCallCheckRunning() -> Bool {
        continuousScheduler.isRunning(id: Self.activeCallCheckId)
    }

    internal func resetForTesting() {
        continuousScheduler.stopAll()
        defaultScheduler.stopAll()
        continuousSchedulerOverride = nil
        vpnProbe = IOSNetworkVpnProbe()
        activeCallProbe = IOSActiveCallProbe()
    }

    internal func setVpnProbeForTesting(_ probe: VpnProbe) {
        vpnProbe = probe
    }

    internal func setActiveCallProbeForTesting(_ probe: ActiveCallProbe) {
        activeCallProbe = probe
    }
}
