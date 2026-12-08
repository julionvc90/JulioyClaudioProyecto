package com.example.julioyclaudioproyecto.validation

import com.example.julioyclaudioproyecto.data.model.Dates
import com.example.julioyclaudioproyecto.data.model.NewOpportunity

/** Valores tal como el usuario los escribe en el formulario de oportunidad. */
data class OpportunityForm(
    val name: String = "",
    val organizationId: Int? = null,
    val type: String = "",
    val source: String = "",
    val eventName: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val schedule: String = "",
    val commune: String = "",
    val region: String = "",
    val audience: String = "",
    val attendees: String = "",
    val conditions: String = "",
    val cost: String = "",
    val priority: String = "",
    val potential: Int = 3,
    val responsibleId: Int? = null,
    val notes: String = ""
)

/** Valida el formulario de oportunidad campo por campo y construye NewOpportunity si todo está bien. */
object OpportunityValidator {

    fun validate(f: OpportunityForm): ValidationResult<NewOpportunity> {
        val start = Dates.parse(f.startDate)
        val end = if (f.endDate.isBlank()) start else Dates.parse(f.endDate)
        val errors = mapOf(
            "name" to Validator.check(f.name, Required("Ingresa el nombre de la oportunidad"), MinLength(3), MaxLength(80)),
            "organization" to if (f.organizationId == null) "Selecciona la organización" else null,
            "eventName" to Validator.check(f.eventName, Required("Ingresa el nombre del evento"), MinLength(3)),
            "startDate" to Validator.check(f.startDate, Required("Ingresa la fecha de inicio"), DateFormat()),
            "endDate" to (Validator.check(f.endDate, DateFormat())
                ?: if (start != null && end != null && end < start) "No puede ser anterior al inicio" else null),
            "commune" to Validator.check(f.commune, Required("Ingresa la comuna")),
            "region" to Validator.check(f.region, Required("Ingresa la región")),
            "attendees" to Validator.check(f.attendees, IntegerRange(0, 1_000_000)),
            "cost" to Validator.check(f.cost, IntegerRange(0)),
            "responsible" to if (f.responsibleId == null) "Selecciona un responsable" else null
        )
        return ValidationResult.of(errors) {
            NewOpportunity(
                organizationId = f.organizationId!!,
                name = f.name.trim(),
                type = f.type,
                source = f.source.trim(),
                priority = f.priority,
                potential = f.potential,
                responsibleId = f.responsibleId!!,
                notes = f.notes.trim(),
                eventName = f.eventName.trim(),
                startDate = start!!,
                endDate = end!!,
                schedule = f.schedule.trim(),
                commune = f.commune.trim(),
                region = f.region.trim(),
                targetAudience = f.audience.trim(),
                expectedAttendees = f.attendees.trim().toIntOrNull() ?: 0,
                conditions = f.conditions.trim(),
                referenceCost = f.cost.trim().toIntOrNull() ?: 0
            )
        }
    }

    /** Formulario de oportunidad del microservicio (fecha en formato AAAA-MM-DD). */
    fun remote(name: String, organization: String, date: String): Map<String, String> =
        AuthValidator.clean(
            "name" to Validator.check(name, Required("Ingresa el nombre"), MinLength(3), MaxLength(80)),
            "organization" to Validator.check(organization, Required("Ingresa la organización")),
            "date" to Validator.check(date, Required("Ingresa la fecha"), IsoDateFormat())
        )
}
