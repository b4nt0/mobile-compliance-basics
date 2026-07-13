package com.mobilecompliancebasics.sdk.vpn

fun fakeVpnProbe(outcome: VpnProbeOutcome): VpnProbe =
    object : VpnProbe {
        override fun probe(): VpnProbeOutcome = outcome
    }
