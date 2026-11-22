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

    fun start(user: User) {
        currentUser = user
        route = Route.Home
        tab = 0
        filter = OppFilter()
        detail = null
        refreshAll()
    }

    fun reset() {
        currentUser = null
        route = Route.Home
        tab = 0
        filter = OppFilter()
        opportunities = emptyList()
        detail = null
    }

    fun consumeMessage() {
        message = null
    }

    fun openDetail(id: Int) {
        detail = null
        route = Route.Detail(id)
        loadDetail(id)
    }

    fun openNew() {
        route = Route.NewOpportunity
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

    fun updateFilter(newFilter: OppFilter) {
        filter = newFilter
        refreshAll()
    }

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

    private fun loadDetail(id: Int) {
        viewModelScope.launch {
            detail = withContext(io) { repo.detail(id) }
        }
    }

    private fun write(oppId: Int?, okMessage: String, block: () -> Unit) {
        viewModelScope.launch {
            val ok = withContext(io) { runCatching { block() }.isSuccess }
            message = if (ok) okMessage else "No se pudo guardar. Intenta nuevamente."
            refreshAll()
            val r = route
            if (oppId != null && r is Route.Detail && r.id == oppId) loadDetail(oppId)
        }
    }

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

    fun updateOpportunity(oppId: Int, data: NewOpportunity) {
        viewModelScope.launch {
            val ok = withContext(io) { runCatching { repo.updateOpportunity(oppId, data) }.isSuccess }
            message = if (ok) "Oportunidad actualizada" else "No se pudo actualizar la oportunidad"
            if (ok) route = Route.Detail(oppId)
            refreshAll()
            loadDetail(oppId)
        }
    }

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

    fun deleteFollowUp(followUpId: Int, oppId: Int) =
        write(oppId, "Acción eliminada") { repo.deleteFollowUp(followUpId) }

    fun updateOrganization(id: Int, name: String, type: String, industry: String, commune: String, region: String) =
        write(null, "Organización actualizada") { repo.updateOrganization(id, name, type, industry, commune, region) }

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

    fun updateContact(id: Int, name: String, title: String, area: String, email: String, phone: String) =
        write(null, "Contacto actualizado") { repo.updateContact(id, name, title, area, email, phone) }

    fun deleteContact(id: Int) =
        write(null, "Contacto eliminado") { repo.deleteContact(id) }

    fun changeStatus(oppId: Int, status: OpportunityStatus) {
        val user = currentUser ?: return
        write(oppId, "Estado actualizado") { repo.updateStatus(oppId, status.name, user.id) }
    }

    fun changePriority(oppId: Int, priority: Priority) =
        write(oppId, "Prioridad actualizada") { repo.updatePriority(oppId, priority.name) }

    fun assign(oppId: Int, userId: Int) =
        write(oppId, "Responsable asignado") { repo.assign(oppId, userId) }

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

    fun completeNext(followUpId: Int, oppId: Int) =
        write(oppId, "Seguimiento marcado como hecho") { repo.completeNext(followUpId) }

    fun saveResult(result: ActivationResult) {
        val user = currentUser ?: return
        write(result.opportunityId, "Resultado registrado") {
            repo.saveResult(result)
            repo.updateStatus(result.opportunityId, OpportunityStatus.ACTIVACION_REALIZADA.name, user.id)
        }
    }

    fun addOrganization(name: String, type: String, industry: String, commune: String, region: String) =
        write(null, "Organización registrada") { repo.insertOrganization(name, type, industry, commune, region) }

    fun addContact(orgId: Int, name: String, title: String, area: String, email: String, phone: String) =
        write(null, "Contacto registrado") { repo.insertContact(orgId, name, title, area, email, phone) }
}
