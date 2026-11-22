package com.example.julioyclaudioproyecto.ui.screens.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.julioyclaudioproyecto.viewmodel.AppViewModel
import com.example.julioyclaudioproyecto.ui.screens.common.InfoRow

@Composable
fun ProfileTab(vm: AppViewModel, onLogout: () -> Unit) {
    val user = vm.currentUser ?: return
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Mi cuenta", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))
        InfoRow("Nombre", user.name)
        InfoRow("Correo", user.email)
        InfoRow("Zona", user.zone)
        Spacer(Modifier.height(16.dp))
        Text(
            "Esta aplicación es un MVP académico: todos los datos son ficticios y no se envían mensajes a terceros.",
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onLogout, modifier = Modifier.fillMaxWidth()) { Text("Cerrar sesión") }
    }
}
