package com.example.julioyclaudioproyecto.data.model

enum class Priority(val label: String) {
    ALTA("Alta"), MEDIA("Media"), BAJA("Baja");

    companion object {
        fun from(name: String): Priority = entries.firstOrNull { it.name == name } ?: MEDIA
    }
}
