package com.mobilecompliancebasics.sdk.continuous

import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [24])
class ContinuousCheckSchedulerMainPosterTest {
    @Test
    fun default_main_poster_can_be_created() {
        ContinuousCheckScheduler()
    }
}
