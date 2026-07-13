import XCTest
@testable import MobileComplianceBasics

final class IOSNetworkVpnProbeTests: XCTestCase {
    func testDetectsVpnFromPathMonitor() {
        let probe = IOSNetworkVpnProbe(
            interfaceScanner: { false },
            pathUsesVpn: { true }
        )
        XCTAssertEqual(probe.probe(), .vpnActive)
    }

    func testDetectsNoVpnFromPathMonitor() {
        let probe = IOSNetworkVpnProbe(
            interfaceScanner: { true },
            pathUsesVpn: { false }
        )
        XCTAssertEqual(probe.probe(), .noVpn)
    }

    func testFallsBackToInterfaceScanner() {
        let probe = IOSNetworkVpnProbe(
            interfaceScanner: { true },
            pathUsesVpn: { nil }
        )
        XCTAssertEqual(probe.probe(), .vpnActive)
    }

    func testReturnsNoVpnWhenBothSignalsAbsent() {
        let probe = IOSNetworkVpnProbe(
            interfaceScanner: { false },
            pathUsesVpn: { nil }
        )
        XCTAssertEqual(probe.probe(), .noVpn)
    }

    func testVpnInterfaceNameDetection() {
        XCTAssertTrue(IOSNetworkVpnProbe.isVpnInterfaceName("utun1"))
        XCTAssertFalse(IOSNetworkVpnProbe.isVpnInterfaceName("utun0"))
        XCTAssertTrue(IOSNetworkVpnProbe.isVpnInterfaceName("ppp0"))
        XCTAssertFalse(IOSNetworkVpnProbe.isVpnInterfaceName("en0"))
    }
}
