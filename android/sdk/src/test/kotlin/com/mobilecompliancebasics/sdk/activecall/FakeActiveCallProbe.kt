package com.mobilecompliancebasics.sdk.activecall

fun fakeActiveCallProbe(outcome: ActiveCallProbeOutcome): ActiveCallProbe =
    object : ActiveCallProbe {
        override fun probe(): ActiveCallProbeOutcome = outcome
    }
