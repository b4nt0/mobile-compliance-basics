import Foundation

enum ActiveCallChecker {
    static func check(probe: ActiveCallProbe) -> Int {
        switch probe.probe() {
        case .callActive:
            return MCBResult.nonCompliant
        case .noCall:
            return MCBResult.compliant
        case .error:
            return MCBResult.undefined
        }
    }
}
