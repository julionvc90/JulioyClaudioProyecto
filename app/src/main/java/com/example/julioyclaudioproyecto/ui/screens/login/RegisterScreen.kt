package com.example.julioyclaudioproyecto.ui.screens.login

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.julioyclaudioproyecto.data.model.UserRole
import com.example.julioyclaudioproyecto.ui.screens.common.AppLogo
import com.example.julioyclaudioproyecto.ui.screens.common.AppTextField
import com.example.julioyclaudioproyecto.ui.screens.common.FormMessage
import com.example.julioyclaudioproyecto.viewmodel.AuthScreen
import com.example.julioyclaudioproyecto.viewmodel.AuthViewModel

/** Registro de usuario. La cuenta nueva parte con el rol por defecto (lo cambia el administrador). */
@Composable
fun RegisterScreen(auth: AuthViewModel) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var zone by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    val e = auth.fieldErrors
    val submitted = e.isNotEmpty() || auth.error != null

    AuthLayout {
        AppLogo(size = 64)
        Spacer(Modifier.height(8.dp))
        Text("Crear cuenta", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Te registrarás como ${UserRole.default.label}. El administrador puede asignarte otro rol.",
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(16.dp))
        AppTextField("Nombre completo", name, { name = it }, error = e["name"], showValid = submitted)
        AppTextField("Correo", email, { email = it }, error = e["email"], showValid = submitted, keyboardType = KeyboardType.Email)
        AppTextField("Zona o comuna de trabajo", zone, { zone = it }, error = e["zone"], showValid = submitted)
        AppTextField("Teléfono (opcional)", phone, { phone = it }, error = e["phone"], keyboardType = KeyboardType.Phone)
        AppTextField("Contraseña (mín. 6, letras y números)", password, { password = it }, error = e["password"], showValid = submitted, password = true)
        AppTextField("Repetir contraseña", confirm, { confirm = it }, error = e["confirm"], showValid = submitted, password = true)
        FormMessage(auth.error)
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = { auth.register(name, email, password, confirm, zone, phone) },
            enabled = !auth.busy,
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            if (auth.busy) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp) else Text("Registrarme")
        }
        TextButton(onClick = { auth.goTo(AuthScreen.LOGIN) }) { Text("Ya tengo cuenta, ingresar") }
    }
}
