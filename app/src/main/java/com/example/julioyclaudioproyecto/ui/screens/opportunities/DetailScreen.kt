@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.julioyclaudioproyecto.ui.screens.opportunities

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.julioyclaudioproyecto.data.model.*
import com.example.julioyclaudioproyecto.viewmodel.AppViewModel
import com.example.julioyclaudioproyecto.ui.screens.common.AppTextField
import com.example.julioyclaudioproyecto.ui.screens.common.ConfirmDialog
import com.example.julioyclaudioproyecto.ui.screens.common.DropdownField
import com.example.julioyclaudioproyecto.ui.screens.common.InfoRow
import com.example.julioyclaudioproyecto.ui.screens.common.SectionTitle
import com.example.julioyclaudioproyecto.ui.screens.common.StatusTag

@Composable
fun DetailScreen(vm: AppViewModel, id: Int) {
    val d = vm.detail?.takeIf { it.view.id == id }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle de oportunidad") },
                navigationIcon = { TextButton(onClick = { vm.back() }) { Text("← Volver") } }
            )
        }
    ) { padding ->
        if (d == null) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            DetailContent(vm, d, Modifier.padding(padding))
        }
    }
}

@Composable
private fun DetailContent(vm: AppViewModel, d: OpportunityDetail, modifier: Modifier) {
    val o = d.view
    val e = d.event
    val status = OpportunityStatus.from(o.status)
    var showFollowUp by remember { mutableStateOf(false) }
    var showResult by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    var followUpToDelete by remember { mutableStateOf<FollowUp?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(o.name, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusTag(status.label)
            StatusTag("Prioridad ${Priority.from(o.priority).label}", highlight = o.priority == Priority.ALTA.name)
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { vm.openEdit(o.id) }) { Text("Editar") }
            OutlinedButton(
                onClick = { showDelete = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) { Text("Eliminar") }
        }

        SectionTitle("Evento")
        InfoRow("Evento", e.name)
        InfoRow("Tipo", OpportunityType.from(e.type).label)
        val dates = if (e.endDate > e.startDate) "${Dates.format(e.startDate)} al ${Dates.format(e.endDate)}"
        else Dates.format(e.startDate)
        InfoRow("Fecha", "$dates (${Dates.relative(e.startDate)})")
        InfoRow("Horario", e.schedule)
        InfoRow("Ubicación", "${e.commune}, ${e.region}")
        InfoRow("Público objetivo", e.targetAudience)
        InfoRow("Asistentes est.", e.expectedAttendees.toString())
        InfoRow("Condiciones", e.conditions)
        InfoRow("Costo ref. (ficticio)", "CLP ${e.referenceCost}")

        SectionTitle("Organización")
        InfoRow("Nombre", d.organization.name)
        InfoRow("Tipo", d.organization.type)
        InfoRow("Rubro", d.organization.industry)
        if (d.contacts.isEmpty()) {
            Text("Sin contactos registrados.", style = MaterialTheme.typography.bodyMedium)
        } else {
            d.contacts.forEach { c ->
                Text("• ${c.name} — ${c.position} (${c.area})", style = MaterialTheme.typography.bodyMedium)
                Text("   ${c.email} · ${c.phone}", style = MaterialTheme.typography.bodySmall)
            }
        }

        SectionTitle("Gestión")
        InfoRow("Potencial", "${o.potential} / 5")
        InfoRow("Fuente", o.source)
        InfoRow("Detectada", Dates.format(o.detectedDate))
        InfoRow("Responsable", o.responsibleName)
        InfoRow("Últ. actualización", Dates.formatDateTime(o.lastUpdate))
        InfoRow("Observaciones", o.notes)

        SectionTitle("Actualizar")
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DropdownField(
                "Estado", OpportunityStatus.entries.map { it.label }, status.label,
                { vm.changeStatus(o.id, OpportunityStatus.entries[it]) }
            )
            DropdownField(
                "Prioridad", Priority.entries.map { it.label }, Priority.from(o.priority).label,
                { vm.changePriority(o.id, Priority.entries[it]) }
            )
            DropdownField(
                "Responsable", vm.users.map { it.name }, o.responsibleName,
                { vm.assign(o.id, vm.users[it].id) }
            )
        }

        SectionTitle("Seguimiento (${d.followUps.size})")
        Button(onClick = { showFollowUp = true }) { Text("Registrar acción") }
        if (d.followUps.isEmpty()) {
            Text("Aún no hay acciones registradas.", style = MaterialTheme.typography.bodyMedium)
        }
        d.followUps.forEach { f ->
            Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Column(Modifier.padding(12.dp)) {
                    Text(
                        "${ActionType.from(f.actionType).label} · ${Dates.formatDateTime(f.date)}",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text("Por: ${f.userName}", style = MaterialTheme.typography.bodySmall)
                    if (f.result.isNotBlank()) Text("Resultado: ${f.result}", style = MaterialTheme.typography.bodyMedium)
                    if (f.notes.isNotBlank()) Text("Notas: ${f.notes}", style = MaterialTheme.typography.bodyMedium)
                    val next = f.nextDate
                    if (next != null) {
                        Text(
                            "Próxima: ${f.nextAction.ifBlank { "Seguimiento" }} — ${Dates.format(next)}" +
                                if (f.nextDone) " (hecha)" else "",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (!f.nextDone) {
                            TextButton(onClick = { vm.completeNext(f.id, o.id) }) {
                                Text("Marcar próxima acción como hecha")
                            }
                        }
                    }
                    TextButton(onClick = { followUpToDelete = f }) { Text("Eliminar acción") }
                }
            }
        }

        SectionTitle("Cambios de estado")
        d.statusChanges.forEach { c ->
            val from = if (c.fromStatus.isBlank()) "Registro inicial" else OpportunityStatus.from(c.fromStatus).label
            Text(
                "${Dates.formatDateTime(c.date)} · $from → ${OpportunityStatus.from(c.toStatus).label} (${c.userName})",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(vertical = 2.dp)
            )
        }

        SectionTitle("Resultado de la activación")
        val r = d.result
        if (r == null) {
            Text("Sin resultado registrado.", style = MaterialTheme.typography.bodyMedium)
        } else {
            InfoRow("Fecha", Dates.format(r.date))
            InfoRow("Asistentes", r.attendees.toString())
            InfoRow("Contactos generados", r.contactsGenerated.toString())
            InfoRow("Interesados", r.interested.toString())
            InfoRow("Inscripciones", r.signups.toString())
            InfoRow("Evaluación", "${r.rating} / 5")
            InfoRow("Aprendizajes", r.lessons)
        }
        val canRegisterResult =
            status == OpportunityStatus.CONFIRMADA || status == OpportunityStatus.ACTIVACION_REALIZADA
        if (canRegisterResult) {
            Spacer(Modifier.height(8.dp))
            Button(onClick = { showResult = true }) {
                Text(if (r == null) "Registrar resultado" else "Editar resultado")
            }
        }
        Spacer(Modifier.height(24.dp))
    }

    if (showDelete) {
        ConfirmDialog(
            title = "Eliminar oportunidad",
            text = "Se eliminará \"${o.name}\" con su historial de seguimiento, cambios de estado y resultado. Esta acción no se puede deshacer.",
            onDismiss = { showDelete = false },
            onConfirm = {
                showDelete = false
                vm.deleteOpportunity(o.id)
            }
        )
    }
    followUpToDelete?.let { f ->
        ConfirmDialog(
            title = "Eliminar acción",
            text = "Se eliminará la acción \"${ActionType.from(f.actionType).label}\" del historial.",
            onDismiss = { followUpToDelete = null },
            onConfirm = {
                followUpToDelete = null
                vm.deleteFollowUp(f.id, o.id)
            }
        )
    }
    if (showFollowUp) {
        FollowUpDialog(
            onDismiss = { showFollowUp = false },
            onSave = { type, result, nextAction, nextDate, notes ->
                vm.addFollowUp(o.id, type, result, nextAction, nextDate, notes)
                showFollowUp = false
            }
        )
    }
    if (showResult) {
        ResultDialog(
            oppId = o.id,
            existing = d.result,
            onDismiss = { showResult = false },
            onSave = { result ->
                vm.saveResult(result)
                showResult = false
            }
        )
    }
}

@Composable
private fun FollowUpDialog(
    onDismiss: () -> Unit,
    onSave: (ActionType, String, String, Long?, String) -> Unit
) {
    var typeIdx by remember { mutableStateOf(0) }
    var result by remember { mutableStateOf("") }
    var nextAction by remember { mutableStateOf("") }
    var nextDateText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val types = ActionType.entries

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar acción de seguimiento") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DropdownField("Tipo", types.map { it.label }, types[typeIdx].label, { typeIdx = it })
                AppTextField("Resultado", result, { result = it })
                AppTextField("Próxima acción (opcional)", nextAction, { nextAction = it })
                AppTextField("Fecha próximo seguimiento (dd/mm/aaaa)", nextDateText, { nextDateText = it })
                AppTextField("Observaciones", notes, { notes = it }, singleLine = false)
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val nextDate = Dates.parse(nextDateText)
                if (nextDateText.isNotBlank() && nextDate == null) {
                    error = "Fecha inválida. Usa el formato dd/mm/aaaa"
                } else {
                    onSave(types[typeIdx], result.trim(), nextAction.trim(), nextDate, notes.trim())
                }
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun ResultDialog(
    oppId: Int,
    existing: ActivationResult?,
    onDismiss: () -> Unit,
    onSave: (ActivationResult) -> Unit
) {
    var dateText by remember { mutableStateOf(Dates.format(existing?.date ?: System.currentTimeMillis())) }
    var attendees by remember { mutableStateOf(existing?.attendees?.toString() ?: "") }
    var contacts by remember { mutableStateOf(existing?.contactsGenerated?.toString() ?: "") }
    var interested by remember { mutableStateOf(existing?.interested?.toString() ?: "") }
    var signups by remember { mutableStateOf(existing?.signups?.toString() ?: "") }
    var ratingIdx by remember { mutableStateOf((existing?.rating ?: 3) - 1) }
    var lessons by remember { mutableStateOf(existing?.lessons ?: "") }
    var error by remember { mutableStateOf<String?>(null) }
    val ratings = listOf("1", "2", "3", "4", "5")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Resultado de la activación (ficticio)") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppTextField("Fecha de realización (dd/mm/aaaa)", dateText, { dateText = it })
                AppTextField("Asistentes estimados", attendees, { attendees = it }, number = true)
                AppTextField("Contactos generados", contacts, { contacts = it }, number = true)
                AppTextField("Personas interesadas", interested, { interested = it }, number = true)
                AppTextField("Inscripciones", signups, { signups = it }, number = true)
                DropdownField("Evaluación (1-5)", ratings, ratings[ratingIdx], { ratingIdx = it })
                AppTextField("Aprendizajes", lessons, { lessons = it }, singleLine = false)
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val date = Dates.parse(dateText)
                val a = attendees.toIntOrNull()
                val c = contacts.toIntOrNull()
                val i = interested.toIntOrNull()
                val s = signups.toIntOrNull()
                if (date == null) {
                    error = "Fecha inválida. Usa el formato dd/mm/aaaa"
                } else if (a == null || c == null || i == null || s == null || a < 0 || c < 0 || i < 0 || s < 0) {
                    error = "Completa las cantidades con números enteros"
                } else {
                    onSave(ActivationResult(oppId, date, a, c, i, s, ratingIdx + 1, lessons.trim()))
                }
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
