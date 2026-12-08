package com.example.julioyclaudioproyecto.data.model

/** Pestañas de la pantalla principal. Cada rol muestra solo algunas. */
enum class AppSection(val icon: String, val label: String) {
    OPORTUNIDADES("📋", "Oportunidades"),
    ACTIVACIONES("📣", "Activaciones"),
    ALERTAS("🔔", "Alertas"),
    ORGANIZACIONES("🏢", "Organizaciones"),
    USUARIOS("👥", "Usuarios"),
    REMOTO("🌐", "Remoto"),
    CUENTA("👤", "Cuenta")
}
