package com.mobilecompliancebasics.sdk.activecall

import android.telephony.TelephonyManager
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class AndroidActiveCallProbeTest {
    @Test
    fun `evaluateCallState maps idle to no call`() {
        assertEquals(
            ActiveCallProbeOutcome.NO_CALL,
            AndroidActiveCallProbe.evaluateCallState(TelephonyManager.CALL_STATE_IDLE),
        )
    }

    @Test
    fun `evaluateCallState maps ringing to call active`() {
        assertEquals(
            ActiveCallProbeOutcome.CALL_ACTIVE,
            AndroidActiveCallProbe.evaluateCallState(TelephonyManager.CALL_STATE_RINGING),
        )
    }

    @Test
    fun `evaluateCallState maps offhook to call active`() {
        assertEquals(
            ActiveCallProbeOutcome.CALL_ACTIVE,
            AndroidActiveCallProbe.evaluateCallState(TelephonyManager.CALL_STATE_OFFHOOK),
        )
    }

    @Test
    fun `evaluateCallState maps null to error`() {
        assertEquals(
            ActiveCallProbeOutcome.ERROR,
            AndroidActiveCallProbe.evaluateCallState(null),
        )
    }

    @Test
    fun `evaluateCallState maps unknown state to error`() {
        assertEquals(
            ActiveCallProbeOutcome.ERROR,
            AndroidActiveCallProbe.evaluateCallState(99),
        )
    }

    @Test
    fun `uses telecom manager when permission granted`() {
        val probe = AndroidActiveCallProbe(
            context = mockk(relaxed = true),
            permissionChecker = { true },
            telecomInCall = { true },
            telephonyCallState = { TelephonyManager.CALL_STATE_IDLE },
        )
        assertEquals(ActiveCallProbeOutcome.CALL_ACTIVE, probe.probe())
    }

    @Test
    fun `returns no call from telecom manager when not in call`() {
        val probe = AndroidActiveCallProbe(
            context = mockk(relaxed = true),
            permissionChecker = { true },
            telecomInCall = { false },
            telephonyCallState = { TelephonyManager.CALL_STATE_OFFHOOK },
        )
        assertEquals(ActiveCallProbeOutcome.NO_CALL, probe.probe())
    }

    @Test
    fun `returns error when telecom manager unavailable`() {
        val probe = AndroidActiveCallProbe(
            context = mockk(relaxed = true),
            permissionChecker = { true },
            telecomInCall = { null },
            telephonyCallState = { TelephonyManager.CALL_STATE_IDLE },
        )
        assertEquals(ActiveCallProbeOutcome.ERROR, probe.probe())
    }

    @Test
    fun `falls back to telephony call state without permission`() {
        val probe = AndroidActiveCallProbe(
            context = mockk(relaxed = true),
            permissionChecker = { false },
            telecomInCall = { true },
            telephonyCallState = { TelephonyManager.CALL_STATE_RINGING },
        )
        assertEquals(ActiveCallProbeOutcome.CALL_ACTIVE, probe.probe())
    }

    @Test
    fun `returns error when telephony call state unavailable`() {
        val probe = AndroidActiveCallProbe(
            context = mockk(relaxed = true),
            permissionChecker = { false },
            telecomInCall = { false },
            telephonyCallState = { null },
        )
        assertEquals(ActiveCallProbeOutcome.ERROR, probe.probe())
    }

    @Test
    fun `returns error on security exception`() {
        val probe = AndroidActiveCallProbe(
            context = mockk(relaxed = true),
            permissionChecker = { true },
            telecomInCall = { throw SecurityException("denied") },
            telephonyCallState = { TelephonyManager.CALL_STATE_IDLE },
        )
        assertEquals(ActiveCallProbeOutcome.ERROR, probe.probe())
    }

    @Test
    fun `returns error on runtime exception`() {
        val probe = AndroidActiveCallProbe(
            context = mockk(relaxed = true),
            permissionChecker = { false },
            telecomInCall = { false },
            telephonyCallState = { throw IllegalStateException("broken") },
        )
        assertEquals(ActiveCallProbeOutcome.ERROR, probe.probe())
    }
}
