package pl.edu.agh.todos.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import pl.edu.agh.todos.core.SyncOutcome
import pl.edu.agh.todos.data.repository.TodosRepository
import pl.edu.agh.todos.work.SyncWorker
import java.util.concurrent.TimeUnit

class TodosViewModel(
    private val repository: TodosRepository,
    private val workManager: WorkManager
) : ViewModel() {

    private val _isRefreshing = MutableStateFlow(false)
    private val _refreshError = MutableStateFlow<String?>(null)

    val uiState: StateFlow<TodosUiState> = combine(
        repository.todosFlow,
        _isRefreshing,
        _refreshError,
        workManager.getWorkInfosForUniqueWorkFlow(SYNC_WORK_NAME)
    ) { items, isRefreshing, refreshError, workInfos ->
        val latestWork = workInfos.firstOrNull()
        TodosUiState(
            items = items,
            isRefreshing = isRefreshing,
            refreshError = refreshError,
            workStatusText = formatWorkState(
                state = latestWork?.state,
                runAttemptCount = latestWork?.runAttemptCount ?: 0
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TodosUiState()
    )

    init {
        refreshNow()
    }

    fun refreshNow() {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                when (val outcome = repository.refreshTodos()) {
                    SyncOutcome.Success -> _refreshError.value = null
                    is SyncOutcome.NetworkError -> _refreshError.value = outcome.message
                    is SyncOutcome.HttpError -> _refreshError.value = outcome.message
                    is SyncOutcome.UnknownError -> _refreshError.value = outcome.message
                }
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun onErrorConsumed() {
        _refreshError.value = null
    }

    fun enqueueBackgroundSync() {
        // TODO (Zadanie 3.2): Zleć jednorazową synchronizację w tle (Skrypt 3, Slajdy 23 i 26):
        //  1. Zbuduj Constraints z NetworkType.CONNECTED
        //  2. Zbuduj OneTimeWorkRequestBuilder<SyncWorker>() z:
        //     - .setConstraints(constraints)
        //     - .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.SECONDS)
        //  3. Wywołaj workManager.enqueueUniqueWork(SYNC_WORK_NAME, ExistingWorkPolicy.KEEP, request)
    }

    class Factory(
        private val repository: TodosRepository,
        private val workManager: WorkManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(TodosViewModel::class.java)) {
                "Nieznany ViewModel: ${modelClass.name}"
            }
            return TodosViewModel(repository, workManager) as T
        }
    }

    companion object {
        const val SYNC_WORK_NAME = "sync_todos_unique"
    }
}

internal fun formatWorkState(state: WorkInfo.State?, runAttemptCount: Int): String {
    return when (state) {
        null -> "Brak zaplanowanej synchronizacji"
        WorkInfo.State.ENQUEUED -> {
            if (runAttemptCount > 0) {
                "Oczekuje na ponowną próbę (#$runAttemptCount)"
            } else {
                "Oczekuje na połączenie z siecią..."
            }
        }
        WorkInfo.State.RUNNING -> "Synchronizowanie zadań..."
        WorkInfo.State.SUCCEEDED -> "Synchronizacja zakończona pomyślnie"
        WorkInfo.State.FAILED -> "Błąd synchronizacji (błąd trwały)"
        WorkInfo.State.CANCELLED -> "Synchronizacja anulowana"
        WorkInfo.State.BLOCKED -> "Synchronizacja zablokowana"
    }
}
