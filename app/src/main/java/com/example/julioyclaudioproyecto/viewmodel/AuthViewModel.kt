package com.example.julioyclaudioproyecto.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.julioyclaudioproyecto.repository.AgenciaRepository
import com.example.julioyclaudioproyecto.local.SessionManager
import com.example.julioyclaudioproyecto.data.model.User
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AuthViewModel(
    private val repo: AgenciaRepository,
    private val session: SessionManager,
    private val io: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    var user by mutableStateOf<User?>(null)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    var loading by mutableStateOf(true)
        private set

    init {
        viewModelScope.launch {
            val id = session.userId()
            user = if (id != -1) withContext(io) { repo.getUser(id) } else null
            loading = false
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            error = "Completa correo y contraseña"
            return
        }
        viewModelScope.launch {
            val found = withContext(io) { repo.login(email.trim(), password) }
            if (found == null) {
                error = "Credenciales incorrectas"
            } else {
                session.save(found.id)
                error = null
                user = found
            }
        }
    }

    fun logout() {
        session.clear()
        user = null
        error = null
    }
}
