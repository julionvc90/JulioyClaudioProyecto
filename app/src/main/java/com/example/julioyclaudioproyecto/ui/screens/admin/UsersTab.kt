package com.example.julioyclaudioproyecto.ui.screens.admin

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.julioyclaudioproyecto.data.model.UserRole
import com.example.julioyclaudioproyecto.ui.screens.common.DropdownField
import com.example.julioyclaudioproyecto.ui.screens.common.ProfileAvatar
import com.example.julioyclaudioproyecto.ui.screens.common.StatusTag
import com.example.julioyclaudioproyecto.viewmodel.AppViewModel

/** Vista del administrador: lista de usuarios, cambio de rol y activación/desactivación. */
@Composable
fun UsersTab(vm: AppViewModel) {
    val me = vm.currentUser?.id
    val roles = UserRole.all
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Text(
            "Usuarios y roles",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(top = 16.dp)
        )
        Text(
            "Cada rol tiene privilegios distintos. Las cuentas nuevas parten como ${UserRole.default.label}.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        RoleSummary()
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
            items(vm.allUsers, key = { it.id }) { u ->
                Card(
                    modifier = Modifier.fillMaxWidth().animateContentSize(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (u.active) MaterialTheme.colorScheme.surfaceVariant
                        else MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ProfileAvatar(u.photoPath, size = 44.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(u.name + if (u.id == me) " (tú)" else "", style = MaterialTheme.typography.titleSmall)
                                Text(u.email, style = MaterialTheme.typography.bodySmall)
                            }
                            Switch(
                                checked = u.active,
                                enabled = u.id != me,
                                onCheckedChange = { vm.setUserActive(u.id, it) }
                            )
                        }
                        DropdownField(
                            "Rol", roles.map { it.label }, u.role.label,
                            { vm.changeRole(u.id, roles[it]) },
                            enabled = u.id != me
                        )
                    }
                }
            }
        }
    }
}

/** Los 4 roles en etiquetas que bajan de línea si no caben en el ancho. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RoleSummary() {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        UserRole.all.forEach { StatusTag(it.label) }
    }
}
