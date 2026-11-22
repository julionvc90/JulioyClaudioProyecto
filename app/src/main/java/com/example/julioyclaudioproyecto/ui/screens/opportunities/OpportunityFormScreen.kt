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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.julioyclaudioproyecto.data.model.*
import com.example.julioyclaudioproyecto.viewmodel.AppViewModel
import com.example.julioyclaudioproyecto.ui.screens.common.AppTextField
import com.example.julioyclaudioproyecto.ui.screens.common.DropdownField
import com.example.julioyclaudioproyecto.ui.screens.common.SectionTitle

@Composable
fun OpportunityFormScreen(vm: AppViewModel, editing: OpportunityDetail? = null) {
    val ov = editing?.view
    val ev = editing?.event
    val orgs = vm.organizations
    val responsibles = vm.users
    val types = OpportunityType.entries
    val priorities = Priority.entries
    val potentials = listOf("1", "2", "3", "4", "5")

    var name by rememberSaveable { mutableStateOf(ov?.name ?: "") }
    var orgIdx by rememberSaveable {
        mutableStateOf(if (editing != null) orgs.indexOfFirst { it.id == editing.organization.id } else -1)
    }
    var eventName by rememberSaveable { mutableStateOf(ev?.name ?: "") }
    var typeIdx by rememberSaveable {
        mutableStateOf(if (ov != null) types.indexOfFirst { it.name == ov.type }.coerceAtLeast(0) else 0)
    }
    var startText by rememberSaveable { mutableStateOf(ev?.let { Dates.format(it.startDate) } ?: "") }
    var endText by rememberSaveable {
        mutableStateOf(ev?.let { if (it.endDate > it.startDate) Dates.format(it.endDate) else "" } ?: "")
    }
    var schedule by rememberSaveable { mutableStateOf(ev?.schedule ?: "") }
    var commune by rememberSaveable { mutableStateOf(ev?.commune ?: "") }
    var region by rememberSaveable { mutableStateOf(ev?.region ?: "") }
    var audience by rememberSaveable { mutableStateOf(ev?.targetAudience ?: "") }
    var attendees by rememberSaveable { mutableStateOf(ev?.expectedAttendees?.toString() ?: "") }
    var conditions by rememberSaveable { mutableStateOf(ev?.conditions ?: "") }
    var cost by rememberSaveable { mutableStateOf(ev?.referenceCost?.toString() ?: "") }
    var source by rememberSaveable { mutableStateOf(ov?.source ?: "") }
    var prioIdx by rememberSaveable { mutableStateOf(ov?.let { Priority.from(it.priority).ordinal } ?: 1) }
    var potentialIdx by rememberSaveable { mutableStateOf(ov?.let { (it.potential - 1).coerceIn(0, 4) } ?: 2) }
    var respIdx by rememberSaveable { mutableStateOf(-1) }
    var notes by rememberSaveable { mutableStateOf(ov?.notes ?: "") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    val defaultResponsibleId = ov?.responsibleId ?: vm.currentUser?.id
    val effectiveResp = if (respIdx >= 0) respIdx else responsibles.indexOfFirst { it.id == defaultResponsibleId }

    fun save() {
        val start = Dates.parse(startText)
        val end = if (endText.isBlank()) start else Dates.parse(endText)
        val att = if (attendees.isBlank()) 0 else attendees.toIntOrNull()
        val costValue = if (cost.isBlank()) 0 else cost.toIntOrNull()
        error = when {
            name.isBlank() -> "Ingresa el nombre de la oportunidad"
            orgIdx < 0 -> "Selecciona la organización responsable"
            eventName.isBlank() -> "Ingresa el nombre del evento"
            start == null -> "Fecha de inicio inválida (usa dd/mm/aaaa)"
            end == null -> "Fecha de término inválida (usa dd/mm/aaaa)"
            end < start -> "La fecha de término no puede ser anterior al inicio"
            commune.isBlank() || region.isBlank() -> "Ingresa comuna y región"
            att == null || att < 0 -> "El público estimado debe ser un número entero"
            costValue == null || costValue < 0 -> "El costo referencial debe ser un número entero"
            effectiveResp < 0 -> "Selecciona un responsable interno"
            else -> null
        }
        if (error != null || start == null || end == null || att == null || costValue == null) return

        val data = NewOpportunity(
            organizationId = orgs[orgIdx].id,
            name = name.trim(),
            type = types[typeIdx].name,
            source = source.trim(),
            priority = priorities[prioIdx].name,
            potential = potentialIdx + 1,
            responsibleId = responsibles[effectiveResp].id,
            notes = notes.trim(),
            eventName = eventName.trim(),
            startDate = start,
            endDate = end,
            schedule = schedule.trim(),
            commune = commune.trim(),
            region = region.trim(),
            targetAudience = audience.trim(),
            expectedAttendees = att,
            conditions = conditions.trim(),
            referenceCost = costValue
        )
        if (editing == null) vm.createOpportunity(data) else vm.updateOpportunity(editing.view.id, data)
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
            if (orgs.isEmpty()) {
                Text(
                    "Primero registra una organización en la pestaña Organizaciones.",
                    color = MaterialTheme.colorScheme.error
                )
            }

            SectionTitle("Oportunidad")
            AppTextField("Nombre de la oportunidad", name, { name = it })
            DropdownField(
                "Organización", orgs.map { it.name },
                if (orgIdx >= 0 && orgIdx < orgs.size) orgs[orgIdx].name else "",
                {
                    orgIdx = it

                    if (commune.isBlank()) commune = orgs[it].commune
                    if (region.isBlank()) region = orgs[it].region
                }
            )
            DropdownField("Tipo", types.map { it.label }, types[typeIdx].label, { typeIdx = it })
            AppTextField("Fuente de información (web, red social, referencia)", source, { source = it })

            SectionTitle("Evento")
            AppTextField("Nombre del evento", eventName, { eventName = it })
            AppTextField("Fecha de inicio (dd/mm/aaaa)", startText, { startText = it })
            AppTextField("Fecha de término (opcional)", endText, { endText = it })
            AppTextField("Horario (ej. 10:00 - 17:00)", schedule, { schedule = it })
            AppTextField("Comuna", commune, { commune = it })
            AppTextField("Región", region, { region = it })
            AppTextField("Público objetivo", audience, { audience = it })
            AppTextField("Público esperado (cantidad)", attendees, { attendees = it }, number = true)
            AppTextField("Condiciones de participación", conditions, { conditions = it }, singleLine = false)
            AppTextField("Costo referencial ficticio (CLP)", cost, { cost = it }, number = true)

            SectionTitle("Gestión")
            DropdownField("Prioridad", priorities.map { it.label }, priorities[prioIdx].label, { prioIdx = it })
            DropdownField("Potencial comercial (1-5)", potentials, potentials[potentialIdx], { potentialIdx = it })
            DropdownField(
                "Responsable", responsibles.map { it.name },
                if (effectiveResp >= 0) responsibles[effectiveResp].name else "",
                { respIdx = it }
            )
            AppTextField("Observaciones", notes, { notes = it }, singleLine = false)

            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { vm.back() }, modifier = Modifier.weight(1f)) { Text("Cancelar") }
                Button(onClick = { save() }, modifier = Modifier.weight(1f)) { Text("Guardar") }
            }
        }
    }
}
