package com.studyforge.app.data

import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import java.util.concurrent.atomic.AtomicBoolean
import org.junit.Test

class BoundedLoadTest {
    @Test fun successfulLoadReturnsValue() = runBlocking {
        val result = BoundedLoad.run(1_000L, "timed out") { "ready" }
        assertTrue(result is BoundedLoad.Result.Success)
        assertEquals("ready", (result as BoundedLoad.Result.Success).value)
    }

    @Test fun slowLoadReturnsVisibleFailureInsteadOfPermanentLoading() = runBlocking {
        val result = BoundedLoad.run(20L, "loading took too long") {
            delay(250L)
            "too late"
        }
        assertTrue(result is BoundedLoad.Result.Failure)
        assertEquals("loading took too long", (result as BoundedLoad.Result.Failure).message)
    }

    @Test fun timeoutCancelsTheInFlightLoader() = runBlocking {
        val loaderCancelled = AtomicBoolean(false)
        val result = BoundedLoad.run(20L, "loading took too long") {
            try {
                delay(5_000L)
                "too late"
            } finally {
                loaderCancelled.set(true)
            }
        }

        assertTrue(result is BoundedLoad.Result.Failure)
        assertEquals("loading took too long", (result as BoundedLoad.Result.Failure).message)
        assertTrue("A timed-out payload read must be cancelled, not left running.", loaderCancelled.get())
    }

    @Test fun loaderExceptionBecomesVisibleFailure() = runBlocking {
        val result = BoundedLoad.run(1_000L, "timed out") {
            throw IllegalStateException("database read failed")
        }

        assertTrue(result is BoundedLoad.Result.Failure)
        assertEquals("database read failed", (result as BoundedLoad.Result.Failure).message)
    }

    @Test fun blankLoaderExceptionUsesSafeFallbackMessage() = runBlocking {
        val result = BoundedLoad.run(1_000L, "timed out") {
            throw IllegalStateException("   ")
        }

        assertTrue(result is BoundedLoad.Result.Failure)
        assertEquals("Unable to load data.", (result as BoundedLoad.Result.Failure).message)
    }

    @Test fun nonPositiveTimeoutIsRejected() {
        try {
            runBlocking { BoundedLoad.run(0L, "timed out") { "never" } }
            fail("A non-positive timeout must be rejected before starting a load.")
        } catch (expected: IllegalArgumentException) {
            assertEquals("timeoutMillis must be positive.", expected.message)
        }
    }

    @Test fun callerCancellationIsNotConvertedIntoLoadFailure() = runBlocking {
        val job = launch {
            BoundedLoad.run(10_000L, "timed out") {
                delay(60_000L)
                "unreachable"
            }
        }
        delay(20L)
        job.cancelAndJoin()
        assertTrue(job.isCancelled)
    }
}
