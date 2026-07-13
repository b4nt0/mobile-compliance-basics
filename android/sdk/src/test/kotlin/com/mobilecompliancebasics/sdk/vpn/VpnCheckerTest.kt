package com.mobilecompliancebasics.sdk.vpn

import com.mobilecompliancebasics.sdk.MCBResult
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class VpnCheckerTest {
    @Test
    fun `returns compliant when no vpn`() {
        val probe = fakeVpnProbe(VpnProbeOutcome.NO_VPN)
        assertEquals(MCBResult.MCB_COMPLIANT, VpnChecker.check(probe))
    }

    @Test
    fun `returns non-compliant when vpn active`() {
        val probe = fakeVpnProbe(VpnProbeOutcome.VPN_ACTIVE)
        assertEquals(MCBResult.MCB_NON_COMPLIANT, VpnChecker.check(probe))
    }

    @Test
    fun `returns undefined on probe error`() {
        val probe = fakeVpnProbe(VpnProbeOutcome.ERROR)
        assertEquals(MCBResult.MCB_UNDEFINED, VpnChecker.check(probe))
    }
}
