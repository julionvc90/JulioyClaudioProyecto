package com.example.julioyclaudioproyecto.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.julioyclaudioproyecto.local.ImageStorage
import com.example.julioyclaudioproyecto.ui.screens.common.AppTextField
import com.example.julioyclaudioproyecto.ui.screens.common.FormMessage
import com.example.julioyclaudioproyecto.ui.screens.common.PhotoSourceButtons
import com.example.julioyclaudioproyecto.ui.screens.common.ProfileAvatar
import com.example.julioyclaudioproyecto.ui.screens.common.SectionTitle
import com.example.julioyclaudioproyecto.ui.screens.common.StatusTag
import com.example.julioyclaudioproyecto.viewmodel.AuthViewModel

/** Mi cuenta: foto de perfil (cámara/galería), datos personales y cambio de contraseña. */
@Composable
fun ProfileTab(auth: AuthViewModel, onLogout: () -> Unit) {
    val user = auth.user ?: return
    var name by rememberSaveable(user.id) { mutableStateOf(user.name) }
    var email by rememberSaveable(user.id) { mutableStateOf(user.email) }
    var zone by rememberSaveable(user.id) { mutableStateOf(user.zone) }
    var phone by rememberSaveable(user.id) { mutableStateOf(user.phone) }
    var photoError by remember { mutableStateOf<String?>(null) }
    var showPassword by remember { mutableStateOf(false) }
    val e = auth.fieldErrors

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Mi cuenta", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.fillMaxWidth())
        ProfileAvatar(user.photoPath, size = 120.dp)
        StatusTag(user.role.label)
        Text(user.role.description, style = MaterialTheme.typography.bodySmall)
        PhotoSourceButtons(
            folder = ImageStorage.PROFILE,
            onPhotoSaved = { photoError = null; auth.updatePhoto(it) },
            onError = { photoError = it }
        )
        if (user.photoPath != null) {
            TextButton(onClick = { auth.updatePhoto(null) }) { Text("Quitar foto") }
        }
        FormMessage(photoError)

        SectionTitle("Datos personales")
        AppTextField("Nombre", name, { name = it }, error = e["name"])
        AppTextField("Correo", email, { email = it }, error = e["email"], keyboardType = KeyboardType.Email)
        AppTextField("Zona", zone, { zone = it }, error = e["zone"])
        AppTextField("Teléfono", phone, { phone = it }, error = e["phone"], keyboardType = KeyboardType.Phone)
        FormMessage(auth.error)
        Button(
            onClick = { auth.updateProfile(name, email, zone, phone) },
            enabled = !auth.busy,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Guardar cambios") }
        OutlinedButton(onClick = { auth.clearMessages(); showPassword = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Cambiar contraseña")
        }

        Spacer(Modifier.height(8.dp))
        Text(
            "MVP académico: todos los datos son ficticios y no se envían mensajes a terceros.",
            style = MaterialTheme.typography.bodySmall
        )
        Button(
            onClick = onLogout,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Cerrar sesión") }
    }

    if (showPassword) {
        ChangePasswordDialog(auth, onDismiss = { showPassword = false; auth.clearMessages() })
    }
}

@Composable
private fun ChangePasswordDialog(auth: AuthViewModel, onDismiss: () -> Unit) {
    var current by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    val e = auth.fieldErrors
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cambiar contraseña") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppTextField("Contraseña actual", current, { current = it }, error = e["current"], password = true)
                AppTextField("Nueva contraseña", password, { password = it }, error = e["password"], password = true)
                AppTextField("Repetir nueva contraseña", confirm, { confirm = it }, error = e["confirm"], password = true)
            }
        },
        confirmButton = {
            TextButton(onClick = { if (auth.changePassword(current, password, confirm)) onDismiss() }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
