package com.example.julioyclaudioproyecto.ui.screens.remote

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Tab
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.julioyclaudioproyecto.viewmodel.RemoteViewModels

private val sections = listOf("Oportunidades", "Organizaciones", "Posts")

@Composable
fun RemoteTab(remote: RemoteViewModels) {
    var section by rememberSaveable { mutableIntStateOf(0) }

    Column {
        PrimaryTabRow(selectedTabIndex = section) {
            sections.forEachIndexed { index, label ->
                Tab(selected = section == index, onClick = { section = index }, text = { Text(label, maxLines = 1) })
            }
        }
        when (section) {
            0 -> RemoteOpportunitiesScreen(remote.opportunities)
            1 -> RemoteOrganizationsScreen(remote.organizations)
            else -> PostScreen(remote.posts)
        }
    }
}
