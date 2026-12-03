package pl.edu.agh.todos.data.repository

import com.google.gson.JsonParseException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import pl.edu.agh.todos.core.SyncOutcome
import pl.edu.agh.todos.data.local.TodoDao
import pl.edu.agh.todos.data.local.TodoEntity
import pl.edu.agh.todos.data.local.toEntity
import pl.edu.agh.todos.data.remote.MyApi
import retrofit2.HttpException
import java.io.IOException

/**
 * Repozytorium spinające warstwę sieciową (MyApi) z lokalną bazą Room (TodoDao)
 * w architekturze Offline-First (Skrypt 2, Slajdy 15–17).
 */
class TodosRepository(
    private val myApi: MyApi,
    private val todoDao: TodoDao
) {

    val todosFlow: Flow<List<TodoEntity>> = todoDao.observeTodos()

    suspend fun refreshTodos(): SyncOutcome {
        return try {
            val remoteTodos = myApi.getTodos()
            val entities = remoteTodos.map { it.toEntity() }
            todoDao.syncAll(entities)
            SyncOutcome.Success
        } catch (e: Exception) {
            e.toSyncOutcome()
        }
    }
}

internal fun Exception.toSyncOutcome(): SyncOutcome {
    // TODO (Zadanie 2.2): Zaimplementuj klasyfikację wyjątków (Skrypt 2, Slajdy 12–14):
    //  1. CancellationException -> rzuć dalej (`throw this`), aby nie złamać anulowania korutyn!
    //  2. IOException -> SyncOutcome.NetworkError("Brak połączenia z internetem")
    //  3. HttpException -> SyncOutcome.HttpError(code(), "Błąd HTTP ${code()}")
    //  4. JsonParseException -> SyncOutcome.UnknownError("Błąd parsowania danych JSON")
    //  5. else -> SyncOutcome.UnknownError(message ?: "Nieznany błąd")

     return SyncOutcome.UnknownError(message ?: "Nieobsłużony błąd (uzupełnij TODO 2.2)") // Usuń ten blok
}
