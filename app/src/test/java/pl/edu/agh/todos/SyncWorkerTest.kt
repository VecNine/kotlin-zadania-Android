package pl.edu.agh.todos

import androidx.work.ListenableWorker.Result
import androidx.work.WorkInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pl.edu.agh.todos.core.SyncOutcome
import pl.edu.agh.todos.ui.formatWorkState
import pl.edu.agh.todos.work.SyncWorker

/**
 * Lokalne testy jednostkowe na JVM (bez emulatora), inspirowane Wykładem 3 (Slajd 51).
 * Sprawdzają poprawność rozwiązania Zadania 3.1 (mapowanie SyncOutcome -> Result)
 * oraz pomocniczego formatowania stanów WorkInfo.
 */
class SyncWorkerTest {

    @Test
    fun `success outcome maps to Result success`() {
        assertEquals(Result.success(), SyncWorker.mapOutcomeToResult(SyncOutcome.Success))
    }

    @Test
    fun `network error maps to Result retry`() {
        val result = SyncWorker.mapOutcomeToResult(SyncOutcome.NetworkError("Brak internetu"))
        assertEquals(Result.retry(), result)
    }

    @Test
    fun `transient http codes 5xx 408 429 map to Result retry`() {
        assertEquals(Result.retry(), SyncWorker.mapOutcomeToResult(SyncOutcome.HttpError(503, "Unavailable")))
        assertEquals(Result.retry(), SyncWorker.mapOutcomeToResult(SyncOutcome.HttpError(408, "Timeout")))
        assertEquals(Result.retry(), SyncWorker.mapOutcomeToResult(SyncOutcome.HttpError(429, "Rate limit")))
    }

    @Test
    fun `permanent http 4xx and unknown errors map to Result failure`() {
        assertEquals(Result.failure(), SyncWorker.mapOutcomeToResult(SyncOutcome.HttpError(404, "Not found")))
        assertEquals(Result.failure(), SyncWorker.mapOutcomeToResult(SyncOutcome.HttpError(401, "Unauthorized")))
        assertEquals(Result.failure(), SyncWorker.mapOutcomeToResult(SyncOutcome.UnknownError("HTML captive portal")))
    }

    @Test
    fun `formatWorkState handles all WorkInfo states cleanly`() {
        val enqueuedInitial = formatWorkState(WorkInfo.State.ENQUEUED, 0)
        val enqueuedRetry = formatWorkState(WorkInfo.State.ENQUEUED, 2)
        val statuses = listOf(
            formatWorkState(null, 0),
            enqueuedInitial,
            enqueuedRetry,
            formatWorkState(WorkInfo.State.RUNNING, 0),
            formatWorkState(WorkInfo.State.SUCCEEDED, 0),
            formatWorkState(WorkInfo.State.FAILED, 0),
            formatWorkState(WorkInfo.State.CANCELLED, 0),
            formatWorkState(WorkInfo.State.BLOCKED, 0)
        )

        assertTrue(statuses.all { it.isNotBlank() })
        assertNotEquals(enqueuedInitial, enqueuedRetry)
        assertTrue(enqueuedRetry.contains("#2"))
        assertEquals(statuses.size, statuses.toSet().size)
    }
}
