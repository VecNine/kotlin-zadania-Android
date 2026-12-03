package pl.edu.agh.todos.data.remote

import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Interfejs REST API oparty na Demo_2 z Wykładu 3 (JSONPlaceholder /todos),
 * przepisany z callbacków Call<...> na main-safe funkcje suspend (Skrypt 1, Slajdy 8–9).
 */
interface MyApi {

    /**
     * Nagłówek Cache-Control: no-cache wymusza walidację z serwerem (ETag / 304 Not Modified):
     * - online: OkHttp korzysta z cache HTTP i przy niezmienionych danych otrzymuje 304,
     * - offline (tryb samolotowy): rzuca IOException zamiast zwrócić kopię z dysku.
     */
    @Headers("Cache-Control: no-cache")
    @GET("todos")
    suspend fun getTodos(): List<Todo>

    @GET("todos/{todoId}")
    suspend fun getTodo(
        @Path("todoId") id: Int
    ): Todo

    @GET("todos")
    suspend fun getUserTodos(
        @Query("userId") userId: Int
    ): List<Todo>
}
