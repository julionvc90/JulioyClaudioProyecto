package com.example.julioyclaudioproyecto.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.julioyclaudioproyecto.repository.AgenciaRepository
import com.example.julioyclaudioproyecto.local.SessionManager

class ViewModelFactory(
    private val repo: AgenciaRepository,
    private val session: SessionManager
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(AuthViewModel::class.java) -> AuthViewModel(repo, session) as T
        modelClass.isAssignableFrom(AppViewModel::class.java) -> AppViewModel(repo) as T
        else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}
