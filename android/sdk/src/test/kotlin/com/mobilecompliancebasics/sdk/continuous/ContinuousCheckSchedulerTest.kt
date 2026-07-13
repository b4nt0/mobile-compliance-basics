package com.mobilecompliancebasics.sdk.continuous

import com.mobilecompliancebasics.sdk.MCBResult
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class ContinuousCheckSchedulerTest {
    private val scheduler = ContinuousCheckScheduler(
        postToMain = ContinuousCheckScheduler.synchronousPoster(),
    )

    @AfterEach
    fun tearDown() {
        scheduler.stopAll()
    }

    @Test
    fun `invokes callback with check result`() {
        val latch = CountDownLatch(1)
        val results = mutableListOf<Int>()

        scheduler.start(
            check = { MCBResult.MCB_COMPLIANT },
            callback = {
                results.add(it)
                latch.countDown()
            },
            intervalMs = 100L,
        )

        assertTrue(latch.await(2, TimeUnit.SECONDS))
        assertEquals(listOf(MCBResult.MCB_COMPLIANT), results)
    }

    @Test
    fun `stop prevents further callbacks`() {
        val callbackCount = AtomicInteger(0)
        val latch = CountDownLatch(1)

        val check: () -> Int = { MCBResult.MCB_COMPLIANT }

        scheduler.start(
            check = check,
            callback = {
                callbackCount.incrementAndGet()
                if (callbackCount.get() == 1) {
                    scheduler.stop(check)
                    latch.countDown()
                }
            },
            intervalMs = 1000L,
        )

        assertTrue(latch.await(2, TimeUnit.SECONDS))
        Thread.sleep(200)
        assertEquals(1, callbackCount.get())
    }

    @Test
    fun `undefined when interval is invalid`() {
        val latch = CountDownLatch(1)
        var result = MCBResult.MCB_COMPLIANT

        scheduler.start(
            check = { MCBResult.MCB_NON_COMPLIANT },
            callback = {
                result = it
                latch.countDown()
            },
            intervalMs = 0L,
        )

        assertTrue(latch.await(2, TimeUnit.SECONDS))
        assertEquals(MCBResult.MCB_UNDEFINED, result)
    }

    @Test
    fun `maps thrown exceptions to undefined`() {
        val latch = CountDownLatch(1)
        var result = MCBResult.MCB_COMPLIANT

        scheduler.start(
            check = { throw IllegalStateException("boom") },
            callback = {
                result = it
                latch.countDown()
            },
            intervalMs = 100L,
        )

        assertTrue(latch.await(2, TimeUnit.SECONDS))
        assertEquals(MCBResult.MCB_UNDEFINED, result)
    }

    @Test
    fun `does not restart identical running check`() {
        val latch = CountDownLatch(1)
        val check: () -> Int = { MCBResult.MCB_COMPLIANT }
        var replacementCallbackInvoked = false

        scheduler.start(
            check = check,
            callback = { latch.countDown() },
            intervalMs = 1000L,
        )

        assertTrue(latch.await(2, TimeUnit.SECONDS))
        scheduler.start(
            check = check,
            callback = { replacementCallbackInvoked = true },
            intervalMs = 100L,
        )
        Thread.sleep(200)
        assertFalse(replacementCallbackInvoked)
        scheduler.stop(check)
    }
}
