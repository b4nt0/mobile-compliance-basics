package com.mobilecompliancebasics.sdk.activecall

interface ActiveCallProbe {
    fun probe(): ActiveCallProbeOutcome
}

enum class ActiveCallProbeOutcome {
    CALL_ACTIVE,
    NO_CALL,
    ERROR,
}
