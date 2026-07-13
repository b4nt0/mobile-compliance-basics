package com.mobilecompliancebasics.sdk.vpn

enum class VpnProbeOutcome {
    VPN_ACTIVE,
    NO_VPN,
    ERROR,
}

interface VpnProbe {
    fun probe(): VpnProbeOutcome
}
