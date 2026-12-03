package pl.edu.agh.todos

import android.app.Application
import androidx.work.Configuration
import pl.edu.agh.todos.core.AppContainer

class MyApp : Application(), Configuration.Provider {

    val appContainer: AppContainer by lazy {
        AppContainer(applicationContext)
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(appContainer.syncWorkerFactory)
            .build()
}
