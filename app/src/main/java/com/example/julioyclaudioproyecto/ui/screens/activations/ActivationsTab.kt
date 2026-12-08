package com.example.julioyclaudioproyecto.ui.screens.activations

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.julioyclaudioproyecto.data.model.OpportunityStatus
import com.example.julioyclaudioproyecto.ui.screens.common.OpportunityCard
import com.example.julioyclaudioproyecto.viewmodel.AppViewModel

/**
 * Vista de Gestión de activaciones: oportunidades por confirmar, confirmadas (a coordinar)
 * y realizadas (con resultado). Al tocar una se abre el detalle con las acciones de coordinación.
 */
@Composable
fun ActivationsTab(vm: AppViewModel) {
    val groups = listOf(
        "Por confirmar" to listOf(OpportunityStatus.PROPUESTA_ENVIADA, OpportunityStatus.EN_ESPERA),
        "Confirmadas" to listOf(OpportunityStatus.CONFIRMADA),
        "Realizadas" to listOf(OpportunityStatus.ACTIVACION_REALIZADA)
    )
    var selected by rememberSaveable { mutableIntStateOf(1) }
    val statuses = groups[selected].second.map { it.name }
    val list = vm.activations.filter { it.status in statuses }

    Column(Modifier.fillMaxSize()) {
        Text(
            "Activaciones",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
        )
        PrimaryTabRow(selectedTabIndex = selected) {
            groups.forEachIndexed { i, (label, st) ->
                val count = vm.activations.count { o -> st.any { it.name == o.status } }
                Tab(selected = selected == i, onClick = { selected = i }, text = { Text("$label ($count)") })
            }
        }
        if (list.isEmpty()) {
            Text(
                "No hay activaciones en este grupo.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(16.dp)
            )
        }
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            items(list, key = { it.id }) { o -> OpportunityCard(o) { vm.openDetail(o.id) } }
        }
    }
}
