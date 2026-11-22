package com.example.julioyclaudioproyecto.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class RemoteViewModels(
    val posts: PostViewModel,
    val opportunities: RemoteOpportunityViewModel,
    val organizations: RemoteOrganizationViewModel
)

class RemoteViewModelFactory : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(PostViewModel::class.java) -> PostViewModel() as T
        modelClass.isAssignableFrom(RemoteOpportunityViewModel::class.java) -> RemoteOpportunityViewModel() as T
        modelClass.isAssignableFrom(RemoteOrganizationViewModel::class.java) -> RemoteOrganizationViewModel() as T
        else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}
