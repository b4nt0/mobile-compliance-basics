package com.mobilecompliancebasics.sdk.vpn

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

class AndroidNetworkVpnProbe(
    private val context: Context,
    private val connectivityManagerProvider: () -> ConnectivityManager? = {
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    },
    private val hasVpnTransport: (NetworkCapabilities) -> Boolean = { capabilities ->
        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
    },
) : VpnProbe {
    override fun probe(): VpnProbeOutcome {
        return try {
            val connectivityManager = connectivityManagerProvider()
                ?: return VpnProbeOutcome.ERROR

            val activeNetwork = connectivityManager.activeNetwork
                ?: return VpnProbeOutcome.NO_VPN

            evaluateCapabilities(
                connectivityManager.getNetworkCapabilities(activeNetwork),
                hasVpnTransport,
            )
        } catch (_: SecurityException) {
            VpnProbeOutcome.ERROR
        } catch (_: RuntimeException) {
            VpnProbeOutcome.ERROR
        }
    }

    internal companion object {
        fun evaluateCapabilities(
            capabilities: NetworkCapabilities?,
            hasVpnTransport: (NetworkCapabilities) -> Boolean,
        ): VpnProbeOutcome {
            if (capabilities == null) {
                return VpnProbeOutcome.NO_VPN
            }
            return if (hasVpnTransport(capabilities)) {
                VpnProbeOutcome.VPN_ACTIVE
            } else {
                VpnProbeOutcome.NO_VPN
            }
        }
    }
}
