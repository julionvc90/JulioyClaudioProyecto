package com.example.julioyclaudioproyecto.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.julioyclaudioproyecto.data.model.RemoteOpportunity
import com.example.julioyclaudioproyecto.repository.RemoteOpportunityRepository
import com.example.julioyclaudioproyecto.remote.RemoteErrors
import kotlinx.coroutines.launch

class RemoteOpportunityViewModel(
    private val repo: RemoteOpportunityRepository = RemoteOpportunityRepository()
) : ViewModel() {

    var items by mutableStateOf<List<RemoteOpportunity>>(emptyList())
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun load() {
        viewModelScope.launch {
            loading = true
            error = null
            try {
                items = repo.getAll()
            } catch (e: Exception) {
                error = RemoteErrors.describe(e, "No se pudieron cargar las oportunidades")
            } finally {
                loading = false
            }
        }
    }

    fun save(item: RemoteOpportunity) {
        viewModelScope.launch {
            error = null
            try {
                if (item.id == null) repo.create(item) else repo.update(item)
                items = repo.getAll()
            } catch (e: Exception) {
                error = RemoteErrors.describe(e, "No se pudo guardar la oportunidad")
            }
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch {
            error = null
            try {
                repo.delete(id)
                items = items.filter { it.id != id }
            } catch (e: Exception) {
                error = RemoteErrors.describe(e, "No se pudo eliminar la oportunidad")
            }
        }
    }

    fun clearError() {
        error = null
    }
}
