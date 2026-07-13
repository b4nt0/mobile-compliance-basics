package com.mobilecompliancebasics.sdk.activecall

import android.Manifest
import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [24])
class AndroidActiveCallProbeRobolectricTest {
    @Test
    fun productionProbe_executesDefaultProvidersWithoutPermission() {
        val context: Context = ApplicationProvider.getApplicationContext()
        val outcome = AndroidActiveCallProbe(context).probe()
        assertNotNull(outcome)
    }

    @Test
    fun productionProbe_executesDefaultProvidersWithPermission() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        shadowOf(application).grantPermissions(Manifest.permission.READ_PHONE_STATE)
        val outcome = AndroidActiveCallProbe(application).probe()
        assertNotNull(outcome)
    }
}
