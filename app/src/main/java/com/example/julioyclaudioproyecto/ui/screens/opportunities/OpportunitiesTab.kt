package com.example.julioyclaudioproyecto.ui.screens.opportunities

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.julioyclaudioproyecto.data.model.OpportunityStatus
import com.example.julioyclaudioproyecto.data.model.Priority
import com.example.julioyclaudioproyecto.viewmodel.AppViewModel
import com.example.julioyclaudioproyecto.ui.screens.common.OpportunityCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OpportunitiesTab(vm: AppViewModel) {
    val f = vm.filter
    val userId = vm.currentUser?.id
    // El ejecutivo siempre ve solo sus oportunidades (lo fuerza el rol), por eso no necesita el filtro.
    val onlyMine = vm.currentUser?.let { it.role.forcedResponsible(it.id) != null } ?: false

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Text(
            if (onlyMine) "Mis oportunidades" else "Oportunidades",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
        )
        OutlinedTextField(
            value = f.text,
            onValueChange = { vm.updateFilter(f.copy(text = it)) },
            label = { Text("Buscar por oportunidad, evento u organización") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 4.dp)) {
            item {
                FilterChip(
                    selected = f.status == null,
                    onClick = { vm.updateFilter(f.copy(status = null)) },
                    label = { Text("Todos los estados") }
                )
            }
            items(OpportunityStatus.entries) { s ->
                FilterChip(
                    selected = f.status == s.name,
                    onClick = { vm.updateFilter(f.copy(status = s.name)) },
                    label = { Text(s.label) }
                )
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 4.dp)) {
            if (!onlyMine) item {
                FilterChip(
                    selected = f.responsibleId != null,
                    onClick = {
                        vm.updateFilter(f.copy(responsibleId = if (f.responsibleId == null) userId else null))
                    },
                    label = { Text("Solo mías") }
                )
            }
            item {
                FilterChip(
                    selected = f.priority == null,
                    onClick = { vm.updateFilter(f.copy(priority = null)) },
                    label = { Text("Toda prioridad") }
                )
            }
            items(Priority.entries) { p ->
                FilterChip(
                    selected = f.priority == p.name,
                    onClick = { vm.updateFilter(f.copy(priority = p.name)) },
                    label = { Text(p.label) }
                )
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 4.dp)) {
            item {
                FilterChip(
                    selected = f.region == null,
                    onClick = { vm.updateFilter(f.copy(region = null)) },
                    label = { Text("Todas las regiones") }
                )
            }
            items(vm.regions) { r ->
                FilterChip(
                    selected = f.region == r,
                    onClick = { vm.updateFilter(f.copy(region = r)) },
                    label = { Text(r) }
                )
            }
        }

        Text(
            "${vm.opportunities.size} oportunidades (ordenadas por fecha del evento)",
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(vertical = 4.dp)
        )

        if (vm.opportunities.isEmpty()) {
            Text("No hay oportunidades que coincidan con los filtros.", style = MaterialTheme.typography.bodyMedium)
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 88.dp)
        ) {
            items(vm.opportunities, key = { it.id }) { o ->
                OpportunityCard(o) { vm.openDetail(o.id) }
            }
        }
    }
}
