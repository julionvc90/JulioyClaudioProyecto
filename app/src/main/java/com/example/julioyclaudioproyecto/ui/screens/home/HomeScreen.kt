package com.example.julioyclaudioproyecto.ui.screens.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.julioyclaudioproyecto.data.model.AppSection
import com.example.julioyclaudioproyecto.data.model.Permission
import com.example.julioyclaudioproyecto.ui.screens.activations.ActivationsTab
import com.example.julioyclaudioproyecto.ui.screens.admin.UsersTab
import com.example.julioyclaudioproyecto.ui.screens.alerts.AlertsTab
import com.example.julioyclaudioproyecto.ui.screens.opportunities.OpportunitiesTab
import com.example.julioyclaudioproyecto.ui.screens.organizations.OrganizationsTab
import com.example.julioyclaudioproyecto.ui.screens.profile.ProfileTab
import com.example.julioyclaudioproyecto.ui.screens.remote.RemoteTab
import com.example.julioyclaudioproyecto.viewmodel.AppViewModel
import com.example.julioyclaudioproyecto.viewmodel.AuthViewModel
import com.example.julioyclaudioproyecto.viewmodel.RemoteViewModels

/**
 * Pantalla principal. Las pestañas dependen del rol del usuario (UserRole.sections):
 * así cada perfil ve solo su vista.
 */
@Composable
fun HomeScreen(vm: AppViewModel, auth: AuthViewModel, remote: RemoteViewModels, onLogout: () -> Unit) {
    val role = vm.currentUser?.role ?: return
    val sections = role.sections
    val current = if (vm.section in sections) vm.section else sections.first()

    Scaffold(
        bottomBar = {
            NavigationBar {
                sections.forEach { s ->
                    NavigationBarItem(
                        selected = current == s,
                        onClick = { vm.section = s },
                        icon = { Text(s.icon) },
                        label = {
                            Text(
                                s.label, maxLines = 1, softWrap = false,
                                overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall
                            )
                        }
                    )
                }
            }
        },
        floatingActionButton = {
            // El botón aparece/desaparece con animación según la pestaña y el permiso.
            AnimatedVisibility(
                visible = current == AppSection.OPORTUNIDADES && vm.can(Permission.CREAR_OPORTUNIDAD),
                enter = scaleIn() + fadeIn(),
                exit = scaleOut() + fadeOut()
            ) {
                ExtendedFloatingActionButton(onClick = { vm.openNew() }) {
                    Text("+ Nueva oportunidad", modifier = Modifier.padding(horizontal = 8.dp))
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            AnimatedContent(
                targetState = current,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "section"
            ) { s ->
                when (s) {
                    AppSection.OPORTUNIDADES -> OpportunitiesTab(vm)
                    AppSection.ACTIVACIONES -> ActivationsTab(vm)
                    AppSection.ALERTAS -> AlertsTab(vm)
                    AppSection.ORGANIZACIONES -> OrganizationsTab(vm)
                    AppSection.USUARIOS -> UsersTab(vm)
                    AppSection.REMOTO -> RemoteTab(remote)
                    AppSection.CUENTA -> ProfileTab(auth, onLogout)
                }
            }
        }
    }
}
