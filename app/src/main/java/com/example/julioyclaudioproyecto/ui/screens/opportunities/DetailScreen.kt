@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.example.julioyclaudioproyecto.ui.screens.opportunities

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.julioyclaudioproyecto.data.model.*
import com.example.julioyclaudioproyecto.local.ImageStorage
import com.example.julioyclaudioproyecto.ui.screens.common.AppTextField
import com.example.julioyclaudioproyecto.ui.screens.common.ConfirmDialog
import com.example.julioyclaudioproyecto.ui.screens.common.DropdownField
import com.example.julioyclaudioproyecto.ui.screens.common.EvidenceImage
import com.example.julioyclaudioproyecto.ui.screens.common.FormMessage
import com.example.julioyclaudioproyecto.ui.screens.common.InfoRow
import com.example.julioyclaudioproyecto.ui.screens.common.PhotoSourceButtons
import com.example.julioyclaudioproyecto.ui.screens.common.SectionTitle
import com.example.julioyclaudioproyecto.ui.screens.common.StatusTag
import com.example.julioyclaudioproyecto.validation.ResultForm
import com.example.julioyclaudioproyecto.viewmodel.AppViewModel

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

/**
 * Detalle con secciones según los permisos del rol:
 * - Supervisor/Admin: gestionar estado, prioridad y responsable.
 * - Ejecutivo: registrar gestiones (contacto, propuesta, etc.).
 * - Gestión de activaciones: confirmar participación, condiciones, evidencias y resultado.
 */
@Composable
private fun DetailContent(vm: AppViewModel, d: OpportunityDetail, modifier: Modifier) {
    val o = d.view
    val e = d.event
    val status = OpportunityStatus.from(o.status)
    var showFollowUp by remember { mutableStateOf(false) }
    var showResult by remember { mutableStateOf(false) }
    var showConditions by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    var followUpToDelete by remember { mutableStateOf<FollowUp?>(null) }
    var evidenceToDelete by remember { mutableStateOf<Evidence?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .animateContentSize()
    ) {
        Text(o.name, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            StatusTag(status.label)
            StatusTag("Prioridad ${Priority.from(o.priority).label}", highlight = o.priority == Priority.ALTA.name)
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (vm.can(Permission.EDITAR_OPORTUNIDAD) && vm.canEdit(o)) {
                OutlinedButton(onClick = { vm.openEdit(o.id) }) { Text("Editar") }
            }
            if (vm.can(Permission.ELIMINAR_OPORTUNIDAD)) {
                OutlinedButton(
                    onClick = { showDelete = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Eliminar") }
            }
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

        // ----- Supervisor / Administrador -----
        if (vm.can(Permission.CAMBIAR_ESTADO) || vm.can(Permission.ASIGNAR_RESPONSABLE)) {
            SectionTitle("Gestionar estado")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (vm.can(Permission.CAMBIAR_ESTADO)) {
                    DropdownField(
                        "Estado", OpportunityStatus.entries.map { it.label }, status.label,
                        { vm.changeStatus(o.id, OpportunityStatus.entries[it]) }
                    )
                    DropdownField(
                        "Prioridad", Priority.entries.map { it.label }, Priority.from(o.priority).label,
                        { vm.changePriority(o.id, Priority.entries[it]) }
                    )
                }
                if (vm.can(Permission.ASIGNAR_RESPONSABLE)) {
                    DropdownField(
                        "Responsable", vm.users.map { it.name }, o.responsibleName,
                        { vm.assign(o.id, vm.users[it].id) }
                    )
                }
            }
        }

        // ----- Gestión de activaciones -----
        if (vm.can(Permission.COORDINAR_ACTIVACION)) {
            SectionTitle("Coordinar activación")
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val canConfirm = status in listOf(
                        OpportunityStatus.CONTACTO_REALIZADO, OpportunityStatus.PROPUESTA_ENVIADA, OpportunityStatus.EN_ESPERA
                    )
                    AnimatedVisibility(visible = canConfirm) {
                        Button(onClick = { vm.confirmParticipation(o.id) }, modifier = Modifier.fillMaxWidth()) {
                            Text("Confirmar participación")
                        }
                    }
                    OutlinedButton(onClick = { showConditions = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Registrar condiciones")
                    }
                }
            }
            EvidenceSection(
                vm = vm,
                oppId = o.id,
                evidences = d.evidences,
                onDelete = { evidenceToDelete = it }
            )
        } else if (d.evidences.isNotEmpty()) {
            SectionTitle("Evidencias (${d.evidences.size})")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(d.evidences, key = { it.id }) { ev -> EvidenceImage(ev.filePath) }
            }
        }

        // ----- Gestiones (seguimiento) -----
        SectionTitle("Gestiones (${d.followUps.size})")
        if (vm.can(Permission.REGISTRAR_GESTION)) {
            Button(onClick = { showFollowUp = true }) { Text("Registrar gestión / envío de propuesta") }
        }
        if (d.followUps.isEmpty()) {
            Text("Aún no hay gestiones registradas.", style = MaterialTheme.typography.bodyMedium)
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
                        if (!f.nextDone && vm.can(Permission.REGISTRAR_GESTION)) {
                            TextButton(onClick = { vm.completeNext(f.id, o.id) }) { Text("Marcar próxima acción como hecha") }
                        }
                    }
                    if (vm.can(Permission.REGISTRAR_GESTION)) {
                        TextButton(onClick = { followUpToDelete = f }) { Text("Eliminar gestión") }
                    }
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
            InfoRow("Observaciones", r.lessons)
            InfoRow("Próximas acciones", r.nextActions)
        }
        val canRegisterResult = vm.can(Permission.REGISTRAR_RESULTADO) &&
            (status == OpportunityStatus.CONFIRMADA || status == OpportunityStatus.ACTIVACION_REALIZADA)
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
            text = "Se eliminará \"${o.name}\" con su historial, resultado y evidencias. Esta acción no se puede deshacer.",
            onDismiss = { showDelete = false },
            onConfirm = {
                showDelete = false
                vm.deleteOpportunity(o.id)
            }
        )
    }
    followUpToDelete?.let { f ->
        ConfirmDialog(
            title = "Eliminar gestión",
            text = "Se eliminará la gestión \"${ActionType.from(f.actionType).label}\" del historial.",
            onDismiss = { followUpToDelete = null },
            onConfirm = {
                followUpToDelete = null
                vm.deleteFollowUp(f.id, o.id)
            }
        )
    }
    evidenceToDelete?.let { ev ->
        ConfirmDialog(
            title = "Eliminar evidencia",
            text = "Se borrará la foto del almacenamiento del teléfono.",
            onDismiss = { evidenceToDelete = null },
            onConfirm = {
                evidenceToDelete = null
                vm.deleteEvidence(ev.id, o.id)
            }
        )
    }
    if (showFollowUp) {
        FollowUpDialog(
            onDismiss = { showFollowUp = false },
            onSave = { type, result, nextAction, nextDate, notes ->
                vm.addFollowUp(o.id, type, result, nextAction, nextDate, notes)
                    .also { if (it.isEmpty()) showFollowUp = false }
            }
        )
    }
    if (showConditions) {
        ConditionsDialog(
            initial = e.conditions,
            onDismiss = { showConditions = false },
            onSave = { text -> vm.updateConditions(o.id, text).also { if (it == null) showConditions = false } }
        )
    }
    if (showResult) {
        ResultDialog(
            existing = d.result,
            onDismiss = { showResult = false },
            onSave = { form -> vm.saveResult(o.id, form).also { if (it.isEmpty()) showResult = false } }
        )
    }
}

/** Evidencias de la activación: fotos tomadas con la cámara o elegidas de la galería. */
@Composable
private fun EvidenceSection(
    vm: AppViewModel,
    oppId: Int,
    evidences: List<Evidence>,
    onDelete: (Evidence) -> Unit
) {
    var description by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    SectionTitle("Evidencias (${evidences.size})")
    if (evidences.isEmpty()) {
        Text("Agrega fotos del stand, del público o del material entregado.", style = MaterialTheme.typography.bodySmall)
    }
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 4.dp)) {
        items(evidences, key = { it.id }) { ev ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                EvidenceImage(ev.filePath)
                Text(ev.description.ifBlank { Dates.format(ev.createdAt) }, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                TextButton(onClick = { onDelete(ev) }) { Text("Quitar", color = MaterialTheme.colorScheme.error) }
            }
        }
    }
    AppTextField("Descripción de la foto (opcional)", description, { description = it })
    PhotoSourceButtons(
        folder = ImageStorage.EVIDENCES,
        onPhotoSaved = { path ->
            error = vm.addEvidence(oppId, path, description)
            if (error == null) description = ""
        },
        onError = { error = it }
    )
    FormMessage(error)
}

@Composable
private fun FollowUpDialog(
    onDismiss: () -> Unit,
    onSave: (ActionType, String, String, String, String) -> Map<String, String>
) {
    var typeIdx by remember { mutableStateOf(0) }
    var result by remember { mutableStateOf("") }
    var nextAction by remember { mutableStateOf("") }
    var nextDateText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var errors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    val types = ActionType.entries

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar gestión") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DropdownField("Tipo", types.map { it.label }, types[typeIdx].label, { typeIdx = it })
                AppTextField("Resultado *", result, { result = it }, error = errors["result"])
                AppTextField("Próxima acción (opcional)", nextAction, { nextAction = it })
                AppTextField("Fecha próxima acción (dd/mm/aaaa)", nextDateText, { nextDateText = it }, error = errors["nextDate"])
                AppTextField("Observaciones", notes, { notes = it }, singleLine = false)
            }
        },
        confirmButton = {
            TextButton(onClick = { errors = onSave(types[typeIdx], result, nextAction, nextDateText, notes) }) {
                Text("Guardar")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun ConditionsDialog(initial: String, onDismiss: () -> Unit, onSave: (String) -> String?) {
    var text by remember { mutableStateOf(initial) }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Condiciones de la activación") },
        text = {
            AppTextField(
                "Stand, horario de montaje, materiales, requisitos...", text, { text = it },
                singleLine = false, error = error
            )
        },
        confirmButton = { TextButton(onClick = { error = onSave(text) }) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun ResultDialog(
    existing: ActivationResult?,
    onDismiss: () -> Unit,
    onSave: (ResultForm) -> Map<String, String>
) {
    var date by remember { mutableStateOf(Dates.format(existing?.date ?: System.currentTimeMillis())) }
    var attendees by remember { mutableStateOf(existing?.attendees?.toString() ?: "") }
    var contacts by remember { mutableStateOf(existing?.contactsGenerated?.toString() ?: "") }
    var interested by remember { mutableStateOf(existing?.interested?.toString() ?: "") }
    var signups by remember { mutableStateOf(existing?.signups?.toString() ?: "") }
    var ratingIdx by remember { mutableStateOf((existing?.rating ?: 3) - 1) }
    var lessons by remember { mutableStateOf(existing?.lessons ?: "") }
    var nextActions by remember { mutableStateOf(existing?.nextActions ?: "") }
    var errors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    val ratings = listOf("1", "2", "3", "4", "5")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Resultado de la activación") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppTextField("Fecha (dd/mm/aaaa) *", date, { date = it }, error = errors["date"])
                AppTextField("Asistentes *", attendees, { attendees = it }, number = true, error = errors["attendees"])
                AppTextField("Contactos generados *", contacts, { contacts = it }, number = true, error = errors["contacts"])
                AppTextField("Personas interesadas *", interested, { interested = it }, number = true, error = errors["interested"])
                AppTextField("Inscripciones *", signups, { signups = it }, number = true, error = errors["signups"])
                DropdownField("Evaluación (1-5)", ratings, ratings[ratingIdx], { ratingIdx = it })
                AppTextField("Observaciones *", lessons, { lessons = it }, singleLine = false, error = errors["lessons"])
                AppTextField("Próximas acciones", nextActions, { nextActions = it }, singleLine = false, error = errors["nextActions"])
            }
        },
        confirmButton = {
            TextButton(onClick = {
                errors = onSave(
                    ResultForm(date, attendees, contacts, interested, signups, ratingIdx + 1, lessons, nextActions)
                )
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
