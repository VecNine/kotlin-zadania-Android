package pl.edu.agh.todos.work

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import pl.edu.agh.todos.data.repository.TodosRepository

/**
 * Własna fabryka workerów wstrzykująca TodosRepository do SyncWorkera (Skrypt 3, Slajd 24).
 * Dla innych klas workerów zwraca null (delegacja do domyślnej fabryki WorkManagera).
 */
class SyncWorkerFactory(
    private val repository: TodosRepository
) : WorkerFactory() {

    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters
    ): ListenableWorker? {
        return when (workerClassName) {
            SyncWorker::class.java.name -> SyncWorker(appContext, workerParameters, repository)
            else -> null
        }
    }
}
