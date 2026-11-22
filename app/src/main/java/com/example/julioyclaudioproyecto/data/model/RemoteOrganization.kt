package com.example.julioyclaudioproyecto.data.model

data class RemoteOrganization(
    val id: Long? = null,
    val nombre: String,
    val tipo: String,
    val rubro: String,
    val comuna: String,
    val region: String
)
