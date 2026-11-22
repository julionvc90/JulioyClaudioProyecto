package com.example.julioyclaudioproyecto.data.model

import com.example.julioyclaudioproyecto.data.model.OpportunityStatus.*

object StatusRules {
    fun suggestAfterAction(type: ActionType, current: OpportunityStatus): OpportunityStatus? = when (type) {
        ActionType.PRIMER_CONTACTO ->
            if (current == EVENTO_IDENTIFICADO || current == CONTACTO_PENDIENTE) CONTACTO_REALIZADO else null

        ActionType.ENVIO_PROPUESTA ->
            if (current == EVENTO_IDENTIFICADO || current == CONTACTO_PENDIENTE || current == CONTACTO_REALIZADO)
                PROPUESTA_ENVIADA else null

        ActionType.CONFIRMACION ->
            if (current == ACTIVACION_REALIZADA || current == CERRADA || current == CONFIRMADA) null else CONFIRMADA

        ActionType.CIERRE -> if (current == CERRADA) null else CERRADA

        else -> null
    }
}
