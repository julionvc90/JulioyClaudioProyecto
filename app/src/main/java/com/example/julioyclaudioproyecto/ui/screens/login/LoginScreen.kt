package com.example.julioyclaudioproyecto.ui.screens.login

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.julioyclaudioproyecto.ui.screens.common.AppLogo
import com.example.julioyclaudioproyecto.ui.screens.common.AppTextField
import com.example.julioyclaudioproyecto.ui.screens.common.FormMessage
import com.example.julioyclaudioproyecto.viewmodel.AuthScreen
import com.example.julioyclaudioproyecto.viewmodel.AuthViewModel

@Composable
fun LoginScreen(auth: AuthViewModel) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    val errors = auth.fieldErrors

    // Animación de entrada del logo: crece con efecto resorte.
    var visible by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val logoScale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.4f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "logo"
    )

    AuthLayout {
        AppLogo(size = 96, modifier = Modifier.scale(logoScale))
        Spacer(Modifier.height(12.dp))
        Text("ActivaPro", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        Text(
            "Gestión de oportunidades y activaciones corporativas",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))

        FormMessage(auth.info, isError = false)
        AppTextField(
            "Correo", email, { email = it; auth.clearMessages() },
            error = errors["email"], keyboardType = KeyboardType.Email
        )
        Spacer(Modifier.height(8.dp))
        AppTextField("Contraseña", password, { password = it }, error = errors["password"], password = true)
        FormMessage(auth.error)
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = { auth.login(email, password) },
            enabled = !auth.busy,
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            if (auth.busy) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
            else Text("Ingresar")
        }
        TextButton(onClick = { auth.goTo(AuthScreen.RECOVER) }) { Text("¿Olvidaste tu contraseña?") }
        TextButton(onClick = { auth.goTo(AuthScreen.REGISTER) }) { Text("¿No tienes cuenta? Regístrate") }

        Spacer(Modifier.height(16.dp))
        Text("Cuentas de prueba (clave demo123):", style = MaterialTheme.typography.labelLarge)
        Text(
            "admin@demo.cl · supervisor@demo.cl\nejecutivo1@demo.cl · activaciones@demo.cl",
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center
        )
    }
}

/** Contenedor común de las pantallas de ingreso: centrado, con scroll y márgenes seguros. */
@Composable
fun AuthLayout(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) { content() }
}
