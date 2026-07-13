// swift-tools-version:5.9
import PackageDescription

let package = Package(
    name: "MobileComplianceBasics",
    platforms: [
        .iOS(.v14),
        .macOS(.v11),
    ],
    products: [
        .library(
            name: "MobileComplianceBasics",
            type: .dynamic,
            targets: ["MobileComplianceBasics"]
        ),
    ],
    targets: [
        .target(
            name: "MobileComplianceBasics",
            path: "Sources/MobileComplianceBasics"
        ),
        .testTarget(
            name: "MobileComplianceBasicsTests",
            dependencies: ["MobileComplianceBasics"],
            path: "Tests/MobileComplianceBasicsTests"
        ),
    ]
)
