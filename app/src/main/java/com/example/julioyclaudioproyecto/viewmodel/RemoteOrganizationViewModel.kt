package com.example.julioyclaudioproyecto.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.julioyclaudioproyecto.data.model.RemoteOrganization
import com.example.julioyclaudioproyecto.repository.RemoteOrganizationRepository
import com.example.julioyclaudioproyecto.remote.RemoteErrors
import kotlinx.coroutines.launch

class RemoteOrganizationViewModel(
    private val repo: RemoteOrganizationRepository = RemoteOrganizationRepository()
) : ViewModel() {

    var items by mutableStateOf<List<RemoteOrganization>>(emptyList())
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
                error = RemoteErrors.describe(e, "No se pudieron cargar las organizaciones")
            } finally {
                loading = false
            }
        }
    }

    fun save(item: RemoteOrganization) {
        viewModelScope.launch {
            error = null
            try {
                if (item.id == null) repo.create(item) else repo.update(item)
                items = repo.getAll()
            } catch (e: Exception) {
                error = RemoteErrors.describe(e, "No se pudo guardar la organización")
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
                error = RemoteErrors.describe(e, "No se pudo eliminar la organización")
            }
        }
    }

    fun clearError() {
        error = null
    }
}
