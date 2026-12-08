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
import com.example.julioyclaudioproyecto.data.model.RemoteOrganization
import com.example.julioyclaudioproyecto.viewmodel.RemoteOrganizationViewModel
import com.example.julioyclaudioproyecto.ui.screens.common.AppTextField
import com.example.julioyclaudioproyecto.ui.screens.common.ConfirmDialog
import com.example.julioyclaudioproyecto.validation.OrganizationValidator

@Composable
fun RemoteOrganizationsScreen(vm: RemoteOrganizationViewModel) {
    var editing by remember { mutableStateOf<RemoteOrganization?>(null) }
    var creating by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<RemoteOrganization?>(null) }

    LaunchedEffect(Unit) { vm.load() }

    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Microservicio de organizaciones", style = MaterialTheme.typography.titleMedium)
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
                                Text("${o.tipo} · ${o.rubro}", style = MaterialTheme.typography.bodyMedium)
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
        RemoteOrganizationDialog(
            title = "Nueva organización",
            initial = null,
            onDismiss = { creating = false },
            onSave = {
                vm.save(it)
                creating = false
            }
        )
    }

    editing?.let { current ->
        RemoteOrganizationDialog(
            title = "Editar organización",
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
            title = "Eliminar organización",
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
private fun RemoteOrganizationDialog(
    title: String,
    initial: RemoteOrganization?,
    onDismiss: () -> Unit,
    onSave: (RemoteOrganization) -> Unit
) {
    var nombre by remember { mutableStateOf(initial?.nombre ?: "") }
    var tipo by remember { mutableStateOf(initial?.tipo ?: "") }
    var rubro by remember { mutableStateOf(initial?.rubro ?: "") }
    var comuna by remember { mutableStateOf(initial?.comuna ?: "") }
    var region by remember { mutableStateOf(initial?.region ?: "") }
    var errors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppTextField("Nombre *", nombre, { nombre = it }, error = errors["name"])
                AppTextField("Tipo *", tipo, { tipo = it }, error = errors["type"])
                AppTextField("Rubro", rubro, { rubro = it })
                AppTextField("Comuna *", comuna, { comuna = it }, error = errors["commune"])
                AppTextField("Región *", region, { region = it }, error = errors["region"])
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    errors = OrganizationValidator.organization(nombre, tipo, comuna, region)
                    if (errors.isEmpty()) onSave(
                        RemoteOrganization(
                            id = initial?.id,
                            nombre = nombre.trim(),
                            tipo = tipo.trim(),
                            rubro = rubro.trim(),
                            comuna = comuna.trim(),
                            region = region.trim()
                        )
                    )
                }
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
