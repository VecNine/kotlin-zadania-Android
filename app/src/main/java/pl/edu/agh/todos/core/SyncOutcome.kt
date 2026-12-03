package pl.edu.agh.todos.core

/**
 * Zamknięty kontrakt wyniku synchronizacji (Skrypt 2, Slajd 14 + Wykład 3, Slajd 30).
 * Wykorzystywany zarówno przez TodosViewModel, jak i SyncWorker.
 */
sealed interface SyncOutcome {
    data object Success : SyncOutcome
    data class NetworkError(val message: String) : SyncOutcome
    data class HttpError(val code: Int, val message: String) : SyncOutcome
    data class UnknownError(val message: String) : SyncOutcome
}
