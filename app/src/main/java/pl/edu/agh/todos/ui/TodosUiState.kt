package pl.edu.agh.todos.ui

import pl.edu.agh.todos.data.local.TodoEntity

/**
 * Stan UI dla architektury Offline-First (Skrypt 2, Slajd 18).
 * Dane z Rooma (items) są rozdzielone od flag odświeżania i błędu,
 * dzięki czemu awaria sieci nie zasłania wcześniej pobranej listy offline.
 */
data class TodosUiState(
    val items: List<TodoEntity> = emptyList(),
    val isRefreshing: Boolean = false,
    val refreshError: String? = null,
    val workStatusText: String = "Brak zaplanowanej synchronizacji"
)
