package com.example.julioyclaudioproyecto.ui.screens.remote

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.julioyclaudioproyecto.data.model.RemoteOpportunity
import com.example.julioyclaudioproyecto.viewmodel.RemoteOpportunityViewModel
import com.example.julioyclaudioproyecto.ui.screens.common.AppTextField
import com.example.julioyclaudioproyecto.ui.screens.common.ConfirmDialog
import com.example.julioyclaudioproyecto.validation.OpportunityValidator
import com.example.julioyclaudioproyecto.ui.screens.common.DropdownField

private val estados = listOf("CONTACTO_PENDIENTE", "PROPUESTA_ENVIADA", "EN_ESPERA", "CONFIRMADA", "CERRADA")
private val prioridades = listOf("ALTA", "MEDIA", "BAJA")
private val tipos = listOf("JORNADA_BENEFICIOS", "ACTIVIDAD_TRABAJADORES", "FERIA_EMPRESARIAL")

@Composable
fun RemoteOpportunitiesScreen(vm: RemoteOpportunityViewModel) {
    var editing by remember { mutableStateOf<RemoteOpportunity?>(null) }
    var creating by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<RemoteOpportunity?>(null) }

    LaunchedEffect(Unit) { vm.load() }

    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Microservicio de oportunidades", style = MaterialTheme.typography.titleMedium)
            Row {
                TextButton(onClick = { vm.load() }) { Text("Recargar") }
                Button(onClick = { creating = true }) { Text("Nueva") }
            }
        }

        vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Box(Modifier.fillMaxSize()) {
            if (vm.loading) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(vm.items, key = { it.id ?: it.hashCode().toLong() }) { o ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(o.nombre, style = MaterialTheme.typography.titleSmall)
                                Text(o.organizacion, style = MaterialTheme.typography.bodyMedium)
                                Text("${o.estado} · ${o.prioridad} · ${o.fechaEvento}", style = MaterialTheme.typography.bodySmall)
                                Text("${o.comuna}, ${o.region}", style = MaterialTheme.typography.bodySmall)
                                Row {
                                    TextButton(onClick = { editing = o }) { Text("Editar") }
                                    TextButton(onClick = { deleting = o }) {
                                        Text("Eliminar", color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (creating) {
        RemoteOpportunityDialog(
            title = "Nueva oportunidad",
            initial = null,
            onDismiss = { creating = false },
            onSave = {
                vm.save(it)
                creating = false
            }
        )
    }

    editing?.let { current ->
        RemoteOpportunityDialog(
            title = "Editar oportunidad",
            initial = current,
            onDismiss = { editing = null },
            onSave = {
                vm.save(it)
                editing = null
            }
        )
    }

    deleting?.let { current ->
        ConfirmDialog(
            title = "Eliminar oportunidad",
            text = "¿Eliminar \"${current.nombre}\" del microservicio?",
            onDismiss = { deleting = null },
            onConfirm = {
                current.id?.let { vm.delete(it) }
                deleting = null
            }
        )
    }
}

@Composable
private fun RemoteOpportunityDialog(
    title: String,
    initial: RemoteOpportunity?,
    onDismiss: () -> Unit,
    onSave: (RemoteOpportunity) -> Unit
) {
    var nombre by remember { mutableStateOf(initial?.nombre ?: "") }
    var organizacion by remember { mutableStateOf(initial?.organizacion ?: "") }
    var tipo by remember { mutableStateOf(initial?.tipo ?: tipos.first()) }
    var estado by remember { mutableStateOf(initial?.estado ?: estados.first()) }
    var prioridad by remember { mutableStateOf(initial?.prioridad ?: prioridades[1]) }
    var fecha by remember { mutableStateOf(initial?.fechaEvento ?: "") }
    var comuna by remember { mutableStateOf(initial?.comuna ?: "") }
    var region by remember { mutableStateOf(initial?.region ?: "") }
    var responsable by remember { mutableStateOf(initial?.responsable ?: "") }
    var notas by remember { mutableStateOf(initial?.notas ?: "") }

    var errors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppTextField("Nombre *", nombre, { nombre = it }, error = errors["name"])
                AppTextField("Organización *", organizacion, { organizacion = it }, error = errors["organization"])
                DropdownField("Tipo", tipos, tipo, { tipo = tipos[it] })
                DropdownField("Estado", estados, estado, { estado = estados[it] })
                DropdownField("Prioridad", prioridades, prioridad, { prioridad = prioridades[it] })
                AppTextField("Fecha (AAAA-MM-DD) *", fecha, { fecha = it }, error = errors["date"])
                AppTextField("Comuna", comuna, { comuna = it })
                AppTextField("Región", region, { region = it })
                AppTextField("Responsable", responsable, { responsable = it })
                AppTextField("Notas", notas, { notas = it }, singleLine = false)
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    errors = OpportunityValidator.remote(nombre, organizacion, fecha)
                    if (errors.isEmpty()) onSave(
                        RemoteOpportunity(
                            id = initial?.id,
                            nombre = nombre.trim(),
                            organizacion = organizacion.trim(),
                            tipo = tipo,
                            estado = estado,
                            prioridad = prioridad,
                            fechaEvento = fecha.trim(),
                            comuna = comuna.trim(),
                            region = region.trim(),
                            responsable = responsable.trim(),
                            notas = notas.trim()
                        )
                    )
                }
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
