package com.mobilecompliancebasics.sdk.vpn

import android.net.NetworkCapabilities
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class AndroidNetworkVpnProbeTest {
    @Test
    fun `evaluateCapabilities detects vpn transport`() {
        val capabilities = mockk<NetworkCapabilities>()
        every { capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN) } returns true

        val outcome = AndroidNetworkVpnProbe.evaluateCapabilities(capabilities) { true }
        assertEquals(VpnProbeOutcome.VPN_ACTIVE, outcome)
    }

    @Test
    fun `evaluateCapabilities detects no vpn`() {
        val capabilities = mockk<NetworkCapabilities>()

        val outcome = AndroidNetworkVpnProbe.evaluateCapabilities(capabilities) { false }
        assertEquals(VpnProbeOutcome.NO_VPN, outcome)
    }

    @Test
    fun `evaluateCapabilities handles null capabilities`() {
        val outcome = AndroidNetworkVpnProbe.evaluateCapabilities(null) { true }
        assertEquals(VpnProbeOutcome.NO_VPN, outcome)
    }

    @Test
    fun `returns no vpn when active network missing`() {
        val connectivityManager = mockk<android.net.ConnectivityManager>()
        every { connectivityManager.activeNetwork } returns null

        val probe = AndroidNetworkVpnProbe(
            context = mockk(relaxed = true),
            connectivityManagerProvider = { connectivityManager },
        )
        assertEquals(VpnProbeOutcome.NO_VPN, probe.probe())
    }

    @Test
    fun `returns error when connectivity manager unavailable`() {
        val probe = AndroidNetworkVpnProbe(
            context = mockk(relaxed = true),
            connectivityManagerProvider = { null },
        )
        assertEquals(VpnProbeOutcome.ERROR, probe.probe())
    }

    @Test
    fun `returns error on security exception`() {
        val connectivityManager = mockk<android.net.ConnectivityManager>()
        every { connectivityManager.activeNetwork } throws SecurityException("denied")

        val probe = AndroidNetworkVpnProbe(
            context = mockk(relaxed = true),
            connectivityManagerProvider = { connectivityManager },
        )
        assertEquals(VpnProbeOutcome.ERROR, probe.probe())
    }

    @Test
    fun `probe uses injected vpn transport detector`() {
        val connectivityManager = mockk<android.net.ConnectivityManager>()
        val network = mockk<android.net.Network>()
        val capabilities = mockk<NetworkCapabilities>()

        every { connectivityManager.activeNetwork } returns network
        every { connectivityManager.getNetworkCapabilities(network) } returns capabilities

        val probe = AndroidNetworkVpnProbe(
            context = mockk(relaxed = true),
            connectivityManagerProvider = { connectivityManager },
            hasVpnTransport = { true },
        )
        assertEquals(VpnProbeOutcome.VPN_ACTIVE, probe.probe())
    }

    @Test
    fun `returns error on runtime exception`() {
        val connectivityManager = mockk<android.net.ConnectivityManager>()
        every { connectivityManager.activeNetwork } throws IllegalStateException("broken")

        val probe = AndroidNetworkVpnProbe(
            context = mockk(relaxed = true),
            connectivityManagerProvider = { connectivityManager },
        )
        assertEquals(VpnProbeOutcome.ERROR, probe.probe())
    }

    @Test
    fun `returns no vpn when capabilities missing`() {
        val connectivityManager = mockk<android.net.ConnectivityManager>()
        val network = mockk<android.net.Network>()
        every { connectivityManager.activeNetwork } returns network
        every { connectivityManager.getNetworkCapabilities(network) } returns null

        val probe = AndroidNetworkVpnProbe(
            context = mockk(relaxed = true),
            connectivityManagerProvider = { connectivityManager },
        )
        assertEquals(VpnProbeOutcome.NO_VPN, probe.probe())
    }
}
