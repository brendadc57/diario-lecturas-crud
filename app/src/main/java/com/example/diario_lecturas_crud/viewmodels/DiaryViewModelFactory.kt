package com.example.diario_lecturas_crud.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.diario_lecturas_crud.repository.DiaryRepository

class DiaryViewModelFactory(
    private val repository: DiaryRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return DiaryViewModel(repository) as T
    }
}
