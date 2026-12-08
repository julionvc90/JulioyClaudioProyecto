@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.julioyclaudioproyecto.ui.screens.opportunities

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.julioyclaudioproyecto.data.model.*
import com.example.julioyclaudioproyecto.ui.screens.common.AppTextField
import com.example.julioyclaudioproyecto.ui.screens.common.DropdownField
import com.example.julioyclaudioproyecto.ui.screens.common.FormMessage
import com.example.julioyclaudioproyecto.ui.screens.common.SectionTitle
import com.example.julioyclaudioproyecto.validation.OpportunityForm
import com.example.julioyclaudioproyecto.viewmodel.AppViewModel

/**
 * Formulario de registro/edición de oportunidad (con su evento).
 * La pantalla solo guarda lo que escribe el usuario en un OpportunityForm;
 * la validación la hace OpportunityValidator a través del ViewModel, que devuelve los errores por campo.
 */
@Composable
fun OpportunityFormScreen(vm: AppViewModel, editing: OpportunityDetail? = null) {
    val ov = editing?.view
    val ev = editing?.event
    val orgs = vm.organizations
    val types = OpportunityType.entries
    val priorities = Priority.entries
    val potentials = listOf("1", "2", "3", "4", "5")
    val me = vm.currentUser
    // El ejecutivo queda como responsable de lo que registra; los demás pueden asignar.
    val canAssign = vm.can(Permission.ASIGNAR_RESPONSABLE)
    val responsibles = if (canAssign) vm.users.filter { it.role == UserRole.Ejecutivo || it.id == me?.id }
    else listOfNotNull(me)

    var name by rememberSaveable { mutableStateOf(ov?.name ?: "") }
    var orgId by rememberSaveable { mutableStateOf(editing?.organization?.id) }
    var typeIdx by rememberSaveable { mutableStateOf(ov?.let { types.indexOfFirst { t -> t.name == it.type }.coerceAtLeast(0) } ?: 0) }
    var source by rememberSaveable { mutableStateOf(ov?.source ?: "") }
    var eventName by rememberSaveable { mutableStateOf(ev?.name ?: "") }
    var startText by rememberSaveable { mutableStateOf(ev?.let { Dates.format(it.startDate) } ?: "") }
    var endText by rememberSaveable { mutableStateOf(ev?.let { if (it.endDate > it.startDate) Dates.format(it.endDate) else "" } ?: "") }
    var schedule by rememberSaveable { mutableStateOf(ev?.schedule ?: "") }
    var commune by rememberSaveable { mutableStateOf(ev?.commune ?: "") }
    var region by rememberSaveable { mutableStateOf(ev?.region ?: "") }
    var audience by rememberSaveable { mutableStateOf(ev?.targetAudience ?: "") }
    var attendees by rememberSaveable { mutableStateOf(ev?.expectedAttendees?.toString() ?: "") }
    var conditions by rememberSaveable { mutableStateOf(ev?.conditions ?: "") }
    var cost by rememberSaveable { mutableStateOf(ev?.referenceCost?.toString() ?: "") }
    var prioIdx by rememberSaveable { mutableStateOf(ov?.let { Priority.from(it.priority).ordinal } ?: 1) }
    var potentialIdx by rememberSaveable { mutableStateOf(ov?.let { (it.potential - 1).coerceIn(0, 4) } ?: 2) }
    var responsibleId by rememberSaveable { mutableStateOf(ov?.responsibleId ?: me?.id) }
    var notes by rememberSaveable { mutableStateOf(ov?.notes ?: "") }
    var errors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    fun save() {
        val form = OpportunityForm(
            name = name, organizationId = orgId, type = types[typeIdx].name, source = source,
            eventName = eventName, startDate = startText, endDate = endText, schedule = schedule,
            commune = commune, region = region, audience = audience, attendees = attendees,
            conditions = conditions, cost = cost, priority = priorities[prioIdx].name,
            potential = potentialIdx + 1, responsibleId = responsibleId, notes = notes
        )
        errors = vm.saveOpportunity(form, editing?.view?.id)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (editing == null) "Nueva oportunidad" else "Editar oportunidad") },
                navigationIcon = { TextButton(onClick = { vm.back() }) { Text("← Volver") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (orgs.isEmpty()) FormMessage("Primero registra una organización en la pestaña Organizaciones.")
            FormMessage(if (errors.isNotEmpty()) "Revisa los ${errors.size} campos marcados" else null)

            SectionTitle("Oportunidad")
            AppTextField("Nombre de la oportunidad *", name, { name = it }, error = errors["name"])
            DropdownField(
                "Organización *", orgs.map { it.name }, orgs.firstOrNull { it.id == orgId }?.name ?: "",
                {
                    orgId = orgs[it].id
                    if (commune.isBlank()) commune = orgs[it].commune
                    if (region.isBlank()) region = orgs[it].region
                },
                error = errors["organization"]
            )
            DropdownField("Tipo", types.map { it.label }, types[typeIdx].label, { typeIdx = it })
            AppTextField("Fuente (web, red social, referencia)", source, { source = it })

            SectionTitle("Evento")
            AppTextField("Nombre del evento *", eventName, { eventName = it }, error = errors["eventName"])
            AppTextField("Fecha de inicio * (dd/mm/aaaa)", startText, { startText = it }, error = errors["startDate"])
            AppTextField("Fecha de término (opcional)", endText, { endText = it }, error = errors["endDate"])
            AppTextField("Horario (ej. 10:00 - 17:00)", schedule, { schedule = it })
            AppTextField("Comuna *", commune, { commune = it }, error = errors["commune"])
            AppTextField("Región *", region, { region = it }, error = errors["region"])
            AppTextField("Público objetivo", audience, { audience = it })
            AppTextField("Público esperado (cantidad)", attendees, { attendees = it }, number = true, error = errors["attendees"])
            AppTextField("Condiciones de participación", conditions, { conditions = it }, singleLine = false)
            AppTextField("Costo referencial ficticio (CLP)", cost, { cost = it }, number = true, error = errors["cost"])

            SectionTitle("Gestión")
            DropdownField("Prioridad", priorities.map { it.label }, priorities[prioIdx].label, { prioIdx = it })
            DropdownField("Potencial comercial (1-5)", potentials, potentials[potentialIdx], { potentialIdx = it })
            DropdownField(
                "Responsable *", responsibles.map { it.name },
                responsibles.firstOrNull { it.id == responsibleId }?.name ?: "",
                { responsibleId = responsibles[it].id },
                error = errors["responsible"],
                enabled = canAssign
            )
            AppTextField("Observaciones", notes, { notes = it }, singleLine = false)

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { vm.back() }, modifier = Modifier.weight(1f)) { Text("Cancelar") }
                Button(onClick = { save() }, modifier = Modifier.weight(1f)) { Text("Guardar") }
            }
            Text("* Campos obligatorios", style = MaterialTheme.typography.bodySmall)
        }
    }
}
