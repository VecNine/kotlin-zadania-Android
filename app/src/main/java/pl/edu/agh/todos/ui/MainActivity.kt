package pl.edu.agh.todos.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import pl.edu.agh.todos.databinding.ActivityMainBinding

/**
 * Pojedyncza aktywność hostująca ListFragment w stylu Demo_3 z Wykładu 3,
 * wykorzystująca ViewBinding zgodnie ze slajdem 38 prezentacji Kotlin 2026.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}
