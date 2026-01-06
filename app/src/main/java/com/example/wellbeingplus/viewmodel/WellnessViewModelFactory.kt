package com.example.wellbeingplus.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.wellbeingplus.data.WellnessRepository

class WellnessViewModelFactory(
    private val repository: WellnessRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WellnessViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WellnessViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
