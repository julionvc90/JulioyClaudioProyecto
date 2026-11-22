package com.example.julioyclaudioproyecto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.julioyclaudioproyecto.local.AgenciaDbHelper
import com.example.julioyclaudioproyecto.repository.AgenciaRepository
import com.example.julioyclaudioproyecto.local.SessionManager
import com.example.julioyclaudioproyecto.ui.screens.AppRoot
import com.example.julioyclaudioproyecto.viewmodel.AppViewModel
import com.example.julioyclaudioproyecto.viewmodel.AuthViewModel
import com.example.julioyclaudioproyecto.viewmodel.PostViewModel
import com.example.julioyclaudioproyecto.viewmodel.RemoteOpportunityViewModel
import com.example.julioyclaudioproyecto.viewmodel.RemoteOrganizationViewModel
import com.example.julioyclaudioproyecto.viewmodel.RemoteViewModelFactory
import com.example.julioyclaudioproyecto.viewmodel.RemoteViewModels
import com.example.julioyclaudioproyecto.viewmodel.ViewModelFactory
import com.example.julioyclaudioproyecto.ui.theme.JulioyClaudioProyectoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repo = AgenciaRepository(AgenciaDbHelper.get(applicationContext))
        val factory = ViewModelFactory(repo, SessionManager(applicationContext))
        val auth = ViewModelProvider(this, factory)[AuthViewModel::class.java]
        val app = ViewModelProvider(this, factory)[AppViewModel::class.java]

        val remoteFactory = RemoteViewModelFactory()
        val remote = RemoteViewModels(
            posts = ViewModelProvider(this, remoteFactory)[PostViewModel::class.java],
            opportunities = ViewModelProvider(this, remoteFactory)[RemoteOpportunityViewModel::class.java],
            organizations = ViewModelProvider(this, remoteFactory)[RemoteOrganizationViewModel::class.java]
        )

        setContent {
            JulioyClaudioProyectoTheme {
                AppRoot(auth, app, remote)
            }
        }
    }
}
