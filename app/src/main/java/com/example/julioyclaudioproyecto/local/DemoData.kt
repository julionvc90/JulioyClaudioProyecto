package com.example.julioyclaudioproyecto.local

import android.database.sqlite.SQLiteDatabase
import androidx.core.content.contentValuesOf
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.julioyclaudioproyecto.data.model.ActionType
import com.example.julioyclaudioproyecto.data.model.OpportunityStatus
import com.example.julioyclaudioproyecto.data.model.OpportunityType
import com.example.julioyclaudioproyecto.data.model.Priority
import com.example.julioyclaudioproyecto.data.model.UserRole

/** Datos ficticios que se cargan la primera vez que se crea la base de datos. */
internal object DemoData {
    private const val DAY = 86_400_000L

    /** Contraseña de todas las cuentas de prueba. */
    const val DEMO_PASSWORD = "demo123"

    const val ADMIN = 1
    const val SUPERVISOR = 2
    const val EJECUTIVO_1 = 3
    const val EJECUTIVO_2 = 4
    const val ACTIVACIONES = 5

    fun insert(db: SupportSQLiteDatabase) {
        val now = System.currentTimeMillis()

        fun ins(table: String, vararg v: Pair<String, Any?>): Long =
            db.insert(table, SQLiteDatabase.CONFLICT_ABORT, contentValuesOf(*v))

        val pass = PasswordHasher.hash(DEMO_PASSWORD)
        fun user(id: Int, name: String, email: String, role: UserRole, zone: String) =
            ins("users", "id" to id, "name" to name, "email" to email, "password_hash" to pass,
                "role" to role.code, "zone" to zone, "phone" to "", "active" to 1)

        user(ADMIN, "Administrador Demo", "admin@demo.cl", UserRole.Administrador, "Santiago")
        user(SUPERVISOR, "Supervisora Demo", "supervisor@demo.cl", UserRole.Supervisor, "Santiago")
        user(EJECUTIVO_1, "Ejecutivo Demo 1", "ejecutivo1@demo.cl", UserRole.Ejecutivo, "Santiago")
        user(EJECUTIVO_2, "Ejecutivo Demo 2", "ejecutivo2@demo.cl", UserRole.Ejecutivo, "Valparaíso")
        user(ACTIVACIONES, "Activaciones Demo", "activaciones@demo.cl", UserRole.Activaciones, "Santiago")

        fun org(name: String, type: String, industry: String, commune: String, region: String): Int =
            ins("organizations", "name" to name, "type" to type, "industry" to industry,
                "commune" to commune, "region" to region).toInt()

        val o1 = org("Municipalidad Ciudad Demo", "Municipalidad", "Servicios públicos", "Puente Alto", "Región Metropolitana")
        val o2 = org("Empresa Ficticia S.A.", "Empresa", "Retail", "Santiago", "Región Metropolitana")
        val o3 = org("Asociación Demo de Ferias", "Organizador de eventos", "Eventos", "Valparaíso", "Región de Valparaíso")
        val o4 = org("Instituto Ejemplo", "Institución privada", "Educación", "Concepción", "Región del Biobío")
        val o5 = org("Centro Comercial Demo Plaza", "Centro comercial", "Retail", "La Serena", "Región de Coquimbo")

        fun contact(org: Int, name: String, title: String, area: String, n: Int) {
            ins("contacts", "organization_id" to org, "name" to name, "job_title" to title, "area" to area,
                "email" to "contacto$n@demo.example", "phone" to "+56 9 0000 000$n")
        }
        contact(o1, "Contacto Uno", "Encargado de Eventos", "Eventos", 1)
        contact(o1, "Contacto Dos", "Coordinadora de Beneficios", "Beneficios", 2)
        contact(o2, "Contacto Tres", "Jefa de Bienestar", "Bienestar", 3)
        contact(o3, "Contacto Cuatro", "Productor de Ferias", "Activaciones", 4)
        contact(o4, "Contacto Cinco", "Analista de Comunicaciones", "Comunicaciones", 5)
        contact(o5, "Contacto Seis", "Administrador", "Administración", 6)

        fun event(org: Int, name: String, type: OpportunityType, startDays: Int, schedule: String,
                  commune: String, region: String, audience: String, attendees: Int,
                  conditions: String, cost: Int): Int {
            val start = now + startDays * DAY
            return ins("events", "organization_id" to org, "name" to name, "type" to type.name,
                "start_date" to start, "end_date" to start, "schedule" to schedule,
                "commune" to commune, "region" to region, "target_audience" to audience,
                "expected_attendees" to attendees, "conditions" to conditions,
                "reference_cost" to cost).toInt()
        }

        val e1 = event(o1, "Feria de Beneficios Demo", OpportunityType.JORNADA_BENEFICIOS, 6, "10:00 - 17:00",
            "Puente Alto", "Región Metropolitana", "Funcionarios y familias", 800, "Stand de 3x3 m", 150000)
        val e2 = event(o2, "Día del Trabajador Demo", OpportunityType.ACTIVIDAD_TRABAJADORES, 18, "09:00 - 15:00",
            "Santiago", "Región Metropolitana", "Trabajadores", 400, "Requiere inscripción previa", 90000)
        val e3 = event(o3, "Feria Empresarial Demo", OpportunityType.FERIA_EMPRESARIAL, 40, "10:00 - 18:00",
            "Valparaíso", "Región de Valparaíso", "Empresas y público general", 2000, "Postulación hasta 15 días antes", 300000)
        val e4 = event(o2, "Jornada de Bienestar Demo", OpportunityType.JORNADA_BENEFICIOS, 3, "11:00 - 16:00",
            "Santiago", "Región Metropolitana", "Colaboradores", 350, "Espacio en hall central", 80000)
        val e5 = event(o4, "Feria Institucional Demo", OpportunityType.FERIA_INSTITUCIONAL, -20, "10:00 - 14:00",
            "Concepción", "Región del Biobío", "Estudiantes y funcionarios", 600, "Stand compartido", 120000)
        val e6 = event(o1, "Actividad Municipal Rural Demo", OpportunityType.ACTIVIDAD_MUNICIPAL, 60, "10:00 - 13:00",
            "Puente Alto", "Región Metropolitana", "Vecinos", 300, "Sin espacio disponible", 0)
        val e7 = event(o5, "Encuentro de Emprendedores Demo", OpportunityType.ACTIVACION_COMERCIAL, 25, "12:00 - 20:00",
            "La Serena", "Región de Coquimbo", "Público general", 1500, "Pendiente de definir", 200000)

        fun opp(event: Int, resp: Int, name: String, type: OpportunityType, source: String, detectedDaysAgo: Int,
                priority: Priority, potential: Int, status: OpportunityStatus): Int {
            val detected = now - detectedDaysAgo * DAY
            val id = ins("opportunities", "event_id" to event, "responsible_id" to resp, "name" to name,
                "type" to type.name, "source" to source, "detected_date" to detected,
                "priority" to priority.name, "potential" to potential, "status" to status.name,
                "last_update" to now, "notes" to "").toInt()
            ins("status_changes", "opportunity_id" to id, "from_status" to "", "to_status" to status.name,
                "change_date" to detected, "user_id" to resp)
            return id
        }

        fun followUp(opp: Int, type: ActionType, daysAgo: Int, outcome: String,
                     nextAction: String = "", nextInDays: Int? = null) {
            ins("follow_ups", "opportunity_id" to opp, "user_id" to EJECUTIVO_1, "action_type" to type.name,
                "action_date" to (now - daysAgo * DAY), "outcome" to outcome, "next_action" to nextAction,
                "next_date" to (if (nextInDays == null) null else now + nextInDays * DAY),
                "next_done" to 0, "notes" to "")
        }

        opp(e1, EJECUTIVO_1, "Activación Feria de Beneficios", OpportunityType.JORNADA_BENEFICIOS, "Sitio web", 2,
            Priority.ALTA, 5, OpportunityStatus.CONTACTO_PENDIENTE)

        val p2 = opp(e2, EJECUTIVO_1, "Activación Día del Trabajador", OpportunityType.ACTIVIDAD_TRABAJADORES, "Referencia", 8,
            Priority.MEDIA, 3, OpportunityStatus.PROPUESTA_ENVIADA)
        followUp(p2, ActionType.INVESTIGACION, 7, "Se identificó al área de Bienestar")
        followUp(p2, ActionType.PRIMER_CONTACTO, 5, "Contacto receptivo")
        followUp(p2, ActionType.ENVIO_PROPUESTA, 4, "Propuesta ficticia enviada", "Llamar para confirmar recepción", -2)

        val p3 = opp(e3, EJECUTIVO_2, "Stand Feria Empresarial", OpportunityType.FERIA_EMPRESARIAL, "Red social", 10,
            Priority.ALTA, 4, OpportunityStatus.EN_ESPERA)
        followUp(p3, ActionType.PRIMER_CONTACTO, 6, "Solicitan antecedentes")
        followUp(p3, ActionType.ENVIO_PROPUESTA, 3, "Propuesta enviada", "Consultar por condiciones", 2)

        val p4 = opp(e4, EJECUTIVO_1, "Jornada de Bienestar Corporativa", OpportunityType.JORNADA_BENEFICIOS, "Contacto directo", 15,
            Priority.ALTA, 5, OpportunityStatus.CONFIRMADA)
        followUp(p4, ActionType.CONFIRMACION, 2, "Participación confirmada por correo ficticio")

        val p5 = opp(e5, EJECUTIVO_1, "Feria Institucional Instituto Ejemplo", OpportunityType.FERIA_INSTITUCIONAL, "Referencia", 40,
            Priority.MEDIA, 3, OpportunityStatus.ACTIVACION_REALIZADA)
        followUp(p5, ActionType.CONFIRMACION, 30, "Confirmado")
        ins("activation_results", "opportunity_id" to p5, "result_date" to (now - 20 * DAY), "attendees" to 600,
            "contacts_generated" to 85, "interested" to 40, "signups" to 12, "rating" to 4,
            "lessons" to "Llegar temprano y llevar más material impreso (dato ficticio).",
            "next_actions" to "Enviar agradecimiento y ofrecer convenio para el próximo semestre.")

        val p6 = opp(e6, EJECUTIVO_1, "Actividad Municipal Rural", OpportunityType.ACTIVIDAD_MUNICIPAL, "Sitio web", 12,
            Priority.BAJA, 2, OpportunityStatus.DESCARTADA)
        followUp(p6, ActionType.RESPUESTA, 3, "No hay espacios disponibles")

        opp(e7, EJECUTIVO_2, "Encuentro de Emprendedores", OpportunityType.ACTIVACION_COMERCIAL, "Red social", 1,
            Priority.MEDIA, 4, OpportunityStatus.EVENTO_IDENTIFICADO)
    }
}
