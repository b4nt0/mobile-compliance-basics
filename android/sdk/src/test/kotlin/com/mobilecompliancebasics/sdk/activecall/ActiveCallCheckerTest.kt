package com.mobilecompliancebasics.sdk.activecall

import com.mobilecompliancebasics.sdk.MCBResult
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ActiveCallCheckerTest {
    @Test
    fun `returns compliant when no call`() {
        val probe = fakeActiveCallProbe(ActiveCallProbeOutcome.NO_CALL)
        assertEquals(MCBResult.MCB_COMPLIANT, ActiveCallChecker.check(probe))
    }

    @Test
    fun `returns non-compliant when call active`() {
        val probe = fakeActiveCallProbe(ActiveCallProbeOutcome.CALL_ACTIVE)
        assertEquals(MCBResult.MCB_NON_COMPLIANT, ActiveCallChecker.check(probe))
    }

    @Test
    fun `returns undefined on probe error`() {
        val probe = fakeActiveCallProbe(ActiveCallProbeOutcome.ERROR)
        assertEquals(MCBResult.MCB_UNDEFINED, ActiveCallChecker.check(probe))
    }
}
