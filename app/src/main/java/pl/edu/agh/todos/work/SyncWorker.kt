package pl.edu.agh.todos.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import pl.edu.agh.todos.core.SyncOutcome
import pl.edu.agh.todos.data.repository.TodosRepository

/**
 * Worker wykonujący synchronizację listy Todo w tle (Skrypt 3, Slajd 22).
 * Zależność TodosRepository otrzymuje przez SyncWorkerFactory.
 */
class SyncWorker(
    appContext: Context,
    params: WorkerParameters,
    private val repository: TodosRepository
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        // TODO (Zadanie 3.1a): Wywołaj repository.refreshTodos() i przekaż wynik do mapOutcomeToResult(...).
        //  (Dzięki przepuszczeniu CancellationException w repozytorium anulowanie workera zadziała poprawnie).

        return Result.failure() // Usuń ten blok
    }

    companion object {
        fun mapOutcomeToResult(outcome: SyncOutcome): Result {
            // TODO (Zadanie 3.1b): Zmapuj SyncOutcome na wynik WorkManagera:
            //  - SyncOutcome.Success -> Result.success()
            //  - is SyncOutcome.NetworkError -> Result.retry() (błąd przejściowy)
            //  - is SyncOutcome.HttpError -> Result.retry() dla kodów 500..599, 408 oraz 429;
            //      Result.failure() dla pozostałych kodów 4xx (błędy trwałe)
            //  - is SyncOutcome.UnknownError -> Result.failure()

            return Result.failure() // Usuń ten blok
        }
    }
}
