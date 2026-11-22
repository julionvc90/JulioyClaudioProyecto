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

enum class Priority(val label: String) {
    ALTA("Alta"), MEDIA("Media"), BAJA("Baja");

    companion object {
        fun from(name: String): Priority = entries.firstOrNull { it.name == name } ?: MEDIA
    }
}

enum class OpportunityType(val label: String) {
    EVENTO_CORPORATIVO("Evento corporativo"),
    FERIA_EMPRESARIAL("Feria empresarial"),
    ACTIVIDAD_MUNICIPAL("Actividad municipal"),
    JORNADA_BENEFICIOS("Jornada de beneficios"),
    FERIA_INSTITUCIONAL("Feria institucional"),
    ACTIVIDAD_TRABAJADORES("Actividad de trabajadores"),
    ACTIVACION_COMERCIAL("Activación comercial"),
    OTRA("Otra instancia relevante");

    companion object {
        fun from(name: String): OpportunityType = entries.firstOrNull { it.name == name } ?: OTRA
    }
}

enum class ActionType(val label: String) {
    INVESTIGACION("Investigación inicial"),
    BUSQUEDA_CONTACTO("Búsqueda de contacto"),
    PRIMER_CONTACTO("Primer contacto"),
    ENVIO_PRESENTACION("Envío de presentación"),
    ENVIO_PROPUESTA("Envío de propuesta"),
    SOLICITUD_ANTECEDENTES("Solicitud de antecedentes"),
    REUNION("Reunión"),
    LLAMADA("Llamada"),
    SEGUIMIENTO("Seguimiento"),
    RESPUESTA("Recepción de respuesta"),
    CONFIRMACION("Confirmación"),
    CIERRE("Cierre");

    companion object {
        fun from(name: String): ActionType = entries.firstOrNull { it.name == name } ?: SEGUIMIENTO
    }
}

object Catalog {
    val orgTypes = listOf(
        "Empresa", "Municipalidad", "Institución pública", "Institución privada",
        "Organizador de eventos", "Centro comercial", "Asociación", "Otra entidad"
    )
    val contactAreas = listOf(
        "Eventos", "Activaciones", "Marketing", "Comunicaciones",
        "Recursos Humanos", "Bienestar", "Beneficios", "Administración"
    )
}

data class User(
    val id: Int, val name: String, val email: String, val zone: String
)

data class Organization(
    val id: Int, val name: String, val type: String, val industry: String,
    val commune: String, val region: String
)

data class Contact(
    val id: Int, val organizationId: Int, val name: String, val position: String,
    val area: String, val email: String, val phone: String
)

data class Event(
    val id: Int, val organizationId: Int, val name: String, val type: String,
    val startDate: Long, val endDate: Long, val schedule: String,
    val commune: String, val region: String, val targetAudience: String,
    val expectedAttendees: Int, val conditions: String, val referenceCost: Int
)

data class OpportunityView(
    val id: Int, val eventId: Int, val responsibleId: Int, val name: String, val type: String,
    val source: String, val detectedDate: Long, val priority: String, val potential: Int,
    val status: String, val lastUpdate: Long, val notes: String,
    val eventName: String, val eventDate: Long, val commune: String, val region: String,
    val orgName: String, val responsibleName: String
)

data class FollowUp(
    val id: Int, val opportunityId: Int, val userId: Int, val userName: String,
    val actionType: String, val date: Long, val result: String, val nextAction: String,
    val nextDate: Long?, val nextDone: Boolean, val notes: String
)

data class StatusChange(
    val id: Int, val fromStatus: String, val toStatus: String, val date: Long, val userName: String
)

data class ActivationResult(
    val opportunityId: Int, val date: Long, val attendees: Int, val contactsGenerated: Int,
    val interested: Int, val signups: Int, val rating: Int, val lessons: String
)

data class NewOpportunity(
    val organizationId: Int, val name: String, val type: String, val source: String,
    val priority: String, val potential: Int, val responsibleId: Int, val notes: String,
    val eventName: String, val startDate: Long, val endDate: Long, val schedule: String,
    val commune: String, val region: String, val targetAudience: String,
    val expectedAttendees: Int, val conditions: String, val referenceCost: Int
)

data class NewFollowUp(
    val opportunityId: Int, val userId: Int, val actionType: String, val result: String,
    val nextAction: String, val nextDate: Long?, val notes: String
)

data class OppFilter(
    val text: String = "",
    val status: String? = null,
    val priority: String? = null,
    val region: String? = null,
    val responsibleId: Int? = null,
    val statusIn: List<String>? = null
)

data class PendingAction(
    val followUpId: Int, val opportunityId: Int, val opportunityName: String,
    val nextAction: String, val nextDate: Long
)

data class AlertsData(
    val upcoming: List<OpportunityView> = emptyList(),
    val withoutContact: List<OpportunityView> = emptyList(),
    val awaiting: List<OpportunityView> = emptyList(),
    val overdue: List<PendingAction> = emptyList(),
    val dueSoon: List<PendingAction> = emptyList()
)

data class OpportunityDetail(
    val view: OpportunityView,
    val event: Event,
    val organization: Organization,
    val contacts: List<Contact>,
    val followUps: List<FollowUp>,
    val statusChanges: List<StatusChange>,
    val result: ActivationResult?
)
