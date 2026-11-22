package com.example.julioyclaudioproyecto.ui.screens.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.julioyclaudioproyecto.viewmodel.AppViewModel
import com.example.julioyclaudioproyecto.viewmodel.RemoteViewModels
import com.example.julioyclaudioproyecto.ui.screens.alerts.AlertsTab
import com.example.julioyclaudioproyecto.ui.screens.opportunities.OpportunitiesTab
import com.example.julioyclaudioproyecto.ui.screens.organizations.OrganizationsTab
import com.example.julioyclaudioproyecto.ui.screens.profile.ProfileTab
import com.example.julioyclaudioproyecto.ui.screens.remote.RemoteTab

private data class TabItem(val icon: String, val label: String)

private val tabs = listOf(
    TabItem("📋", "Oportunidades"),
    TabItem("🔔", "Alertas"),
    TabItem("🏢", "Organizaciones"),
    TabItem("🌐", "Remoto"),
    TabItem("👤", "Cuenta")
)

@Composable
fun HomeScreen(vm: AppViewModel, remote: RemoteViewModels, onLogout: () -> Unit) {
    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = vm.tab == index,
                        onClick = { vm.tab = index },
                        icon = { Text(item.icon) },
                        label = { Text(item.label, maxLines = 1) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (vm.tab == 0) {
                ExtendedFloatingActionButton(onClick = { vm.openNew() }) {
                    Text("+ Nueva oportunidad", modifier = Modifier.padding(horizontal = 8.dp))
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (vm.tab) {
                0 -> OpportunitiesTab(vm)
                1 -> AlertsTab(vm)
                2 -> OrganizationsTab(vm)
                3 -> RemoteTab(remote)
                else -> ProfileTab(vm, onLogout)
            }
        }
    }
}
