package pl.edu.agh.todos.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import pl.edu.agh.todos.data.remote.Todo

/**
 * Encja Room oddzielona od sieciowego DTO Todo (Skrypt 2, Slajd 16).
 */
@Entity(tableName = "todos")
data class TodoEntity(
    @PrimaryKey
    val id: Int,
    val userId: Int,
    val title: String,
    val completed: Boolean
)

fun Todo.toEntity(): TodoEntity = TodoEntity(
    id = todoId,
    userId = userId,
    title = title,
    completed = completed
)
