import XCTest
@testable import MobileComplianceBasics

final class MobileComplianceBasicsSharedTests: XCTestCase {
    override func tearDown() {
        MobileComplianceBasics.shared.resetForTesting()
        super.tearDown()
    }

    func testSharedSingletonCheckVpn() {
        let result = MobileComplianceBasics.shared.checkVpn()
        XCTAssertTrue(
            result == MCBResult.compliant ||
                result == MCBResult.nonCompliant ||
                result == MCBResult.undefined
        )
    }

    func testSharedContinuousVpnCheck() {
        let expectation = expectation(description: "callback")
        MobileComplianceBasics.shared.startVpnCheck(callback: { _ in
            expectation.fulfill()
        }, intervalMs: 100)
        waitForExpectations(timeout: 2.0)
        MobileComplianceBasics.shared.stopVpnCheck()
        XCTAssertFalse(MobileComplianceBasics.shared.isVpnCheckRunning())
    }
}
