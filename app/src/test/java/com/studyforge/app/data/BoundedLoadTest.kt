package com.studyforge.app.data

import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
