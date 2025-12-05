package com.example.bodegaclaude.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.bodegaclaude.data.repository.BodegaRepository

class BodegaViewModelFactory(
    private val repository: BodegaRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BodegaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BodegaViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}