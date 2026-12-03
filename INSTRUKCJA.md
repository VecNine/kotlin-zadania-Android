# Instrukcja do zadań laboratoryjnych (Lab 3)

Szacowany czas wykonania całości: **~20–25 minut**.  
Projekt startowy kompiluje się od samego początku — możesz uzupełniać i uruchamiać kolejne zadania po kolei. Wszystkie miejsca do uzupełnienia są oznaczone komentarzami `// TODO (Zadanie ...)` w **5 plikach**.

> Warstwa UI (`MainActivity`, `ListFragment` z `repeatOnLifecycle` i `_binding = null`, `RvAdapter`, `formatWorkState`) oraz interfejs `MyApi` (`suspend`) i `SyncWorkerFactory` są już przygotowane, aby skupić się w 100% na dzisiejszych tematach: **OkHttp, obsłudze błędów, atomowym Roomie i WorkManagerze**.

---

## Zadanie 1: OkHttp i podpięcie klienta do Retrofitu
**Plik:** [NetworkClient.kt](app/src/main/java/pl/edu/agh/todos/data/remote/NetworkClient.kt)  
**Temat:** Konfiguracja współdzielonego klienta sieciowego `OkHttpClient` (Slajdy 4–7).

1. **`TODO (Zadanie 1.1a)`** — ustaw poziom logowania `loggingInterceptor.level`:
   - `HttpLoggingInterceptor.Level.BODY`, gdy `BuildConfig.DEBUG` jest `true`,
   - `HttpLoggingInterceptor.Level.NONE` w wersji Release (aby dane nie wyciekały do Logcata).
2. **`TODO (Zadanie 1.1b)`** — w `OkHttpClient.Builder()` skonfiguruj:
   - 4 timeouty (`TimeUnit.SECONDS`):
     - `connectTimeout(15, TimeUnit.SECONDS)`
     - `readTimeout(30, TimeUnit.SECONDS)`
     - `writeTimeout(30, TimeUnit.SECONDS)`
     - `callTimeout(45, TimeUnit.SECONDS)`
   - Cache HTTP (10 MB) w `appContext.cacheDir`:
     - `.cache(Cache(File(appContext.cacheDir, "http_cache"), HTTP_CACHE_SIZE_BYTES))`
   - Application Interceptor (`.addInterceptor { chain -> ... }`), dodany **przed** `loggingInterceptor`, który nadpisze w każdym żądaniu nagłówki przez `.header(...)`:
     - `"Accept"` → `"application/json"`
     - `"User-Agent"` → `"AndroidLab3Todos/1.0"`
3. **`TODO (Zadanie 1.2)`** — w `createApi(...)` podepnij współdzieloną instancję klienta przez `.client(getOkHttpClient(appContext))`.

### Jak sprawdzić Zadanie 1?
Uruchom aplikację na emulatorze z włączoną siecią. Na ekranie pojawi się lista 200 zadań z `/todos`, a w zakładce **Logcat** (filtr: `OkHttp`) zobaczysz nagłówki `Accept`, `User-Agent` oraz treść JSON odpowiedzi.

---

## Zadanie 2: Atomowy Room (SSOT) i obsługa błędów
**Pliki:** [TodoDao.kt](app/src/main/java/pl/edu/agh/todos/data/local/TodoDao.kt), [TodosRepository.kt](app/src/main/java/pl/edu/agh/todos/data/repository/TodosRepository.kt)  
**Temat:** Atomowa synchronizacja w Room (`@Upsert` + `@Transaction`) oraz rozróżnianie wyjątków bez połykania `CancellationException` (Slajdy 12–17).

### Krok 2.1 — Atomowa synchronizacja w `TodoDao.kt`
Otwórz [TodoDao.kt](app/src/main/java/pl/edu/agh/todos/data/local/TodoDao.kt) i uzupełnij **`TODO (Zadanie 2.1)`** w metodzie `@Transaction suspend fun syncAll(todos: List<TodoEntity>)`:
- Po wywołaniu `upsertAll(todos)` usuń rekordy, które zniknęły z serwera:
  - jeśli `todos.isEmpty()`, wywołaj `deleteAll()`,
  - w przeciwnym razie wywołaj `deleteNotIn(todos.map { it.id })`.

### Krok 2.2 — Klasyfikacja błędów w `TodosRepository.kt`
Otwórz [TodosRepository.kt](app/src/main/java/pl/edu/agh/todos/data/repository/TodosRepository.kt) i uzupełnij **`TODO (Zadanie 2.2)`** w funkcji `Exception.toSyncOutcome()`:
- `is CancellationException -> throw this` *(krytyczne: nigdy nie połykaj anulowania korutyny!)*,
- `is IOException -> SyncOutcome.NetworkError("Brak połączenia z internetem")`,
- `is HttpException -> SyncOutcome.HttpError(code(), "Błąd HTTP ${code()}")`,
- `is JsonParseException -> SyncOutcome.UnknownError("Błąd parsowania danych JSON")`,
- `else -> SyncOutcome.UnknownError(message ?: "Nieznany błąd")`.

### Jak sprawdzić Zadanie 2?
1. Uruchom lokalne testy jednostkowe w [SyncOutcomeTest.kt](app/src/test/java/pl/edu/agh/todos/SyncOutcomeTest.kt) (zielona strzałka obok nazwy klasy lub `./gradlew :app:testDebugUnitTest`). Wszystkie **4 testy** powinny przejść.
2. Włącz aplikację z internetem, aby zapisała zadania w Room, a potem włącz **tryb samolotowy** i kliknij **Odśwież**:
   - lista 200 zadań **zostaje** na ekranie (Offline-First / SSOT),
   - na dole pojawia się `Snackbar` z komunikatem `"Brak połączenia z internetem"` *(działa mimo włączonego cache HTTP, ponieważ `MyApi.getTodos()` wysyła `Cache-Control: no-cache`, wymuszając walidację ETag z serwerem)*.

---

## Zadanie 3: WorkManager — synchronizacja w tle
**Pliki:** [SyncWorker.kt](app/src/main/java/pl/edu/agh/todos/work/SyncWorker.kt), [TodosViewModel.kt](app/src/main/java/pl/edu/agh/todos/ui/TodosViewModel.kt)  
**Temat:** Implementacja `SyncWorker` oraz zlecenie unikalnej pracy z `NetworkType.CONNECTED` i `Exponential Backoff` (Slajdy 22–26).

### Krok 3.1 — Implementacja `SyncWorker.kt`
Otwórz [SyncWorker.kt](app/src/main/java/pl/edu/agh/todos/work/SyncWorker.kt):
1. **`TODO (Zadanie 3.1a)`** — w `doWork()` wywołaj `repository.refreshTodos()` i zwróć `mapOutcomeToResult(outcome)`.
2. **`TODO (Zadanie 3.1b)`** — w `mapOutcomeToResult(outcome)` zmapuj wynik:
   - `SyncOutcome.Success` → `Result.success()`
   - `is SyncOutcome.NetworkError` → `Result.retry()`
   - `is SyncOutcome.HttpError` → `Result.retry()` dla kodów `500..599`, `408` i `429`; `Result.failure()` dla pozostałych kodów `4xx`
   - `is SyncOutcome.UnknownError` → `Result.failure()`

### Krok 3.2 — Zlecenie pracy w `TodosViewModel.kt`
Otwórz [TodosViewModel.kt](app/src/main/java/pl/edu/agh/todos/ui/TodosViewModel.kt) i uzupełnij **`TODO (Zadanie 3.2)`** w metodzie `enqueueBackgroundSync()`:
- zbuduj `Constraints` z `NetworkType.CONNECTED`,
- zbuduj `OneTimeWorkRequestBuilder<SyncWorker>()` z `.setConstraints(constraints)` oraz `.setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.SECONDS)`,
- wywołaj `workManager.enqueueUniqueWork(SYNC_WORK_NAME, ExistingWorkPolicy.KEEP, request)`.

### Jak sprawdzić Zadanie 3?
1. Uruchom testy w [SyncWorkerTest.kt](app/src/test/java/pl/edu/agh/todos/SyncWorkerTest.kt) — wszystkie **5 testów** powinno przejść.
2. Przetestuj pełny scenariusz offline na emulatorze:
   - Włącz **tryb samolotowy** i kliknij przycisk **Synchronizuj**.
   - Lista zadań zostaje na ekranie, a status pod przyciskami zatrzymuje się na `WorkManager: Oczekuje na połączenie z siecią...` (`ENQUEUED`).
   - Zamknij aplikację z listy ostatnich aplikacji (*Recents*), wyłącz tryb samolotowy i podejrzyj w Android Studio **App Inspection → Background Task Inspector** (lub uruchom ponownie aplikację): WorkManager sam wzbudzi `SyncWorkera` i zmieni status na `SUCCEEDED` (`Synchronizacja zakończona pomyślnie`).
