package com.example.julioyclaudioproyecto.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.julioyclaudioproyecto.data.model.AppException
import com.example.julioyclaudioproyecto.data.model.User
import com.example.julioyclaudioproyecto.local.SessionManager
import com.example.julioyclaudioproyecto.repository.AgenciaRepository
import com.example.julioyclaudioproyecto.validation.AuthValidator
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

/** Pantallas previas al ingreso. */
enum class AuthScreen { LOGIN, REGISTER, RECOVER }

/** Paso de la recuperación de contraseña. */
enum class RecoveryStep { EMAIL, CODE }

/**
 * Maneja la sesión: login, registro, recuperación de contraseña y edición de perfil.
 * Valida con AuthValidator (fuera de la UI) y traduce las excepciones a mensajes para el usuario.
 */
class AuthViewModel(
    private val repo: AgenciaRepository,
    private val session: SessionManager,
    private val io: CoroutineDispatcher = Dispatchers.IO,
    private val codeGenerator: () -> String = { Random.nextInt(100_000, 1_000_000).toString() }
) : ViewModel() {

    var user by mutableStateOf<User?>(null)
        private set
    var loading by mutableStateOf(true)
        private set
    var busy by mutableStateOf(false)
        private set
    var screen by mutableStateOf(AuthScreen.LOGIN)
        private set

    /** Error general del formulario (credenciales, correo repetido, etc.). */
    var error by mutableStateOf<String?>(null)
        private set

    /** Errores por campo: clave del campo -> mensaje. */
    var fieldErrors by mutableStateOf<Map<String, String>>(emptyMap())
        private set

    /** Mensajes informativos (operación exitosa). */
    var info by mutableStateOf<String?>(null)
        private set

    var recoveryStep by mutableStateOf(RecoveryStep.EMAIL)
        private set
    var recoveryEmail by mutableStateOf("")
        private set
    private var recoveryCode: String? = null

    init {
        viewModelScope.launch {
            val id = session.userId()
            user = if (id != -1) runCatching { withContext(io) { repo.getUser(id) } }.getOrNull() else null
            loading = false
        }
    }

    fun goTo(target: AuthScreen) {
        screen = target
        clearMessages()
        recoveryStep = RecoveryStep.EMAIL
        recoveryCode = null
    }

    fun clearMessages() {
        error = null
        fieldErrors = emptyMap()
    }

    fun consumeInfo() {
        info = null
    }

    /** Ejecuta una operación en segundo plano y captura los errores conocidos. */
    private fun run(block: suspend () -> Unit) {
        viewModelScope.launch {
            busy = true
            error = null
            try {
                block()
            } catch (e: AppException) {
                error = e.message
            } catch (e: Exception) {
                error = "Ocurrió un error inesperado. Intenta nuevamente"
            } finally {
                busy = false
            }
        }
    }

    private fun validate(errors: Map<String, String>): Boolean {
        fieldErrors = errors
        if (errors.isNotEmpty()) error = null
        return errors.isEmpty()
    }

    fun login(email: String, password: String) {
        if (!validate(AuthValidator.login(email, password))) return
        run {
            val found = withContext(io) { repo.login(email.trim(), password) }
            session.save(found.id)
            user = found
        }
    }

    fun register(name: String, email: String, password: String, confirm: String, zone: String, phone: String) {
        if (!validate(AuthValidator.register(name, email, password, confirm, zone, phone))) return
        run {
            val created = withContext(io) { repo.register(name, email, password, zone, phone) }
            session.save(created.id)
            user = created
            info = "Cuenta creada. Tu rol inicial es ${created.role.label}"
        }
    }

    /** Paso 1: comprueba el correo y genera un código (simulado, no se envía un correo real). */
    fun requestRecovery(email: String) {
        if (!validate(AuthValidator.recoveryEmail(email))) return
        run {
            val exists = withContext(io) { repo.emailExists(email) }
            if (!exists) throw AppException.UserNotFound()
            val code = codeGenerator()
            recoveryCode = code
            recoveryEmail = email.trim()
            recoveryStep = RecoveryStep.CODE
            info = "Código de verificación (simulado): $code"
        }
    }

    /** Paso 2: valida el código y guarda la nueva contraseña. */
    fun resetPassword(code: String, password: String, confirm: String) {
        if (!validate(AuthValidator.resetPassword(code, password, confirm))) return
        run {
            if (code.trim() != recoveryCode) throw AppException.InvalidResetCode()
            withContext(io) { repo.resetPassword(recoveryEmail, password) }
            goTo(AuthScreen.LOGIN)
            info = "Contraseña actualizada. Ya puedes ingresar"
        }
    }

    fun updateProfile(name: String, email: String, zone: String, phone: String) {
        val current = user ?: return
        if (!validate(AuthValidator.profile(name, email, zone, phone))) return
        run {
            user = withContext(io) { repo.updateProfile(current.id, name, email, zone, phone) }
            info = "Perfil actualizado"
        }
    }

    /** Devuelve true si la validación pasó (el diálogo puede cerrarse al terminar). */
    fun changePassword(currentPassword: String, password: String, confirm: String): Boolean {
        val current = user ?: return false
        if (!validate(AuthValidator.changePassword(currentPassword, password, confirm))) return false
        run {
            withContext(io) { repo.changePassword(current.id, currentPassword, password) }
            info = "Contraseña actualizada"
        }
        return true
    }

    fun updatePhoto(path: String?) {
        val current = user ?: return
        run {
            withContext(io) { repo.updatePhoto(current.id, path) }
            user = current.copy(photoPath = path)
            info = if (path == null) "Foto eliminada" else "Foto de perfil actualizada"
        }
    }

    fun logout() {
        session.clear()
        user = null
        goTo(AuthScreen.LOGIN)
    }
}
