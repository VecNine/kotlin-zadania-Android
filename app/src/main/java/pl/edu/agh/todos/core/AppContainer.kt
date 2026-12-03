package pl.edu.agh.todos.core

import android.content.Context
import androidx.work.WorkManager
import pl.edu.agh.todos.data.local.AppDatabase
import pl.edu.agh.todos.data.remote.MyApi
import pl.edu.agh.todos.data.remote.NetworkClient
import pl.edu.agh.todos.data.repository.TodosRepository
import pl.edu.agh.todos.work.SyncWorkerFactory

/**
 * Prosty kontener zależności (manual DI) utrzymujący współdzielone instancje
 * wyłącznie w oparciu o applicationContext (bez wycieku referencji do Activity).
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val api: MyApi by lazy {
        NetworkClient.getApi(appContext)
    }

    val database: AppDatabase by lazy {
        AppDatabase.getInstance(appContext)
    }

    val repository: TodosRepository by lazy {
        TodosRepository(
            myApi = api,
            todoDao = database.todoDao()
        )
    }

    val workManager: WorkManager by lazy {
        WorkManager.getInstance(appContext)
    }

    val syncWorkerFactory: SyncWorkerFactory by lazy {
        SyncWorkerFactory(repository)
    }
}
