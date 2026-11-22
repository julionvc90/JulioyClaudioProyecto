package com.example.julioyclaudioproyecto.data.model

enum class OpportunityStatus(val label: String) {
    EVENTO_IDENTIFICADO("Evento identificado"),
    CONTACTO_PENDIENTE("Contacto pendiente"),
    CONTACTO_REALIZADO("Contacto realizado"),
    PROPUESTA_ENVIADA("Propuesta enviada"),
    EN_ESPERA("En espera de respuesta"),
    CONFIRMADA("Participación confirmada"),
    DESCARTADA("Oportunidad descartada"),
    ACTIVACION_REALIZADA("Activación realizada"),
    CERRADA("Oportunidad cerrada");

    companion object {
        fun from(name: String): OpportunityStatus =
            entries.firstOrNull { it.name == name } ?: EVENTO_IDENTIFICADO
    }
}
