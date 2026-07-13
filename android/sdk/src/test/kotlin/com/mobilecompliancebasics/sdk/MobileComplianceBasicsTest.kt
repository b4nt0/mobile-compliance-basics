package com.mobilecompliancebasics.sdk

import com.mobilecompliancebasics.sdk.activecall.ActiveCallProbeOutcome
import com.mobilecompliancebasics.sdk.activecall.fakeActiveCallProbe
import com.mobilecompliancebasics.sdk.continuous.ContinuousCheckScheduler
import com.mobilecompliancebasics.sdk.vpn.VpnProbeOutcome
import com.mobilecompliancebasics.sdk.vpn.fakeVpnProbe
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class MobileComplianceBasicsTest {
    @AfterEach
    fun tearDown() {
        MobileComplianceBasics.resetForTesting()
    }

    @Test
    fun `checkVpn returns undefined when uninitialized`() {
        assertEquals(MCBResult.MCB_UNDEFINED, MobileComplianceBasics.checkVpn())
    }

    @Test
    fun `checkVpn uses injected probe`() {
        MobileComplianceBasics.setVpnProbeForTesting(fakeVpnProbe(VpnProbeOutcome.NO_VPN))
        assertEquals(MCBResult.MCB_COMPLIANT, MobileComplianceBasics.checkVpn())
    }

    @Test
    fun `start and stop vpn check`() {
        MobileComplianceBasics.continuousSchedulerOverride = ContinuousCheckScheduler(
            postToMain = ContinuousCheckScheduler.synchronousPoster(),
        )
        MobileComplianceBasics.setVpnProbeForTesting(fakeVpnProbe(VpnProbeOutcome.VPN_ACTIVE))
        val latch = CountDownLatch(1)
        var result = MCBResult.MCB_UNDEFINED

        MobileComplianceBasics.startVpnCheck({ value ->
            result = value
            latch.countDown()
        }, intervalMs = 100L)

        assertTrue(latch.await(2, TimeUnit.SECONDS))
        assertEquals(MCBResult.MCB_NON_COMPLIANT, result)

        MobileComplianceBasics.stopVpnCheck()
        assertFalse(MobileComplianceBasics.isVpnCheckRunning())
    }

    @Test
    fun `uses scheduler override in tests`() {
        val scheduler = ContinuousCheckScheduler(
            postToMain = ContinuousCheckScheduler.synchronousPoster(),
        )
        MobileComplianceBasics.continuousSchedulerOverride = scheduler
        MobileComplianceBasics.setVpnProbeForTesting(fakeVpnProbe(VpnProbeOutcome.ERROR))

        val latch = CountDownLatch(1)
        MobileComplianceBasics.startVpnCheck({ _ -> latch.countDown() }, 50L)
        assertTrue(latch.await(2, TimeUnit.SECONDS))
    }

    @Test
    fun `checkActiveCall returns undefined when uninitialized`() {
        assertEquals(MCBResult.MCB_UNDEFINED, MobileComplianceBasics.checkActiveCall())
    }

    @Test
    fun `checkActiveCall uses injected probe`() {
        MobileComplianceBasics.setActiveCallProbeForTesting(fakeActiveCallProbe(ActiveCallProbeOutcome.NO_CALL))
        assertEquals(MCBResult.MCB_COMPLIANT, MobileComplianceBasics.checkActiveCall())
    }

    @Test
    fun `start and stop active call check`() {
        MobileComplianceBasics.continuousSchedulerOverride = ContinuousCheckScheduler(
            postToMain = ContinuousCheckScheduler.synchronousPoster(),
        )
        MobileComplianceBasics.setActiveCallProbeForTesting(
            fakeActiveCallProbe(ActiveCallProbeOutcome.CALL_ACTIVE),
        )
        val latch = CountDownLatch(1)
        var result = MCBResult.MCB_UNDEFINED

        MobileComplianceBasics.startActiveCallCheck({ value ->
            result = value
            latch.countDown()
        }, intervalMs = 100L)

        assertTrue(latch.await(2, TimeUnit.SECONDS))
        assertEquals(MCBResult.MCB_NON_COMPLIANT, result)

        MobileComplianceBasics.stopActiveCallCheck()
        assertFalse(MobileComplianceBasics.isActiveCallCheckRunning())
    }
}
