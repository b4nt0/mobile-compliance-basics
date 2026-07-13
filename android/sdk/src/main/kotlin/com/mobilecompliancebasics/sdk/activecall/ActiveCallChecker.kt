package com.mobilecompliancebasics.sdk.activecall

import com.mobilecompliancebasics.sdk.MCBResult

object ActiveCallChecker {
    fun check(probe: ActiveCallProbe): Int =
        when (probe.probe()) {
            ActiveCallProbeOutcome.CALL_ACTIVE -> MCBResult.MCB_NON_COMPLIANT
            ActiveCallProbeOutcome.NO_CALL -> MCBResult.MCB_COMPLIANT
            ActiveCallProbeOutcome.ERROR -> MCBResult.MCB_UNDEFINED
        }
}
