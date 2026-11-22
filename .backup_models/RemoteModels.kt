package com.example.julioyclaudioproyecto.data.model

data class RemoteOpportunity(
    val id: Long? = null,
    val nombre: String,
    val organizacion: String,
    val tipo: String,
    val estado: String,
    val prioridad: String,
    val fechaEvento: String,
    val comuna: String,
    val region: String,
    val responsable: String,
    val notas: String
)

data class RemoteOrganization(
    val id: Long? = null,
    val nombre: String,
    val tipo: String,
    val rubro: String,
    val comuna: String,
    val region: String
)
