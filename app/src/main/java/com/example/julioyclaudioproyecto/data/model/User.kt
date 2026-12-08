package com.example.julioyclaudioproyecto.data.model

/** Usuario de la app. El rol define qué puede ver y hacer. */
data class User(
    val id: Int,
    val name: String,
    val email: String,
    val zone: String,
    val role: UserRole = UserRole.Ejecutivo,
    val phone: String = "",
    val photoPath: String? = null,
    val active: Boolean = true
)
