package com.example.julioyclaudioproyecto.ui.screens.login

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Column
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
import com.example.julioyclaudioproyecto.ui.screens.common.AppLogo
import com.example.julioyclaudioproyecto.ui.screens.common.AppTextField
import com.example.julioyclaudioproyecto.ui.screens.common.FormMessage
import com.example.julioyclaudioproyecto.viewmodel.AuthScreen
import com.example.julioyclaudioproyecto.viewmodel.AuthViewModel
import com.example.julioyclaudioproyecto.viewmodel.RecoveryStep

/**
 * Recuperación de contraseña en dos pasos:
 * 1) correo registrado, 2) código de verificación + nueva contraseña.
 * El código se muestra en pantalla porque es un MVP sin envío real de correos.
 */
@Composable
fun RecoverPasswordScreen(auth: AuthViewModel) {
    var email by rememberSaveable { mutableStateOf("") }
    var code by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    val e = auth.fieldErrors

    AuthLayout {
        AppLogo(size = 64)
        Spacer(Modifier.height(8.dp))
        Text("Recuperar contraseña", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))
        FormMessage(auth.info, isError = false)

        AnimatedContent(targetState = auth.recoveryStep, label = "recovery") { step ->
            Column {
                when (step) {
                    RecoveryStep.EMAIL -> {
                        Text("Ingresa el correo de tu cuenta y te daremos un código de verificación.",
                            style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(8.dp))
                        AppTextField("Correo", email, { email = it }, error = e["email"], keyboardType = KeyboardType.Email)
                    }
                    RecoveryStep.CODE -> {
                        Text("Cuenta: ${auth.recoveryEmail}", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(8.dp))
                        AppTextField("Código de 6 dígitos", code, { code = it }, error = e["code"], number = true)
                        AppTextField("Nueva contraseña", password, { password = it }, error = e["password"], password = true)
                        AppTextField("Repetir contraseña", confirm, { confirm = it }, error = e["confirm"], password = true)
                    }
                }
            }
        }
        FormMessage(auth.error)
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                if (auth.recoveryStep == RecoveryStep.EMAIL) auth.requestRecovery(email)
                else auth.resetPassword(code, password, confirm)
            },
            enabled = !auth.busy,
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            when {
                auth.busy -> CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                auth.recoveryStep == RecoveryStep.EMAIL -> Text("Enviar código")
                else -> Text("Cambiar contraseña")
            }
        }
        TextButton(onClick = { auth.goTo(AuthScreen.LOGIN) }) { Text("Volver al inicio de sesión") }
    }
}
