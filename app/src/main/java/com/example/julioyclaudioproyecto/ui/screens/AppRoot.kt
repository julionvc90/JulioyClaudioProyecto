package com.example.julioyclaudioproyecto.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import com.example.julioyclaudioproyecto.viewmodel.AuthViewModel
import com.example.julioyclaudioproyecto.viewmodel.RemoteViewModels
import com.example.julioyclaudioproyecto.viewmodel.Route
import com.example.julioyclaudioproyecto.ui.screens.home.HomeScreen
import com.example.julioyclaudioproyecto.ui.screens.login.LoginScreen
import com.example.julioyclaudioproyecto.ui.screens.opportunities.DetailScreen
import com.example.julioyclaudioproyecto.ui.screens.opportunities.OpportunityFormScreen

@Composable
fun AppRoot(auth: AuthViewModel, app: AppViewModel, remote: RemoteViewModels) {
    val context = LocalContext.current

    LaunchedEffect(app.message) {
        app.message?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            app.consumeMessage()
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        val user = auth.user
        when {
            auth.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            user == null -> LoginScreen(auth)

            else -> {
                LaunchedEffect(user.id) { app.start(user) }
                BackHandler(enabled = app.route != Route.Home) { app.back() }

                when (val r = app.route) {
                    Route.Home -> HomeScreen(app, remote, onLogout = {
                        auth.logout()
                        app.reset()
                    })
                    is Route.Detail -> DetailScreen(app, r.id)
                    Route.NewOpportunity -> OpportunityFormScreen(app)
                    is Route.EditOpportunity -> {
                        val d = app.detail?.takeIf { it.view.id == r.id }
                        if (d == null) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        } else {
                            OpportunityFormScreen(app, d)
                        }
                    }
                }
            }
        }
    }
}
