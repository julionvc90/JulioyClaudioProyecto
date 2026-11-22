package com.example.julioyclaudioproyecto.ui.screens.organizations

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.julioyclaudioproyecto.data.model.Catalog
import com.example.julioyclaudioproyecto.data.model.Contact
import com.example.julioyclaudioproyecto.data.model.Organization
import com.example.julioyclaudioproyecto.viewmodel.AppViewModel
import com.example.julioyclaudioproyecto.ui.screens.common.AppTextField
import com.example.julioyclaudioproyecto.ui.screens.common.ConfirmDialog
import com.example.julioyclaudioproyecto.ui.screens.common.DropdownField
import com.example.julioyclaudioproyecto.ui.screens.common.SectionTitle

@Composable
fun OrganizationsTab(vm: AppViewModel) {
    var showOrgDialog by remember { mutableStateOf(false) }
    var contactFor by remember { mutableStateOf<Organization?>(null) }
    var orgToEdit by remember { mutableStateOf<Organization?>(null) }
    var orgToDelete by remember { mutableStateOf<Organization?>(null) }
    var contactToEdit by remember { mutableStateOf<Contact?>(null) }
    var contactToDelete by remember { mutableStateOf<Contact?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "title") {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Organizaciones y contactos",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = { showOrgDialog = true }) { Text("Nueva") }
            }
        }
        items(vm.organizations, key = { it.id }) { org ->
            val contacts = vm.contactsByOrg[org.id].orEmpty()
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(org.name, style = MaterialTheme.typography.titleMedium)
                    Text("${org.type} · ${org.industry}", style = MaterialTheme.typography.bodyMedium)
                    Text("${org.commune}, ${org.region}", style = MaterialTheme.typography.bodySmall)
                    SectionTitle("Contactos (${contacts.size})")
                    contacts.forEach { c ->
                        Text("• ${c.name} — ${c.position} (${c.area})", style = MaterialTheme.typography.bodyMedium)
                        Text("   ${c.email} · ${c.phone}", style = MaterialTheme.typography.bodySmall)
                        Row {
                            TextButton(onClick = { contactToEdit = c }) { Text("Editar") }
                            TextButton(onClick = { contactToDelete = c }) {
                                Text("Eliminar", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    Row {
                        TextButton(onClick = { contactFor = org }) { Text("Agregar contacto") }
                        TextButton(onClick = { orgToEdit = org }) { Text("Editar org.") }
                        TextButton(onClick = { orgToDelete = org }) {
                            Text("Eliminar", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }

    if (showOrgDialog) {
        OrganizationDialog(
            initial = null,
            onDismiss = { showOrgDialog = false },
            onSave = { name, type, industry, commune, region ->
                vm.addOrganization(name, type, industry, commune, region)
                showOrgDialog = false
            }
        )
    }

    orgToEdit?.let { org ->
        OrganizationDialog(
            initial = org,
            onDismiss = { orgToEdit = null },
            onSave = { name, type, industry, commune, region ->
                vm.updateOrganization(org.id, name, type, industry, commune, region)
                orgToEdit = null
            }
        )
    }

    orgToDelete?.let { org ->
        ConfirmDialog(
            title = "Eliminar organización",
            text = "Se eliminará \"${org.name}\" y sus contactos. Si tiene eventos asociados, no se podrá eliminar.",
            onDismiss = { orgToDelete = null },
            onConfirm = {
                orgToDelete = null
                vm.deleteOrganization(org.id)
            }
        )
    }

    contactToEdit?.let { c ->
        val orgName = vm.organizations.firstOrNull { it.id == c.organizationId }?.name ?: ""
        ContactDialog(
            orgName = orgName,
            initial = c,
            onDismiss = { contactToEdit = null },
            onSave = { name, title, area, email, phone ->
                vm.updateContact(c.id, name, title, area, email, phone)
                contactToEdit = null
            }
        )
    }

    contactToDelete?.let { c ->
        ConfirmDialog(
            title = "Eliminar contacto",
            text = "Se eliminará el contacto \"${c.name}\".",
            onDismiss = { contactToDelete = null },
            onConfirm = {
                contactToDelete = null
                vm.deleteContact(c.id)
            }
        )
    }

    contactFor?.let { org ->
        ContactDialog(
            orgName = org.name,
            initial = null,
            onDismiss = { contactFor = null },
            onSave = { name, title, area, email, phone ->
                vm.addContact(org.id, name, title, area, email, phone)
                contactFor = null
            }
        )
    }
}

@Composable
private fun OrganizationDialog(
    initial: Organization?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var typeIdx by remember {
        mutableStateOf(if (initial != null) Catalog.orgTypes.indexOf(initial.type).coerceAtLeast(0) else 0)
    }
    var industry by remember { mutableStateOf(initial?.industry ?: "") }
    var commune by remember { mutableStateOf(initial?.commune ?: "") }
    var region by remember { mutableStateOf(initial?.region ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nueva organización (ficticia)" else "Editar organización") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppTextField("Nombre", name, { name = it })
                DropdownField("Tipo", Catalog.orgTypes, Catalog.orgTypes[typeIdx], { typeIdx = it })
                AppTextField("Rubro", industry, { industry = it })
                AppTextField("Comuna", commune, { commune = it })
                AppTextField("Región", region, { region = it })
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isBlank() || commune.isBlank() || region.isBlank()) {
                    error = "Completa nombre, comuna y región"
                } else {
                    onSave(name.trim(), Catalog.orgTypes[typeIdx], industry.trim(), commune.trim(), region.trim())
                }
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun ContactDialog(
    orgName: String,
    initial: Contact?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var title by remember { mutableStateOf(initial?.position ?: "") }
    var areaIdx by remember {
        mutableStateOf(if (initial != null) Catalog.contactAreas.indexOf(initial.area).coerceAtLeast(0) else 0)
    }
    var email by remember { mutableStateOf(initial?.email ?: "") }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nuevo contacto ficticio · $orgName" else "Editar contacto · $orgName") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppTextField("Nombre ficticio", name, { name = it })
                AppTextField("Cargo o función", title, { title = it })
                DropdownField("Área", Catalog.contactAreas, Catalog.contactAreas[areaIdx], { areaIdx = it })
                AppTextField("Correo ficticio", email, { email = it })
                AppTextField("Teléfono ficticio", phone, { phone = it })
                Text("No ingreses datos reales de personas.", style = MaterialTheme.typography.bodySmall)
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isBlank()) {
                    error = "El nombre es obligatorio"
                } else if (email.isNotBlank() && !email.contains("@")) {
                    error = "El correo no es válido"
                } else {
                    onSave(name.trim(), title.trim(), Catalog.contactAreas[areaIdx], email.trim(), phone.trim())
                }
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
