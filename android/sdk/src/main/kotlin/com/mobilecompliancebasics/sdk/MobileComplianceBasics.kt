package com.mobilecompliancebasics.sdk

import android.content.Context
import com.mobilecompliancebasics.sdk.activecall.ActiveCallChecker
import com.mobilecompliancebasics.sdk.activecall.ActiveCallProbe
import com.mobilecompliancebasics.sdk.activecall.AndroidActiveCallProbe
import com.mobilecompliancebasics.sdk.continuous.ContinuousCheckScheduler
import com.mobilecompliancebasics.sdk.vpn.AndroidNetworkVpnProbe
import com.mobilecompliancebasics.sdk.vpn.VpnChecker
import com.mobilecompliancebasics.sdk.vpn.VpnProbe

object MobileComplianceBasics {
    @Volatile
    private var vpnProbe: VpnProbe? = null

    @Volatile
    private var activeCallProbe: ActiveCallProbe? = null

    @Volatile
    internal var continuousSchedulerOverride: ContinuousCheckScheduler? = null

    @Volatile
    private var defaultContinuousScheduler: ContinuousCheckScheduler? = null

    private val continuousScheduler: ContinuousCheckScheduler
        get() = continuousSchedulerOverride ?: getOrCreateDefaultScheduler()

    private val vpnContinuousCheck: () -> Int = { checkVpn() }
    private val activeCallContinuousCheck: () -> Int = { checkActiveCall() }

    fun init(context: Context) {
        val appContext = context.applicationContext
        vpnProbe = AndroidNetworkVpnProbe(appContext)
        activeCallProbe = AndroidActiveCallProbe(appContext)
    }

    internal fun setVpnProbeForTesting(probe: VpnProbe) {
        vpnProbe = probe
    }

    internal fun setActiveCallProbeForTesting(probe: ActiveCallProbe) {
        activeCallProbe = probe
    }

    internal fun resetForTesting() {
        vpnProbe = null
        activeCallProbe = null
        continuousSchedulerOverride?.stopAll()
        continuousSchedulerOverride = null
        defaultContinuousScheduler?.stopAll()
        defaultContinuousScheduler = null
    }

    fun checkVpn(): Int {
        val probe = vpnProbe ?: return MCBResult.MCB_UNDEFINED
        return VpnChecker.check(probe)
    }

    fun startVpnCheck(callback: (Int) -> Unit, intervalMs: Long = 1000L) {
        continuousScheduler.start(vpnContinuousCheck, callback, intervalMs)
    }

    fun stopVpnCheck() {
        continuousScheduler.stop(vpnContinuousCheck)
    }

    internal fun isVpnCheckRunning(): Boolean =
        continuousScheduler.isRunning(vpnContinuousCheck)

    fun checkActiveCall(): Int {
        val probe = activeCallProbe ?: return MCBResult.MCB_UNDEFINED
        return ActiveCallChecker.check(probe)
    }

    fun startActiveCallCheck(callback: (Int) -> Unit, intervalMs: Long = 1000L) {
        continuousScheduler.start(activeCallContinuousCheck, callback, intervalMs)
    }

    fun stopActiveCallCheck() {
        continuousScheduler.stop(activeCallContinuousCheck)
    }

    internal fun isActiveCallCheckRunning(): Boolean =
        continuousScheduler.isRunning(activeCallContinuousCheck)

    private fun getOrCreateDefaultScheduler(): ContinuousCheckScheduler {
        val existing = defaultContinuousScheduler
        if (existing != null) {
            return existing
        }
        val created = ContinuousCheckScheduler()
        defaultContinuousScheduler = created
        return created
    }
}
