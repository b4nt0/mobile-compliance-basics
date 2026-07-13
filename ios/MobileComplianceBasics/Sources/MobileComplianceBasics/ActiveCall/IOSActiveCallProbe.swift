#if os(iOS)
import CallKit
#endif
import Foundation

public final class IOSActiveCallProbe: ActiveCallProbe {
    #if os(iOS)
    private let callObserver: CXCallObserver?
    #endif
    private let hasEndedFlagsProvider: () -> [Bool]

    public init() {
        #if os(iOS)
        let observer = CXCallObserver()
        callObserver = observer
        hasEndedFlagsProvider = { observer.calls.map(\.hasEnded) }
        #else
        hasEndedFlagsProvider = { [] }
        #endif
    }

    init(hasEndedFlagsProvider: @escaping () -> [Bool]) {
        #if os(iOS)
        callObserver = nil
        #endif
        self.hasEndedFlagsProvider = hasEndedFlagsProvider
    }

    public func probe() -> ActiveCallProbeOutcome {
        Self.hasActiveCall(hasEndedFlags: hasEndedFlagsProvider()) ? .callActive : .noCall
    }

    static func hasActiveCall(hasEndedFlags: [Bool]) -> Bool {
        hasEndedFlags.contains { !$0 }
    }
}
