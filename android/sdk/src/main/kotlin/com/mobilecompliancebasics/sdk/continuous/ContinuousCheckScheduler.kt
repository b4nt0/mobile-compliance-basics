package com.mobilecompliancebasics.sdk.continuous

import android.os.Handler
import android.os.Looper
import java.util.concurrent.Executors
import java.util.concurrent.Future
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

class ContinuousCheckScheduler(
    private val postToMain: (Runnable) -> Unit = defaultMainPoster(),
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "mcb-continuous-check").apply { isDaemon = true }
    }

    @Volatile
    private var scheduledFuture: Future<*>? = null

    private val checkInProgress = AtomicBoolean(false)

    @Volatile
    private var activeCheck: (() -> Int)? = null

    fun start(
        check: () -> Int,
        callback: (Int) -> Unit,
        intervalMs: Long,
    ) {
        if (intervalMs <= 0L) {
            postResult(callback, com.mobilecompliancebasics.sdk.MCBResult.MCB_UNDEFINED)
            return
        }

        synchronized(this) {
            if (activeCheck === check && scheduledFuture?.isDone == false) {
                return
            }
            stopInternal()
            activeCheck = check
            scheduledFuture = executor.submit {
                runLoop(check, callback, intervalMs)
            }
        }
    }

    fun stop(check: () -> Int) {
        synchronized(this) {
            if (activeCheck === check) {
                stopInternal()
            }
        }
    }

    fun stopAll() {
        synchronized(this) {
            stopInternal()
        }
    }

    internal fun isRunning(check: () -> Int): Boolean =
        synchronized(this) {
            activeCheck === check && scheduledFuture?.isDone == false
        }

    private fun stopInternal() {
        scheduledFuture?.cancel(true)
        scheduledFuture = null
        activeCheck = null
        checkInProgress.set(false)
    }

    private fun runLoop(
        check: () -> Int,
        callback: (Int) -> Unit,
        intervalMs: Long,
    ) {
        var nextScheduledAt = clock()

        while (!Thread.currentThread().isInterrupted) {
            if (activeCheck !== check) {
                return
            }

            val now = clock()
            if (now >= nextScheduledAt) {
                if (checkInProgress.compareAndSet(false, true)) {
                    try {
                        val result = check()
                        postResult(callback, result)
                    } catch (_: Exception) {
                        postResult(callback, com.mobilecompliancebasics.sdk.MCBResult.MCB_UNDEFINED)
                    } finally {
                        checkInProgress.set(false)
                    }
                }
                nextScheduledAt = now + intervalMs
            }

            try {
                TimeUnit.MILLISECONDS.sleep(50L)
            } catch (_: InterruptedException) {
                Thread.currentThread().interrupt()
                return
            }
        }
    }

    private fun postResult(callback: (Int) -> Unit, result: Int) {
        postToMain(Runnable { callback(result) })
    }

    internal companion object {
        fun synchronousPoster(): (Runnable) -> Unit = { runnable -> runnable.run() }

        fun defaultMainPoster(): (Runnable) -> Unit {
            val handler = try {
                Handler(Looper.getMainLooper())
            } catch (_: RuntimeException) {
                Handler(createTestLooper())
            }
            return { runnable -> handler.post(runnable) }
        }

        private fun createTestLooper(): Looper {
            if (Looper.myLooper() == null) {
                Looper.prepare()
            }
            return Looper.myLooper()!!
        }
    }
}
