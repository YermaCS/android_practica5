package com.example.moviles_practica5.ViewModel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class TableroViewModelFactory(
    private val application: Application,
    private val filas: Int,
    private val columnas: Int
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TableroViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TableroViewModel(application, filas, columnas) as T
        }
        throw IllegalArgumentException("ViewModel desconocido")
    }
}