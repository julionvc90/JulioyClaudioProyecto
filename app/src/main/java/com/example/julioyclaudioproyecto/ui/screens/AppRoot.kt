package com.example.julioyclaudioproyecto.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.julioyclaudioproyecto.viewmodel.AppViewModel
import com.example.julioyclaudioproyecto.viewmodel.AuthScreen
import com.example.julioyclaudioproyecto.viewmodel.AuthViewModel
import com.example.julioyclaudioproyecto.viewmodel.RemoteViewModels
import com.example.julioyclaudioproyecto.viewmodel.Route
import com.example.julioyclaudioproyecto.ui.screens.home.HomeScreen
import com.example.julioyclaudioproyecto.ui.screens.login.LoginScreen
import com.example.julioyclaudioproyecto.ui.screens.login.RecoverPasswordScreen
import com.example.julioyclaudioproyecto.ui.screens.login.RegisterScreen
import com.example.julioyclaudioproyecto.ui.screens.opportunities.DetailScreen
import com.example.julioyclaudioproyecto.ui.screens.opportunities.OpportunityFormScreen

/** Decide qué mostrar según el estado: cargando, pantallas de ingreso o la app según la ruta. */
@Composable
fun AppRoot(auth: AuthViewModel, app: AppViewModel, remote: RemoteViewModels) {
    val context = LocalContext.current

    LaunchedEffect(app.message) {
        app.message?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            app.consumeMessage()
        }
    }

    // Con la sesión iniciada, los avisos de la cuenta (perfil, registro) se muestran como Toast.
    LaunchedEffect(auth.info, auth.user == null) {
        val info = auth.info
        if (info != null && auth.user != null) {
            Toast.makeText(context, info, Toast.LENGTH_SHORT).show()
            auth.consumeInfo()
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        val user = auth.user
        // Crossfade: transición suave entre cargando, ingreso y app.
        val stage = when {
            auth.loading -> 0
            user == null -> 1
            else -> 2
        }
        Crossfade(targetState = stage, label = "stage") { s ->
            when (s) {
                0 -> Loading()
                1 -> AnimatedContent(
                    targetState = auth.screen,
                    transitionSpec = {
                        val forward = targetState.ordinal > initialState.ordinal
                        (slideInHorizontally { if (forward) it else -it } + fadeIn()) togetherWith
                            (slideOutHorizontally { if (forward) -it else it } + fadeOut())
                    },
                    label = "auth"
                ) { screen ->
                    when (screen) {
                        AuthScreen.LOGIN -> LoginScreen(auth)
                        AuthScreen.REGISTER -> RegisterScreen(auth)
                        AuthScreen.RECOVER -> RecoverPasswordScreen(auth)
                    }
                }
                else -> if (user != null) {
                    LaunchedEffect(user.id) { app.start(user) }
                    LaunchedEffect(user) { app.syncUser(user) }
                    BackHandler(enabled = app.route != Route.Home) { app.back() }

                    // Las pantallas internas entran deslizándose desde la derecha.
                    AnimatedContent(
                        targetState = app.route,
                        transitionSpec = {
                            val forward = targetState != Route.Home
                            (slideInHorizontally { if (forward) it else -it / 3 } + fadeIn()) togetherWith
                                (slideOutHorizontally { if (forward) -it / 3 else it } + fadeOut())
                        },
                        contentKey = { it::class },
                        label = "route"
                    ) { r ->
                        when (r) {
                            Route.Home -> HomeScreen(app, auth, remote, onLogout = {
                                auth.logout()
                                app.reset()
                            })
                            is Route.Detail -> DetailScreen(app, r.id)
                            Route.NewOpportunity -> OpportunityFormScreen(app)
                            is Route.EditOpportunity -> {
                                val d = app.detail?.takeIf { it.view.id == r.id }
                                if (d == null) Loading() else OpportunityFormScreen(app, d)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Loading() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
}
