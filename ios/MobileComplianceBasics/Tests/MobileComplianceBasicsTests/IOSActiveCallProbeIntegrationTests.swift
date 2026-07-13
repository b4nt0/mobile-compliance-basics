import XCTest
@testable import MobileComplianceBasics

final class IOSActiveCallProbeIntegrationTests: XCTestCase {
    func testPublicProbeInitializer() {
        let probe = IOSActiveCallProbe()
        XCTAssertEqual(probe.probe(), .noCall)
    }
}
