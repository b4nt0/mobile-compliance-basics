import XCTest
@testable import MobileComplianceBasics

final class MobileComplianceBasicsTests: XCTestCase {
    override func tearDown() {
        MobileComplianceBasics.shared.resetForTesting()
        super.tearDown()
    }

    func testCheckVpnUsesInjectedProbe() {
        let sdk = MobileComplianceBasics(vpnProbe: FakeVpnProbe(outcome: .noVpn))
        XCTAssertEqual(sdk.checkVpn(), MCBResult.compliant)
    }

    func testStartAndStopVpnCheck() {
        let scheduler = ContinuousCheckScheduler(mainQueue: .main)
        let sdk = MobileComplianceBasics(
            vpnProbe: FakeVpnProbe(outcome: .vpnActive),
            scheduler: scheduler
        )
        let expectation = expectation(description: "callback")

        sdk.startVpnCheck(callback: { result in
            XCTAssertEqual(result, MCBResult.nonCompliant)
            expectation.fulfill()
        }, intervalMs: 100)

        waitForExpectations(timeout: 2.0)
        sdk.stopVpnCheck()
        XCTAssertFalse(sdk.isVpnCheckRunning())
    }

    func testUndefinedProbeReturnsUndefined() {
        let sdk = MobileComplianceBasics(vpnProbe: FakeVpnProbe(outcome: .error))
        XCTAssertEqual(sdk.checkVpn(), MCBResult.undefined)
    }

    func testCheckActiveCallUsesInjectedProbe() {
        let sdk = MobileComplianceBasics(
            vpnProbe: FakeVpnProbe(outcome: .noVpn),
            activeCallProbe: FakeActiveCallProbe(outcome: .noCall)
        )
        XCTAssertEqual(sdk.checkActiveCall(), MCBResult.compliant)
    }

    func testStartAndStopActiveCallCheck() {
        let scheduler = ContinuousCheckScheduler(mainQueue: .main)
        let sdk = MobileComplianceBasics(
            vpnProbe: FakeVpnProbe(outcome: .noVpn),
            activeCallProbe: FakeActiveCallProbe(outcome: .callActive),
            scheduler: scheduler
        )
        let expectation = expectation(description: "callback")

        sdk.startActiveCallCheck(callback: { result in
            XCTAssertEqual(result, MCBResult.nonCompliant)
            expectation.fulfill()
        }, intervalMs: 100)

        waitForExpectations(timeout: 2.0)
        sdk.stopActiveCallCheck()
        XCTAssertFalse(sdk.isActiveCallCheckRunning())
    }

    func testStartActiveCallCheckUsesDefaultInterval() {
        let scheduler = ContinuousCheckScheduler(mainQueue: .main)
        let sdk = MobileComplianceBasics(
            vpnProbe: FakeVpnProbe(outcome: .noVpn),
            activeCallProbe: FakeActiveCallProbe(outcome: .noCall),
            scheduler: scheduler
        )
        let expectation = expectation(description: "callback")

        sdk.startActiveCallCheck(callback: { _ in
            expectation.fulfill()
        })

        waitForExpectations(timeout: 2.0)
        sdk.stopActiveCallCheck()
    }

    func testUndefinedActiveCallProbeReturnsUndefined() {
        let sdk = MobileComplianceBasics(
            vpnProbe: FakeVpnProbe(outcome: .noVpn),
            activeCallProbe: FakeActiveCallProbe(outcome: .error)
        )
        XCTAssertEqual(sdk.checkActiveCall(), MCBResult.undefined)
    }
}
