package com.example.julioyclaudioproyecto.ui.screens.alerts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.julioyclaudioproyecto.data.model.Dates
import com.example.julioyclaudioproyecto.data.model.OpportunityView
import com.example.julioyclaudioproyecto.data.model.PendingAction
import com.example.julioyclaudioproyecto.viewmodel.AppViewModel
import com.example.julioyclaudioproyecto.ui.screens.common.OpportunityCard
import com.example.julioyclaudioproyecto.ui.screens.common.SectionTitle

@Composable
fun AlertsTab(vm: AppViewModel) {
    val a = vm.alerts
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "title") {
            Text("Alertas y recordatorios", style = MaterialTheme.typography.headlineSmall)
        }
        pendingSection("Seguimientos atrasados", a.overdue, { vm.openDetail(it) }) {
            vm.completeNext(it.followUpId, it.opportunityId)
        }
        pendingSection("Seguimientos próximos (7 días)", a.dueSoon, { vm.openDetail(it) }) {
            vm.completeNext(it.followUpId, it.opportunityId)
        }
        oppSection("Eventos próximos (14 días)", a.upcoming) { vm.openDetail(it) }
        oppSection("Oportunidades sin contacto", a.withoutContact) { vm.openDetail(it) }
        oppSection("Propuestas sin respuesta", a.awaiting) { vm.openDetail(it) }
    }
}

private fun LazyListScope.oppSection(title: String, list: List<OpportunityView>, onOpen: (Int) -> Unit) {
    item(key = "h-$title") { SectionTitle("$title (${list.size})") }
    if (list.isEmpty()) {
        item(key = "e-$title") { Text("Sin elementos.", style = MaterialTheme.typography.bodyMedium) }
    } else {
        items(list, key = { "$title-${it.id}" }) { o -> OpportunityCard(o) { onOpen(o.id) } }
    }
}

private fun LazyListScope.pendingSection(
    title: String,
    list: List<PendingAction>,
    onOpen: (Int) -> Unit,
    onDone: (PendingAction) -> Unit
) {
    item(key = "h-$title") { SectionTitle("$title (${list.size})") }
    if (list.isEmpty()) {
        item(key = "e-$title") { Text("Sin elementos.", style = MaterialTheme.typography.bodyMedium) }
    } else {
        items(list, key = { "$title-${it.followUpId}" }) { p ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(p.opportunityName, style = MaterialTheme.typography.titleSmall)
                    Text(
                        "${p.nextAction.ifBlank { "Seguimiento" }} · ${Dates.format(p.nextDate)} (${Dates.relative(p.nextDate)})",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row {
                        TextButton(onClick = { onOpen(p.opportunityId) }) { Text("Ver") }
                        TextButton(onClick = { onDone(p) }) { Text("Marcar hecho") }
                    }
                }
            }
        }
    }
}
