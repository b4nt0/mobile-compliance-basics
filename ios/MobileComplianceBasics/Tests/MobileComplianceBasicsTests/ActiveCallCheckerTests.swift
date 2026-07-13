import XCTest
@testable import MobileComplianceBasics

final class FakeActiveCallProbe: ActiveCallProbe {
    let outcome: ActiveCallProbeOutcome

    init(outcome: ActiveCallProbeOutcome) {
        self.outcome = outcome
    }

    func probe() -> ActiveCallProbeOutcome {
        outcome
    }
}

final class ActiveCallCheckerTests: XCTestCase {
    func testReturnsCompliantWhenNoCall() {
        XCTAssertEqual(
            ActiveCallChecker.check(probe: FakeActiveCallProbe(outcome: .noCall)),
            MCBResult.compliant
        )
    }

    func testReturnsNonCompliantWhenCallActive() {
        XCTAssertEqual(
            ActiveCallChecker.check(probe: FakeActiveCallProbe(outcome: .callActive)),
            MCBResult.nonCompliant
        )
    }

    func testReturnsUndefinedOnProbeError() {
        XCTAssertEqual(
            ActiveCallChecker.check(probe: FakeActiveCallProbe(outcome: .error)),
            MCBResult.undefined
        )
    }
}
