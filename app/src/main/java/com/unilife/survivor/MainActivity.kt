package com.unilife.survivor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.unilife.survivor.data.repository.UniLifeRepository
import com.unilife.survivor.ui.navigation.UniLifeNavGraph
import com.unilife.survivor.ui.theme.UniLifeSurvivorTheme
import com.unilife.survivor.ui.viewmodel.GameViewModel
import com.unilife.survivor.ui.viewmodel.GameViewModelFactory

/**
 * Single-Activity entry point for Jetpack Compose UI.
 * Follows MainActivity structure from Slide 1 and ViewModel instantiation from Slide 3 & Slide 5 (Firebase).
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            UniLifeSurvivorTheme {
                val repository = UniLifeRepository(applicationContext)
                val gameViewModel: GameViewModel = viewModel(
                    factory = GameViewModelFactory(repository)
                )

                UniLifeNavGraph(viewModel = gameViewModel)
            }
        }
    }
}
