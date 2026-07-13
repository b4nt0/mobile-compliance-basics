import XCTest
@testable import MobileComplianceBasics

final class ContinuousCheckSchedulerTests: XCTestCase {
    private let checkId = ContinuousCheckId(rawValue: "test")

    func testInvokesCallbackWithCheckResult() {
        let scheduler = ContinuousCheckScheduler(mainQueue: .main)
        let callbackExpectation = expectation(description: "callback")

        scheduler.start(
            id: checkId,
            check: { MCBResult.compliant },
            callback: { result in
                XCTAssertEqual(result, MCBResult.compliant)
                callbackExpectation.fulfill()
            },
            intervalMs: 100
        )

        waitForExpectations(timeout: 2.0)
        scheduler.stopAll()
    }

    func testUndefinedWhenIntervalInvalid() {
        let scheduler = ContinuousCheckScheduler(mainQueue: .main)
        let callbackExpectation = expectation(description: "callback")

        scheduler.start(
            id: checkId,
            check: { MCBResult.nonCompliant },
            callback: { result in
                XCTAssertEqual(result, MCBResult.undefined)
                callbackExpectation.fulfill()
            },
            intervalMs: 0
        )

        waitForExpectations(timeout: 2.0)
    }

    func testStopPreventsFurtherCallbacks() {
        let scheduler = ContinuousCheckScheduler(mainQueue: .main)
        let firstExpectation = expectation(description: "first callback")
        var callbackCount = 0

        scheduler.start(
            id: checkId,
            check: { MCBResult.compliant },
            callback: { _ in
                callbackCount += 1
                if callbackCount == 1 {
                    scheduler.stop(id: self.checkId)
                    firstExpectation.fulfill()
                }
            },
            intervalMs: 1000
        )

        waitForExpectations(timeout: 2.0)
        let delayExpectation = expectation(description: "delay")
        delayExpectation.isInverted = true
        wait(for: [delayExpectation], timeout: 0.3)
        XCTAssertEqual(callbackCount, 1)
    }

    func testDoesNotRestartIdenticalRunningCheck() {
        let scheduler = ContinuousCheckScheduler(mainQueue: .main)
        let callbackExpectation = expectation(description: "callback")
        let check = { MCBResult.compliant }
        var replacementCallbackInvoked = false

        scheduler.start(
            id: checkId,
            check: check,
            callback: { _ in callbackExpectation.fulfill() },
            intervalMs: 1000
        )

        waitForExpectations(timeout: 2.0)
        scheduler.start(
            id: checkId,
            check: check,
            callback: { _ in replacementCallbackInvoked = true },
            intervalMs: 100
        )

        let delayExpectation = expectation(description: "delay")
        delayExpectation.isInverted = true
        wait(for: [delayExpectation], timeout: 0.2)
        XCTAssertFalse(replacementCallbackInvoked)
        scheduler.stopAll()
    }

    func testSkipsOverlappingChecks() {
        let scheduler = ContinuousCheckScheduler(mainQueue: .main)
        let callbackExpectation = expectation(description: "callback")
        callbackExpectation.expectedFulfillmentCount = 1
        var callbackCount = 0

        scheduler.start(
            id: checkId,
            check: {
                Thread.sleep(forTimeInterval: 0.2)
                return MCBResult.compliant
            },
            callback: { _ in
                callbackCount += 1
                callbackExpectation.fulfill()
            },
            intervalMs: 10
        )

        waitForExpectations(timeout: 3.0)
        XCTAssertEqual(callbackCount, 1)
        scheduler.stopAll()
    }

    func testIsRunningReturnsFalseWhenIdle() {
        let scheduler = ContinuousCheckScheduler(mainQueue: .main)
        XCTAssertFalse(scheduler.isRunning(id: checkId))
    }

    func testStopIgnoresUnknownCheckId() {
        let scheduler = ContinuousCheckScheduler(mainQueue: .main)
        let otherId = ContinuousCheckId(rawValue: "other")
        scheduler.start(
            id: checkId,
            check: { MCBResult.compliant },
            callback: { _ in },
            intervalMs: 1000
        )
        scheduler.stop(id: otherId)
        XCTAssertTrue(scheduler.isRunning(id: checkId))
        scheduler.stopAll()
    }
}
