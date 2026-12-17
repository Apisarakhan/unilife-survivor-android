package com.unilife.survivor.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.unilife.survivor.data.repository.UniLifeRepository

/**
 * ViewModelProvider.Factory for instantiating GameViewModel with its Repository dependency.
 */
class GameViewModelFactory(
    private val repository: UniLifeRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
            return GameViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
