import XCTest
@testable import MobileComplianceBasics

final class FakeVpnProbe: VpnProbe {
    let outcome: VpnProbeOutcome

    init(outcome: VpnProbeOutcome) {
        self.outcome = outcome
    }

    func probe() -> VpnProbeOutcome {
        outcome
    }
}

final class VpnCheckerTests: XCTestCase {
    func testReturnsCompliantWhenNoVpn() {
        XCTAssertEqual(VpnChecker.check(probe: FakeVpnProbe(outcome: .noVpn)), MCBResult.compliant)
    }

    func testReturnsNonCompliantWhenVpnActive() {
        XCTAssertEqual(VpnChecker.check(probe: FakeVpnProbe(outcome: .vpnActive)), MCBResult.nonCompliant)
    }

    func testReturnsUndefinedOnProbeError() {
        XCTAssertEqual(VpnChecker.check(probe: FakeVpnProbe(outcome: .error)), MCBResult.undefined)
    }
}
