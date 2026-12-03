package pl.edu.agh.todos.data.remote

import com.google.gson.annotations.SerializedName

/**
 * Model DTO z projektu wykładowego Demo_2 (Wykład 3).
 * Adnotacja @SerializedName("id") mapuje klucz JSON "id" na pole todoId
 * i chroni jego nazwę przed obfuskacją R8 w buildzie Release.
 */
data class Todo(
    val userId: Int,
    @SerializedName("id")
    val todoId: Int,
    val title: String,
    val completed: Boolean
)
