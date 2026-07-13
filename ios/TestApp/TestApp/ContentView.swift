import SwiftUI
import MobileComplianceBasics

struct ContentView: View {
    @State private var vpnOneTimeResult: Int?
    @State private var vpnContinuousResult: Int?
    @State private var vpnContinuousRunning = false

    @State private var activeCallOneTimeResult: Int?
    @State private var activeCallContinuousResult: Int?
    @State private var activeCallContinuousRunning = false

    var body: some View {
        VStack(spacing: 0) {
            if let result = continuousBannerResult {
                banner(for: result)
            }

            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    vpnSection
                    activeCallSection
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding()
            }
        }
    }

    private var continuousBannerResult: Int? {
        if vpnContinuousRunning {
            return vpnContinuousResult
        }
        if activeCallContinuousRunning {
            return activeCallContinuousResult
        }
        return nil
    }

    private var vpnSection: some View {
        VStack(alignment: .leading, spacing: 16) {
            Text("VPN Detection")
                .font(.title2)
                .padding(.bottom, 4)

            Button("VPN Check (One-time)") {
                vpnOneTimeResult = MobileComplianceBasics.shared.checkVpn()
            }
            .buttonStyle(.borderedProminent)
            .frame(maxWidth: .infinity)

            if let vpnOneTimeResult = vpnOneTimeResult {
                Text(vpnResultLabel(vpnOneTimeResult))
                    .foregroundColor(resultColor(vpnOneTimeResult))
            }

            Button("VPN Check (Continuous)") {
                toggleVpnContinuous()
            }
            .buttonStyle(.borderedProminent)
            .tint(vpnContinuousRunning ? .orange : .accentColor)
            .frame(maxWidth: .infinity)
            .opacity(vpnContinuousRunning ? 0.8 : 1.0)
        }
    }

    private var activeCallSection: some View {
        VStack(alignment: .leading, spacing: 16) {
            Text("Active Call Detection")
                .font(.title2)
                .padding(.top, 8)
                .padding(.bottom, 4)

            Button("Active Call Check (One-time)") {
                activeCallOneTimeResult = MobileComplianceBasics.shared.checkActiveCall()
            }
            .buttonStyle(.borderedProminent)
            .frame(maxWidth: .infinity)

            if let activeCallOneTimeResult = activeCallOneTimeResult {
                Text(activeCallResultLabel(activeCallOneTimeResult))
                    .foregroundColor(resultColor(activeCallOneTimeResult))
            }

            Button("Active Call Check (Continuous)") {
                toggleActiveCallContinuous()
            }
            .buttonStyle(.borderedProminent)
            .tint(activeCallContinuousRunning ? .orange : .accentColor)
            .frame(maxWidth: .infinity)
            .opacity(activeCallContinuousRunning ? 0.8 : 1.0)
        }
    }

    private func toggleVpnContinuous() {
        if vpnContinuousRunning {
            MobileComplianceBasics.shared.stopVpnCheck()
            vpnContinuousRunning = false
            vpnContinuousResult = nil
        } else {
            stopActiveCallContinuousIfRunning()
            vpnContinuousRunning = true
            MobileComplianceBasics.shared.startVpnCheck(callback: { result in
                vpnContinuousResult = result
            })
        }
    }

    private func toggleActiveCallContinuous() {
        if activeCallContinuousRunning {
            stopActiveCallContinuousIfRunning()
        } else {
            stopVpnContinuousIfRunning()
            activeCallContinuousRunning = true
            MobileComplianceBasics.shared.startActiveCallCheck(callback: { result in
                activeCallContinuousResult = result
            })
        }
    }

    private func stopVpnContinuousIfRunning() {
        guard vpnContinuousRunning else { return }
        MobileComplianceBasics.shared.stopVpnCheck()
        vpnContinuousRunning = false
        vpnContinuousResult = nil
    }

    private func stopActiveCallContinuousIfRunning() {
        guard activeCallContinuousRunning else { return }
        MobileComplianceBasics.shared.stopActiveCallCheck()
        activeCallContinuousRunning = false
        activeCallContinuousResult = nil
    }

    private func banner(for result: Int) -> some View {
        Text(continuousResultLabel(result))
            .frame(maxWidth: .infinity)
            .padding()
            .background(resultBackground(result))
            .foregroundColor(resultColor(result))
    }

    private func continuousResultLabel(_ result: Int) -> String {
        if vpnContinuousRunning {
            return vpnResultLabel(result)
        }
        return activeCallResultLabel(result)
    }

    private func vpnResultLabel(_ result: Int) -> String {
        switch result {
        case MCBResult.compliant:
            return "Compliant (no VPN)"
        case MCBResult.nonCompliant:
            return "Non-compliant (VPN active)"
        default:
            return "Undefined"
        }
    }

    private func activeCallResultLabel(_ result: Int) -> String {
        switch result {
        case MCBResult.compliant:
            return "Compliant (no call)"
        case MCBResult.nonCompliant:
            return "Non-compliant (call active)"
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
