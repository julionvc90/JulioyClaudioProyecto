package com.example.julioyclaudioproyecto.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.julioyclaudioproyecto.repository.AgenciaRepository
import com.example.julioyclaudioproyecto.data.model.*
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private class Snapshot(
    val opps: List<OpportunityView>,
    val alerts: AlertsData,
    val orgs: List<Organization>,
    val contacts: Map<Int, List<Contact>>,
    val users: List<User>,
    val regions: List<String>
)

/** ViewModel principal: maneja la sesión, la navegación y los datos de la app. */
class AppViewModel(
    private val repo: AgenciaRepository,
    private val io: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    var currentUser by mutableStateOf<User?>(null)
        private set
    var route by mutableStateOf<Route>(Route.Home)
        private set
    var tab by mutableStateOf(0)

    var filter by mutableStateOf(OppFilter())
        private set
    var opportunities by mutableStateOf<List<OpportunityView>>(emptyList())
        private set
    var alerts by mutableStateOf(AlertsData())
        private set
    var organizations by mutableStateOf<List<Organization>>(emptyList())
        private set
    var contactsByOrg by mutableStateOf<Map<Int, List<Contact>>>(emptyMap())
        private set
    var users by mutableStateOf<List<User>>(emptyList())
        private set
    var regions by mutableStateOf<List<String>>(emptyList())
        private set
    var detail by mutableStateOf<OpportunityDetail?>(null)
        private set
    var message by mutableStateOf<String?>(null)
        private set

    /** Inicia la sesión del usuario y carga los datos de la pantalla principal. */
    fun start(user: User) {
        currentUser = user
        route = Route.Home
        tab = 0
        filter = OppFilter()
        detail = null
        refreshAll()
    }

    /** Limpia el estado al cerrar sesión. */
    fun reset() {
        currentUser = null
        route = Route.Home
        tab = 0
        filter = OppFilter()
        opportunities = emptyList()
        detail = null
    }

    /** Marca como mostrado el mensaje actual (Toast). */
    fun consumeMessage() {
        message = null
    }

    /** Navega al detalle de una oportunidad. */
    fun openDetail(id: Int) {
        detail = null
        route = Route.Detail(id)
        loadDetail(id)
    }

    /** Navega al formulario para crear una oportunidad. */
    fun openNew() {
        route = Route.NewOpportunity
    }

    /** Navega al formulario para editar una oportunidad existente. */
    fun openEdit(id: Int) {
        if (detail?.view?.id != id) loadDetail(id)
        route = Route.EditOpportunity(id)
    }

    /** Vuelve a la pantalla anterior. */
    fun back() {
        val r = route
        if (r is Route.EditOpportunity) {
            route = Route.Detail(r.id)
        } else {
            route = Route.Home
            detail = null
        }
    }

    /** Aplica un nuevo filtro al listado de oportunidades. */
    fun updateFilter(newFilter: OppFilter) {
        filter = newFilter
        refreshAll()
    }

    /** Recarga oportunidades, alertas, organizaciones, contactos, usuarios y regiones. */
    fun refreshAll() {
        if (currentUser == null) return
        val f = filter
        viewModelScope.launch {
            val data = withContext(io) {
                Snapshot(
                    opps = repo.opportunities(f),
                    alerts = repo.alerts(System.currentTimeMillis()),
                    orgs = repo.organizations(),
                    contacts = repo.allContacts().groupBy { it.organizationId },
                    users = repo.users(),
                    regions = repo.regions()
                )
            }
            opportunities = data.opps
            alerts = data.alerts
            organizations = data.orgs
            contactsByOrg = data.contacts
            users = data.users
            regions = data.regions
        }
    }

    /** Carga el detalle completo de una oportunidad. */
    private fun loadDetail(id: Int) {
        viewModelScope.launch {
            detail = withContext(io) { repo.detail(id) }
        }
    }

    /** Ejecuta una escritura en segundo plano, muestra el mensaje y refresca los datos. */
    private fun write(oppId: Int?, okMessage: String, block: () -> Unit) {
        viewModelScope.launch {
            val ok = withContext(io) { runCatching { block() }.isSuccess }
            message = if (ok) okMessage else "No se pudo guardar. Intenta nuevamente."
            refreshAll()
            val r = route
            if (oppId != null && r is Route.Detail && r.id == oppId) loadDetail(oppId)
        }
    }

    /** Registra una nueva oportunidad junto a su evento. */
    fun createOpportunity(data: NewOpportunity) {
        val user = currentUser ?: return
        viewModelScope.launch {
            val id = withContext(io) {
                runCatching { repo.createOpportunity(data, user.id) }.getOrNull()
            }
            if (id == null) {
                message = "No se pudo registrar la oportunidad"
            } else {
                message = "Oportunidad registrada"
                route = Route.Home
                tab = 0
                refreshAll()
            }
        }
    }

    /** Actualiza los datos de una oportunidad y su evento. */
    fun updateOpportunity(oppId: Int, data: NewOpportunity) {
        viewModelScope.launch {
            val ok = withContext(io) { runCatching { repo.updateOpportunity(oppId, data) }.isSuccess }
            message = if (ok) "Oportunidad actualizada" else "No se pudo actualizar la oportunidad"
            if (ok) route = Route.Detail(oppId)
            refreshAll()
            loadDetail(oppId)
        }
    }

    /** Elimina una oportunidad y vuelve al inicio. */
    fun deleteOpportunity(oppId: Int) {
        viewModelScope.launch {
            val ok = withContext(io) { runCatching { repo.deleteOpportunity(oppId) }.isSuccess }
            message = if (ok) "Oportunidad eliminada" else "No se pudo eliminar la oportunidad"
            if (ok) {
                route = Route.Home
                detail = null
            }
            refreshAll()
        }
    }

    /** Cambia el estado de la oportunidad y lo registra en el historial. */
    fun changeStatus(oppId: Int, status: OpportunityStatus) {
        val user = currentUser ?: return
        write(oppId, "Estado actualizado") { repo.updateStatus(oppId, status.name, user.id) }
    }

    /** Cambia la prioridad de la oportunidad. */
    fun changePriority(oppId: Int, priority: Priority) =
        write(oppId, "Prioridad actualizada") { repo.updatePriority(oppId, priority.name) }

    /** Asigna un responsable a la oportunidad. */
    fun assign(oppId: Int, userId: Int) =
        write(oppId, "Responsable asignado") { repo.assign(oppId, userId) }

    /** Registra una acción de seguimiento y sugiere el siguiente estado si corresponde. */
    fun addFollowUp(
        oppId: Int, type: ActionType, result: String, nextAction: String, nextDate: Long?, notes: String
    ) {
        val user = currentUser ?: return
        val current = detail?.view?.status?.let { OpportunityStatus.from(it) }
        write(oppId, "Acción registrada") {
            repo.addFollowUp(NewFollowUp(oppId, user.id, type.name, result, nextAction, nextDate, notes))
            if (current != null) {
                StatusRules.suggestAfterAction(type, current)?.let { repo.updateStatus(oppId, it.name, user.id) }
            }
        }
    }

    /** Marca como hecha la próxima acción de un seguimiento. */
    fun completeNext(followUpId: Int, oppId: Int) =
        write(oppId, "Seguimiento marcado como hecho") { repo.completeNext(followUpId) }

    /** Elimina una acción de seguimiento. */
    fun deleteFollowUp(followUpId: Int, oppId: Int) =
        write(oppId, "Acción eliminada") { repo.deleteFollowUp(followUpId) }

    /** Guarda el resultado de la activación y marca la oportunidad como realizada. */
    fun saveResult(result: ActivationResult) {
        val user = currentUser ?: return
        write(result.opportunityId, "Resultado registrado") {
            repo.saveResult(result)
            repo.updateStatus(result.opportunityId, OpportunityStatus.ACTIVACION_REALIZADA.name, user.id)
        }
    }

    /** Registra una nueva organización. */
    fun addOrganization(name: String, type: String, industry: String, commune: String, region: String) =
        write(null, "Organización registrada") { repo.insertOrganization(name, type, industry, commune, region) }

    /** Actualiza los datos de una organización. */
    fun updateOrganization(id: Int, name: String, type: String, industry: String, commune: String, region: String) =
        write(null, "Organización actualizada") { repo.updateOrganization(id, name, type, industry, commune, region) }

    /** Elimina una organización si no tiene eventos asociados. */
    fun deleteOrganization(id: Int) {
        viewModelScope.launch {
            val result = withContext(io) { runCatching { repo.deleteOrganization(id) } }
            message = when {
                result.isFailure -> "No se pudo eliminar la organización"
                result.getOrNull() == false -> "No se puede eliminar: la organización tiene eventos asociados"
                else -> "Organización eliminada"
            }
            refreshAll()
        }
    }

    /** Registra un contacto dentro de una organización. */
    fun addContact(orgId: Int, name: String, title: String, area: String, email: String, phone: String) =
        write(null, "Contacto registrado") { repo.insertContact(orgId, name, title, area, email, phone) }

    /** Actualiza los datos de un contacto. */
    fun updateContact(id: Int, name: String, title: String, area: String, email: String, phone: String) =
        write(null, "Contacto actualizado") { repo.updateContact(id, name, title, area, email, phone) }

    /** Elimina un contacto. */
    fun deleteContact(id: Int) =
        write(null, "Contacto eliminado") { repo.deleteContact(id) }
}
