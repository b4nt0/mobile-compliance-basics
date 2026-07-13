import XCTest
@testable import MobileComplianceBasics

final class IOSNetworkVpnProbeIntegrationTests: XCTestCase {
    func testScanVpnInterfacesExecutes() {
        _ = IOSNetworkVpnProbe.scanVpnInterfaces()
    }

    func testCheckPathForVpnExecutes() {
        _ = IOSNetworkVpnProbe.checkPathForVpn()
    }

    func testPublicProbeInitializer() {
        let probe = IOSNetworkVpnProbe()
        _ = probe.probe()
    }
}
