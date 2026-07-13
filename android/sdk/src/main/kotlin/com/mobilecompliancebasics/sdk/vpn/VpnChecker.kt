package com.mobilecompliancebasics.sdk.vpn

import com.mobilecompliancebasics.sdk.MCBResult

object VpnChecker {
    fun check(probe: VpnProbe): Int =
        when (probe.probe()) {
            VpnProbeOutcome.VPN_ACTIVE -> MCBResult.MCB_NON_COMPLIANT
            VpnProbeOutcome.NO_VPN -> MCBResult.MCB_COMPLIANT
            VpnProbeOutcome.ERROR -> MCBResult.MCB_UNDEFINED
        }
}
