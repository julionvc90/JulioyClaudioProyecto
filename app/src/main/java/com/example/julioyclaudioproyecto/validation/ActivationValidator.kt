package com.example.julioyclaudioproyecto.validation

import com.example.julioyclaudioproyecto.data.model.ActivationResult
import com.example.julioyclaudioproyecto.data.model.Dates

/** Valores del formulario de resultado de activación. */
data class ResultForm(
    val date: String = "",
    val attendees: String = "",
    val contacts: String = "",
    val interested: String = "",
    val signups: String = "",
    val rating: Int = 3,
    val lessons: String = "",
    val nextActions: String = ""
)

/** Validaciones de la gestión de activaciones: resultado, condiciones, gestiones y evidencias. */
object ActivationValidator {

    fun result(oppId: Int, f: ResultForm): ValidationResult<ActivationResult> {
        val count = IntegerRange(0, 100_000)
        val attendees = f.attendees.trim().toIntOrNull()
        val errors = mapOf(
            "date" to Validator.check(f.date, Required("Ingresa la fecha"), DateFormat()),
            "attendees" to Validator.check(f.attendees, Required("Ingresa los asistentes"), count),
            "contacts" to (Validator.check(f.contacts, Required("Ingresa los contactos"), count)
                ?: exceeds(f.contacts, attendees, "contactos")),
            "interested" to (Validator.check(f.interested, Required("Ingresa los interesados"), count)
                ?: exceeds(f.interested, attendees, "interesados")),
            "signups" to (Validator.check(f.signups, Required("Ingresa las inscripciones"), count)
                ?: exceeds(f.signups, attendees, "inscripciones")),
            "lessons" to Validator.check(f.lessons, Required("Escribe una observación"), MinLength(5), MaxLength(500)),
            "nextActions" to Validator.check(f.nextActions, MaxLength(300))
        )
        return ValidationResult.of(errors) {
            ActivationResult(
                opportunityId = oppId,
                date = Dates.parse(f.date)!!,
                attendees = attendees!!,
                contactsGenerated = f.contacts.trim().toInt(),
                interested = f.interested.trim().toInt(),
                signups = f.signups.trim().toInt(),
                rating = f.rating,
                lessons = f.lessons.trim(),
                nextActions = f.nextActions.trim()
            )
        }
    }

    /** Ninguna cifra puede superar a la cantidad de asistentes. */
    private fun exceeds(value: String, attendees: Int?, what: String): String? {
        val n = value.trim().toIntOrNull() ?: return null
        return if (attendees != null && n > attendees) "Los $what no pueden superar a los asistentes" else null
    }

    fun conditions(text: String): String? =
        Validator.check(text, Required("Describe las condiciones acordadas"), MinLength(5), MaxLength(300))

    fun followUp(result: String, nextAction: String, nextDate: String): Map<String, String> = AuthValidator.clean(
        "result" to Validator.check(result, Required("Indica el resultado de la gestión"), MinLength(3)),
        "nextDate" to (Validator.check(nextDate, DateFormat())
            ?: if (nextAction.isNotBlank() && nextDate.isBlank()) "Indica la fecha de la próxima acción" else null)
    )

    fun evidenceDescription(text: String): String? = Validator.check(text, MaxLength(120))
}
