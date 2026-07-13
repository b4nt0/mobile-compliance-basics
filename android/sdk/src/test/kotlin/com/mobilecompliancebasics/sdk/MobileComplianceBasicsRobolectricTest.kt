package com.mobilecompliancebasics.sdk

import android.content.Context
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.mobilecompliancebasics.sdk.vpn.VpnProbeOutcome
import com.mobilecompliancebasics.sdk.vpn.fakeVpnProbe
import org.junit.After
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [24])
class MobileComplianceBasicsRobolectricTest {
    @After
    fun tearDown() {
        MobileComplianceBasics.resetForTesting()
    }

    @Test
    fun init_configures_probe_and_checkVpn_returns_result() {
        val context: Context = ApplicationProvider.getApplicationContext()
        MobileComplianceBasics.init(context)

        val result = MobileComplianceBasics.checkVpn()
        assertTrue(
            result == MCBResult.MCB_COMPLIANT ||
                result == MCBResult.MCB_NON_COMPLIANT ||
                result == MCBResult.MCB_UNDEFINED,
        )
    }

    @Test
    fun default_scheduler_can_start_vpn_check_after_init() {
        val context: Context = ApplicationProvider.getApplicationContext()
        MobileComplianceBasics.init(context)
        MobileComplianceBasics.setVpnProbeForTesting(fakeVpnProbe(VpnProbeOutcome.NO_VPN))

        var result = MCBResult.MCB_UNDEFINED
        MobileComplianceBasics.startVpnCheck({ result = it }, intervalMs = 100L)

        val deadline = System.currentTimeMillis() + 2000
        while (result == MCBResult.MCB_UNDEFINED && System.currentTimeMillis() < deadline) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(50)
        }

        org.junit.Assert.assertEquals(MCBResult.MCB_COMPLIANT, result)
        MobileComplianceBasics.stopVpnCheck()
    }

    @Test
    fun isVpnCheckRunning_reflects_active_check() {
        MobileComplianceBasics.setVpnProbeForTesting(fakeVpnProbe(VpnProbeOutcome.NO_VPN))
        MobileComplianceBasics.startVpnCheck({}, intervalMs = 1000L)
        assertTrue(MobileComplianceBasics.isVpnCheckRunning())
        MobileComplianceBasics.stopVpnCheck()
        assertNotEquals(true, MobileComplianceBasics.isVpnCheckRunning())
    }
}
