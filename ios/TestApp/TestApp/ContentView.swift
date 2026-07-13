import SwiftUI
import MobileComplianceBasics

struct ContentView: View {
    @State private var oneTimeResult: Int?
    @State private var continuousResult: Int?
    @State private var continuousRunning = false

    var body: some View {
        VStack(spacing: 0) {
            if continuousRunning, let result = continuousResult {
                banner(for: result)
            }

            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    Text("VPN Detection")
                        .font(.title2)
                        .padding(.bottom, 4)

                    Button("VPN Check (One-time)") {
                        oneTimeResult = MobileComplianceBasics.shared.checkVpn()
                    }
                    .padding()
                    .frame(maxWidth: .infinity)
                    .background(Color.accentColor)
                    .foregroundColor(.white)
                    .cornerRadius(8)

                    if let oneTimeResult = oneTimeResult {
                        Text(resultLabel(oneTimeResult))
                            .foregroundColor(resultColor(oneTimeResult))
                    }

                    Button("VPN Check (Continuous)") {
                        toggleContinuous()
                    }
                    .padding()
                    .frame(maxWidth: .infinity)
                    .background(continuousRunning ? Color.orange : Color.accentColor)
                    .foregroundColor(.white)
                    .cornerRadius(8)
                    .opacity(continuousRunning ? 0.8 : 1.0)
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding()
            }
        }
    }

    private func toggleContinuous() {
        if continuousRunning {
            MobileComplianceBasics.shared.stopVpnCheck()
            continuousRunning = false
            continuousResult = nil
        } else {
            continuousRunning = true
            MobileComplianceBasics.shared.startVpnCheck(callback: { result in
                continuousResult = result
            })
        }
    }

    private func banner(for result: Int) -> some View {
        Text(resultLabel(result))
            .frame(maxWidth: .infinity)
            .padding()
            .background(resultBackground(result))
            .foregroundColor(resultColor(result))
    }

    private func resultLabel(_ result: Int) -> String {
        switch result {
        case MCBResult.compliant:
            return "Compliant (no VPN)"
        case MCBResult.nonCompliant:
            return "Non-compliant (VPN active)"
        default:
            return "Undefined"
        }
    }

    private func resultColor(_ result: Int) -> Color {
        switch result {
        case MCBResult.compliant:
            return Color(red: 0.11, green: 0.37, blue: 0.13)
        case MCBResult.nonCompliant:
            return Color(red: 0.72, green: 0.11, blue: 0.11)
        default:
            return Color(red: 0.38, green: 0.38, blue: 0.38)
        }
    }

    private func resultBackground(_ result: Int) -> Color {
        switch result {
        case MCBResult.compliant:
            return Color(red: 0.78, green: 0.90, blue: 0.79)
        case MCBResult.nonCompliant:
            return Color(red: 1.0, green: 0.80, blue: 0.82)
        default:
            return Color(red: 0.93, green: 0.93, blue: 0.93)
        }
    }
}
