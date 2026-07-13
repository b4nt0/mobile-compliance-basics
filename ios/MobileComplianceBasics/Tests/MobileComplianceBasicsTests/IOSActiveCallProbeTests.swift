import XCTest
@testable import MobileComplianceBasics

final class IOSActiveCallProbeTests: XCTestCase {
    func testHasActiveCallWhenAnyCallNotEnded() {
        XCTAssertTrue(IOSActiveCallProbe.hasActiveCall(hasEndedFlags: [true, false]))
    }

    func testHasNoActiveCallWhenAllCallsEnded() {
        XCTAssertFalse(IOSActiveCallProbe.hasActiveCall(hasEndedFlags: [true, true]))
    }

    func testHasNoActiveCallWhenNoCalls() {
        XCTAssertFalse(IOSActiveCallProbe.hasActiveCall(hasEndedFlags: []))
    }

    func testProbeReturnsCallActiveWhenProviderReportsActiveCall() {
        let probe = IOSActiveCallProbe(hasEndedFlagsProvider: { [false] })
        XCTAssertEqual(probe.probe(), .callActive)
    }

    func testProbeReturnsNoCallWhenAllCallsEnded() {
        let probe = IOSActiveCallProbe(hasEndedFlagsProvider: { [true] })
        XCTAssertEqual(probe.probe(), .noCall)
    }

    func testProbeReturnsNoCallWhenNoCalls() {
        let probe = IOSActiveCallProbe(hasEndedFlagsProvider: { [] })
        XCTAssertEqual(probe.probe(), .noCall)
    }
}
