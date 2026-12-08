package com.example.julioyclaudioproyecto.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.julioyclaudioproyecto.data.model.*
import com.example.julioyclaudioproyecto.repository.AgenciaRepository
import com.example.julioyclaudioproyecto.validation.ActivationValidator
import com.example.julioyclaudioproyecto.validation.OpportunityForm
import com.example.julioyclaudioproyecto.validation.OpportunityValidator
import com.example.julioyclaudioproyecto.validation.OrganizationValidator
import com.example.julioyclaudioproyecto.validation.ResultForm
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private class Snapshot(
    val opps: List<OpportunityView>,
    val activations: List<OpportunityView>,
    val alerts: AlertsData,
    val orgs: List<Organization>,
    val contacts: Map<Int, List<Contact>>,
    val users: List<User>,
    val allUsers: List<User>,
    val regions: List<String>
)

/**
 * ViewModel principal: sesión iniciada, navegación y datos locales.
 * Cada acción revisa el permiso del rol antes de llamar al repositorio, y los formularios
 * se validan aquí (con los validadores) y no en las pantallas.
 */
class AppViewModel(
    private val repo: AgenciaRepository,
    private val io: CoroutineDispatcher = Dispatchers.IO,
    private val deleteFile: (String) -> Unit = { File(it).delete() }
) : ViewModel() {

    companion object {
        val ACTIVATION_STATUSES = listOf(
            OpportunityStatus.PROPUESTA_ENVIADA, OpportunityStatus.EN_ESPERA,
            OpportunityStatus.CONFIRMADA, OpportunityStatus.ACTIVACION_REALIZADA
        ).map { it.name }
    }

    var currentUser by mutableStateOf<User?>(null)
        private set
    var route by mutableStateOf<Route>(Route.Home)
        private set
    var section by mutableStateOf(AppSection.OPORTUNIDADES)

    var filter by mutableStateOf(OppFilter())
        private set
    var opportunities by mutableStateOf<List<OpportunityView>>(emptyList())
        private set
    var activations by mutableStateOf<List<OpportunityView>>(emptyList())
        private set
    var alerts by mutableStateOf(AlertsData())
        private set
    var organizations by mutableStateOf<List<Organization>>(emptyList())
        private set
    var contactsByOrg by mutableStateOf<Map<Int, List<Contact>>>(emptyMap())
        private set
    var users by mutableStateOf<List<User>>(emptyList())
        private set
    var allUsers by mutableStateOf<List<User>>(emptyList())
        private set
    var regions by mutableStateOf<List<String>>(emptyList())
        private set
    var detail by mutableStateOf<OpportunityDetail?>(null)
        private set
    var message by mutableStateOf<String?>(null)
        private set
    var loading by mutableStateOf(false)
        private set

    private val role: UserRole get() = currentUser?.role ?: UserRole.default

    // ---------- Sesión ----------

    /** Inicia la sesión del usuario y carga los datos según su rol. */
    fun start(user: User) {
        currentUser = user
        route = Route.Home
        section = user.role.sections.first()
        filter = OppFilter()
        detail = null
        refreshAll()
    }

    /** Mantiene sincronizado el usuario cuando edita su perfil. */
    fun syncUser(user: User) {
        if (currentUser?.id == user.id) currentUser = user
    }

    /** Limpia el estado al cerrar sesión. */
    fun reset() {
        currentUser = null
        route = Route.Home
        filter = OppFilter()
        opportunities = emptyList()
        activations = emptyList()
        allUsers = emptyList()
        detail = null
    }

    fun consumeMessage() {
        message = null
    }

    fun can(permission: Permission): Boolean = role.can(permission)

    fun canEdit(o: OpportunityView): Boolean {
        val user = currentUser ?: return false
        return role.canEditOpportunity(o.responsibleId, user.id)
    }

    /** Revisa el permiso y avisa si el rol no lo tiene. */
    private fun allowed(permission: Permission): Boolean {
        if (can(permission)) return true
        message = AppException.NotAllowed().message
        return false
    }

    // ---------- Navegación ----------

    fun openDetail(id: Int) {
        detail = null
        route = Route.Detail(id)
        loadDetail(id)
    }

    fun openNew() {
        if (allowed(Permission.CREAR_OPORTUNIDAD)) route = Route.NewOpportunity
    }

    fun openEdit(id: Int) {
        if (detail?.view?.id != id) loadDetail(id)
        route = Route.EditOpportunity(id)
    }

    fun back() {
        val r = route
        if (r is Route.EditOpportunity) {
            route = Route.Detail(r.id)
        } else {
            route = Route.Home
            detail = null
        }
    }

    // ---------- Carga de datos ----------

    fun updateFilter(newFilter: OppFilter) {
        filter = newFilter
        refreshAll()
    }

    /** Recarga todo lo que ve el usuario. El ejecutivo solo recibe sus propias oportunidades. */
    fun refreshAll() {
        val user = currentUser ?: return
        val forced = user.role.forcedResponsible(user.id)
        val f = if (forced != null) filter.copy(responsibleId = forced) else filter
        val loadActivations = user.role.can(Permission.COORDINAR_ACTIVACION)
        val loadUsers = user.role.can(Permission.GESTIONAR_USUARIOS)
        viewModelScope.launch {
            loading = true
            try {
                val data = withContext(io) {
                    Snapshot(
                        opps = repo.opportunities(f),
                        activations = if (loadActivations)
                            repo.opportunities(OppFilter(statusIn = ACTIVATION_STATUSES)) else emptyList(),
                        alerts = repo.alerts(System.currentTimeMillis(), forced),
                        orgs = repo.organizations(),
                        contacts = repo.allContacts().groupBy { it.organizationId },
                        users = repo.users(),
                        allUsers = if (loadUsers) repo.allUsers() else emptyList(),
                        regions = repo.regions()
                    )
                }
                opportunities = data.opps
                activations = data.activations
                alerts = data.alerts
                organizations = data.orgs
                contactsByOrg = data.contacts
                users = data.users
                allUsers = data.allUsers
                regions = data.regions
            } catch (e: Exception) {
                message = "No se pudieron cargar los datos locales"
            } finally {
                loading = false
            }
        }
    }

    private fun loadDetail(id: Int) {
        viewModelScope.launch {
            detail = try {
                withContext(io) { repo.detail(id) }
            } catch (e: Exception) {
                message = "No se pudo abrir la oportunidad"
                null
            }
        }
    }

    /** Ejecuta una escritura en segundo plano, muestra el resultado y refresca los datos. */
    private fun write(oppId: Int?, okMessage: String, block: () -> Unit) {
        viewModelScope.launch {
            message = try {
                withContext(io) { block() }
                okMessage
            } catch (e: AppException) {
                e.message
            } catch (e: Exception) {
                "No se pudo guardar. Intenta nuevamente."
            }
            refreshAll()
            val r = route
            if (oppId != null && r is Route.Detail && r.id == oppId) loadDetail(oppId)
        }
    }

    // ---------- Oportunidades ----------

    /**
     * Valida el formulario y guarda. Devuelve los errores por campo (vacío si se guardó).
     * editingId = null crea una oportunidad nueva.
     */
    fun saveOpportunity(form: OpportunityForm, editingId: Int?): Map<String, String> {
        val user = currentUser ?: return emptyMap()
        val permission = if (editingId == null) Permission.CREAR_OPORTUNIDAD else Permission.EDITAR_OPORTUNIDAD
        if (!allowed(permission)) return emptyMap()
        val result = OpportunityValidator.validate(form)
        val data = result.value ?: return result.errors
        viewModelScope.launch {
            try {
                if (editingId == null) {
                    withContext(io) { repo.createOpportunity(data, user.id) }
                    message = "Oportunidad registrada"
                    route = Route.Home
                    section = AppSection.OPORTUNIDADES
                } else {
                    withContext(io) { repo.updateOpportunity(editingId, data) }
                    message = "Oportunidad actualizada"
                    route = Route.Detail(editingId)
                    loadDetail(editingId)
                }
            } catch (e: Exception) {
                message = "No se pudo guardar la oportunidad"
            }
            refreshAll()
        }
        return emptyMap()
    }

    fun deleteOpportunity(oppId: Int) {
        if (!allowed(Permission.ELIMINAR_OPORTUNIDAD)) return
        viewModelScope.launch {
            try {
                val files = withContext(io) { repo.deleteOpportunity(oppId) }
                files.forEach { runCatching { deleteFile(it) } }
                message = "Oportunidad eliminada"
                route = Route.Home
                detail = null
            } catch (e: Exception) {
                message = "No se pudo eliminar la oportunidad"
            }
            refreshAll()
        }
    }

    // ---------- Detalle: estado, prioridad y responsable ----------

    fun changeStatus(oppId: Int, status: OpportunityStatus) {
        val user = currentUser ?: return
        if (!allowed(Permission.CAMBIAR_ESTADO)) return
        write(oppId, "Estado actualizado") { repo.updateStatus(oppId, status.name, user.id) }
    }

    fun changePriority(oppId: Int, priority: Priority) {
        if (!allowed(Permission.CAMBIAR_ESTADO)) return
        write(oppId, "Prioridad actualizada") { repo.updatePriority(oppId, priority.name) }
    }

    fun assign(oppId: Int, userId: Int) {
        if (!allowed(Permission.ASIGNAR_RESPONSABLE)) return
        write(oppId, "Responsable asignado") { repo.assign(oppId, userId) }
    }

    // ---------- Gestiones (seguimiento) ----------

    /** Registra una gestión y sugiere el siguiente estado. Devuelve errores por campo. */
    fun addFollowUp(
        oppId: Int, type: ActionType, result: String, nextAction: String, nextDateText: String, notes: String
    ): Map<String, String> {
        val user = currentUser ?: return emptyMap()
        if (!allowed(Permission.REGISTRAR_GESTION)) return emptyMap()
        val errors = ActivationValidator.followUp(result, nextAction, nextDateText)
        if (errors.isNotEmpty()) return errors
        val nextDate = Dates.parse(nextDateText)
        val current = detail?.view?.status?.let { OpportunityStatus.from(it) }
        write(oppId, "Gestión registrada") {
            repo.addFollowUp(NewFollowUp(oppId, user.id, type.name, result.trim(), nextAction.trim(), nextDate, notes.trim()))
            if (current != null) {
                StatusRules.suggestAfterAction(type, current)?.let { repo.updateStatus(oppId, it.name, user.id) }
            }
        }
        return emptyMap()
    }

    fun completeNext(followUpId: Int, oppId: Int) =
        write(oppId, "Seguimiento marcado como hecho") { repo.completeNext(followUpId) }

    fun deleteFollowUp(followUpId: Int, oppId: Int) {
        if (!allowed(Permission.REGISTRAR_GESTION)) return
        write(oppId, "Gestión eliminada") { repo.deleteFollowUp(followUpId) }
    }

    // ---------- Gestión de activaciones ----------

    /** Confirma la participación en el evento (pasa a "Participación confirmada"). */
    fun confirmParticipation(oppId: Int) {
        val user = currentUser ?: return
        if (!allowed(Permission.COORDINAR_ACTIVACION)) return
        write(oppId, "Participación confirmada") {
            repo.updateStatus(oppId, OpportunityStatus.CONFIRMADA.name, user.id)
        }
    }

    /** Guarda las condiciones acordadas. Devuelve el error de validación o null. */
    fun updateConditions(oppId: Int, conditions: String): String? {
        if (!allowed(Permission.COORDINAR_ACTIVACION)) return null
        ActivationValidator.conditions(conditions)?.let { return it }
        write(oppId, "Condiciones registradas") { repo.updateConditions(oppId, conditions) }
        return null
    }

    /** Guarda el resultado y marca la activación como realizada. Devuelve errores por campo. */
    fun saveResult(oppId: Int, form: ResultForm): Map<String, String> {
        val user = currentUser ?: return emptyMap()
        if (!allowed(Permission.REGISTRAR_RESULTADO)) return emptyMap()
        val validation = ActivationValidator.result(oppId, form)
        val result = validation.value ?: return validation.errors
        write(oppId, "Resultado registrado") {
            repo.saveResult(result)
            repo.updateStatus(oppId, OpportunityStatus.ACTIVACION_REALIZADA.name, user.id)
        }
        return emptyMap()
    }

    /** Asocia una foto (ya guardada en el almacenamiento interno) como evidencia. */
    fun addEvidence(oppId: Int, filePath: String, description: String): String? {
        if (!allowed(Permission.COORDINAR_ACTIVACION)) {
            runCatching { deleteFile(filePath) }
            return null
        }
        ActivationValidator.evidenceDescription(description)?.let { return it }
        write(oppId, "Evidencia agregada") { repo.addEvidence(oppId, filePath, description) }
        return null
    }

    fun deleteEvidence(evidenceId: Int, oppId: Int) {
        if (!allowed(Permission.COORDINAR_ACTIVACION)) return
        write(oppId, "Evidencia eliminada") {
            repo.deleteEvidence(evidenceId)?.let { runCatching { deleteFile(it) } }
        }
    }

    // ---------- Organizaciones ----------

    fun saveOrganization(
        id: Int?, name: String, type: String, industry: String, commune: String, region: String
    ): Map<String, String> {
        if (!allowed(Permission.GESTIONAR_ORGANIZACIONES)) return emptyMap()
        val errors = OrganizationValidator.organization(name, type, commune, region)
        if (errors.isNotEmpty()) return errors
        val n = name.trim(); val i = industry.trim(); val c = commune.trim(); val r = region.trim()
        if (id == null) write(null, "Organización registrada") { repo.insertOrganization(n, type, i, c, r) }
        else write(null, "Organización actualizada") { repo.updateOrganization(id, n, type, i, c, r) }
        return emptyMap()
    }

    fun deleteOrganization(id: Int) {
        if (!allowed(Permission.ELIMINAR_ORGANIZACIONES)) return
        write(null, "Organización eliminada") { repo.deleteOrganization(id) }
    }

    // ---------- Contactos ----------

    fun saveContact(
        id: Int?, orgId: Int, name: String, title: String, area: String, email: String, phone: String
    ): Map<String, String> {
        if (!allowed(Permission.GESTIONAR_ORGANIZACIONES)) return emptyMap()
        val errors = OrganizationValidator.contact(name, area, email, phone)
        if (errors.isNotEmpty()) return errors
        val n = name.trim(); val t = title.trim(); val e = email.trim(); val p = phone.trim()
        if (id == null) write(null, "Contacto registrado") { repo.insertContact(orgId, n, t, area, e, p) }
        else write(null, "Contacto actualizado") { repo.updateContact(id, n, t, area, e, p) }
        return emptyMap()
    }

    fun deleteContact(id: Int) {
        if (!allowed(Permission.ELIMINAR_ORGANIZACIONES)) return
        write(null, "Contacto eliminado") { repo.deleteContact(id) }
    }

    // ---------- Usuarios (administrador) ----------

    fun changeRole(userId: Int, newRole: UserRole) {
        if (!allowed(Permission.GESTIONAR_USUARIOS)) return
        if (userId == currentUser?.id) {
            message = "No puedes cambiar tu propio rol"
            return
        }
        write(null, "Rol actualizado a ${newRole.label}") { repo.updateRole(userId, newRole) }
    }

    fun setUserActive(userId: Int, active: Boolean) {
        if (!allowed(Permission.GESTIONAR_USUARIOS)) return
        if (userId == currentUser?.id) {
            message = "No puedes desactivar tu propia cuenta"
            return
        }
        write(null, if (active) "Usuario activado" else "Usuario desactivado") { repo.setActive(userId, active) }
    }
}
