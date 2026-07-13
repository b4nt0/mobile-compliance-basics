import Foundation

struct ContinuousCheckId: Hashable {
    let rawValue: String
}

final class ContinuousCheckScheduler {
    private let workerQueue = DispatchQueue(label: "mcb.continuous.check", qos: .utility)
    private let stateLock = NSLock()
    private let mainQueue: DispatchQueue
    private var isRunning = false
    private var shouldStop = false
    private var checkInProgress = false
    private var activeCheckId: ContinuousCheckId?
    private let sleepIntervalNanoseconds: UInt64 = 50_000_000

    init(mainQueue: DispatchQueue = .main) {
        self.mainQueue = mainQueue
    }

    func start(
        id: ContinuousCheckId,
        check: @escaping () -> Int,
        callback: @escaping (Int) -> Void,
        intervalMs: Int
    ) {
        guard intervalMs > 0 else {
            mainQueue.async { callback(MCBResult.undefined) }
            return
        }

        stateLock.lock()
        if isRunning, activeCheckId == id {
            stateLock.unlock()
            return
        }
        stopInternalLocked()
        shouldStop = false
        isRunning = true
        activeCheckId = id
        stateLock.unlock()

        workerQueue.async { [weak self] in
            self?.runLoop(check: check, callback: callback, intervalMs: intervalMs)
        }
    }

    func stop(id: ContinuousCheckId) {
        stateLock.lock()
        guard activeCheckId == id else {
            stateLock.unlock()
            return
        }
        stopInternalLocked()
        stateLock.unlock()
    }

    func stopAll() {
        stateLock.lock()
        stopInternalLocked()
        stateLock.unlock()
    }

    func isRunning(id: ContinuousCheckId) -> Bool {
        stateLock.lock()
        defer { stateLock.unlock() }
        return isRunning && activeCheckId == id
    }

    private func stopInternalLocked() {
        shouldStop = true
        isRunning = false
        activeCheckId = nil
        checkInProgress = false
    }

    private func runLoop(
        check: @escaping () -> Int,
        callback: @escaping (Int) -> Void,
        intervalMs: Int
    ) {
        var nextScheduledAt = DispatchTime.now().uptimeNanoseconds

        while true {
            stateLock.lock()
            let stopRequested = shouldStop
            stateLock.unlock()
            if stopRequested {
                return
            }

            let now = DispatchTime.now().uptimeNanoseconds
            let intervalNanoseconds = UInt64(intervalMs) * 1_000_000

            if now >= nextScheduledAt {
                stateLock.lock()
                let canRun = !checkInProgress
                if canRun {
                    checkInProgress = true
                }
                stateLock.unlock()

                if canRun {
                    let result = check()
                    mainQueue.async {
                        callback(result)
                    }
                    stateLock.lock()
                    checkInProgress = false
                    stateLock.unlock()
                }
                nextScheduledAt = now + intervalNanoseconds
            }

            Thread.sleep(forTimeInterval: Double(sleepIntervalNanoseconds) / 1_000_000_000)
        }
    }
}
