package pl.edu.agh.todos

import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.CancellationException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pl.edu.agh.todos.core.SyncOutcome
import pl.edu.agh.todos.data.remote.Todo
import pl.edu.agh.todos.data.repository.toSyncOutcome
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

/**
 * Lokalne testy jednostkowe na JVM (bez emulatora), inspirowane Wykładem 3 (Slajd 51).
 * Sprawdzają poprawność rozwiązania Zadania 2.2 (klasyfikacja błędów + CancellationException).
 */
class SyncOutcomeTest {

    @Test(expected = CancellationException::class)
    fun `cancellationException must be rethrown and never swallowed`() {
        CancellationException("Widok zamknięty").toSyncOutcome()
    }

    @Test
    fun `ioException maps to NetworkError`() {
        val outcome = IOException("Brak sieci").toSyncOutcome()
        assertTrue(outcome is SyncOutcome.NetworkError)
    }

    @Test
    fun `httpException preserves status code`() {
        val response = Response.error<List<Todo>>(
            404,
            "Not Found".toResponseBody("text/plain".toMediaType())
        )
        val outcome = HttpException(response).toSyncOutcome()
        assertTrue(outcome is SyncOutcome.HttpError)
        assertEquals(404, (outcome as SyncOutcome.HttpError).code)
    }

    @Test
    fun `jsonParseException maps to UnknownError`() {
        val outcome = JsonSyntaxException("Unexpected HTML '<'").toSyncOutcome()
        assertTrue(outcome is SyncOutcome.UnknownError)
    }
}
