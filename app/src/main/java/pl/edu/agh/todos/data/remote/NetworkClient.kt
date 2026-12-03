package pl.edu.agh.todos.data.remote

import android.content.Context
import okhttp3.Cache
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import pl.edu.agh.todos.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Współdzielony singleton warstwy sieciowej (Skrypt 1, Slajdy 4–8).
 * Zamiast tworzyć nowego klienta HTTP w Activity przy każdym obrocie ekranu (jak w Demo_2),
 * utrzymujemy jedną instancję OkHttpClient współdzielącą ConnectionPool i Dispatcher.
 */
object NetworkClient {

    private const val BASE_URL = "https://jsonplaceholder.typicode.com/"
    private const val HTTP_CACHE_SIZE_BYTES = 10L * 1024L * 1024L // 10 MB

    @Volatile
    private var okHttpClient: OkHttpClient? = null

    @Volatile
    private var api: MyApi? = null

    fun getOkHttpClient(context: Context): OkHttpClient {
        return okHttpClient ?: synchronized(this) {
            okHttpClient ?: createOkHttpClient(context.applicationContext).also {
                okHttpClient = it
            }
        }
    }

    fun getApi(context: Context): MyApi {
        return api ?: synchronized(this) {
            api ?: createApi(context.applicationContext).also {
                api = it
            }
        }
    }

    private fun createOkHttpClient(appContext: Context): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            redactHeader("Authorization")
            level = HttpLoggingInterceptor.Level.NONE
            // TODO (Zadanie 1.1a): Ustaw poziom logowania wyłącznie dla wersji Debug:
            //  if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
        }

        return OkHttpClient.Builder()
            // TODO (Zadanie 1.1b): Skonfiguruj klienta OkHttp (Skrypt 1, Slajdy 6–7):
            //  1. Timeouty (TimeUnit.SECONDS): connect 15s, read 30s, write 30s, call 45s.
            //  2. Cache HTTP (.cache(...)) o rozmiarze HTTP_CACHE_SIZE_BYTES w File(appContext.cacheDir, "http_cache").
            //  3. Application Interceptor (.addInterceptor { chain -> ... }) nadpisujący nagłówki (.header(...)):
            //     - "Accept" -> "application/json"
            //     - "User-Agent" -> "AndroidLab3Todos/1.0"
            //     (Dodaj go PRZED loggingInterceptor, żeby nagłówki były widoczne w Logcacie!)
    }

    private fun createApi(appContext: Context): MyApi {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            // TODO (Zadanie 1.2): Podłącz współdzieloną instancję OkHttpClient metodą:
            //  .client(getOkHttpClient(appContext))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MyApi::class.java)
    }
}
