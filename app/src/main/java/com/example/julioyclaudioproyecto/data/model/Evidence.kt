package com.example.julioyclaudioproyecto.data.model

/** Foto de evidencia de una activación, guardada en el almacenamiento interno de la app. */
data class Evidence(
    val id: Int,
    val opportunityId: Int,
    val filePath: String,
    val description: String,
    val createdAt: Long
)
