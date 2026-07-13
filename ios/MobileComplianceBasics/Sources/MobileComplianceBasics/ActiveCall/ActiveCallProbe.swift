import Foundation

public enum ActiveCallProbeOutcome {
    case callActive
    case noCall
    case error
}

public protocol ActiveCallProbe {
    func probe() -> ActiveCallProbeOutcome
}
