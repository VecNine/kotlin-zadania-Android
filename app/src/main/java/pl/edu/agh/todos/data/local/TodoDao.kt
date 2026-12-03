package pl.edu.agh.todos.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/**
 * DAO bazy Room stanowiącej Jedno Źródło Prawdy (SSOT) dla UI (Skrypt 2, Slajd 16).
 */
@Dao
interface TodoDao {

    @Query("SELECT * FROM todos ORDER BY id ASC")
    fun observeTodos(): Flow<List<TodoEntity>>

    @Upsert
    suspend fun upsertAll(todos: List<TodoEntity>)

    @Query("DELETE FROM todos WHERE id NOT IN (:ids)")
    suspend fun deleteNotIn(ids: List<Int>)

    @Query("DELETE FROM todos")
    suspend fun deleteAll()

    @Transaction
    suspend fun syncAll(todos: List<TodoEntity>) {
        upsertAll(todos)
        // TODO (Zadanie 2.1): Usuń z lokalnej bazy zadania, które zniknęły z serwera,
        //  zachowując zalety @Upsert (bez kasowania całej tabeli na ślepo):
        //  - jeśli todos.isEmpty() -> wywołaj deleteAll()
        //  - w przeciwnym razie -> wywołaj deleteNotIn(todos.map { it.id })
    }
}
