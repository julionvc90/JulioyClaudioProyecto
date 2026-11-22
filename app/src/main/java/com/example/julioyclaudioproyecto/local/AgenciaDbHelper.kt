package com.example.julioyclaudioproyecto.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.core.content.contentValuesOf
import com.example.julioyclaudioproyecto.data.model.ActionType
import com.example.julioyclaudioproyecto.data.model.OpportunityStatus
import com.example.julioyclaudioproyecto.data.model.OpportunityType
import com.example.julioyclaudioproyecto.data.model.Priority

class AgenciaDbHelper private constructor(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME = "agencia.db"
        private const val DB_VERSION = 1

        @Volatile
        private var instance: AgenciaDbHelper? = null

        fun get(context: Context): AgenciaDbHelper = instance ?: synchronized(this) {
            instance ?: AgenciaDbHelper(context.applicationContext).also { instance = it }
        }

        private val TABLES = listOf(
            "users", "organizations", "contacts", "events", "opportunities",
            "follow_ups", "status_changes", "activation_results"
        )

        private val SCHEMA = listOf(
            """CREATE TABLE users (
                id INTEGER PRIMARY KEY, name TEXT NOT NULL, email TEXT NOT NULL UNIQUE,
                password TEXT NOT NULL, profile TEXT NOT NULL, zone TEXT NOT NULL,
                active INTEGER NOT NULL DEFAULT 1)""",
            """CREATE TABLE organizations (
                id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, type TEXT NOT NULL,
                industry TEXT NOT NULL DEFAULT '', commune TEXT NOT NULL, region TEXT NOT NULL)""",
            """CREATE TABLE contacts (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                organization_id INTEGER NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
                name TEXT NOT NULL, job_title TEXT NOT NULL DEFAULT '', area TEXT NOT NULL,
                email TEXT NOT NULL DEFAULT '', phone TEXT NOT NULL DEFAULT '')""",
            """CREATE TABLE events (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                organization_id INTEGER NOT NULL REFERENCES organizations(id),
                name TEXT NOT NULL, type TEXT NOT NULL, start_date INTEGER NOT NULL,
                end_date INTEGER NOT NULL, schedule TEXT NOT NULL DEFAULT '',
                commune TEXT NOT NULL, region TEXT NOT NULL, target_audience TEXT NOT NULL DEFAULT '',
                expected_attendees INTEGER NOT NULL DEFAULT 0, conditions TEXT NOT NULL DEFAULT '',
                reference_cost INTEGER NOT NULL DEFAULT 0)""",
            """CREATE TABLE opportunities (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                event_id INTEGER NOT NULL REFERENCES events(id),
                responsible_id INTEGER NOT NULL REFERENCES users(id),
                name TEXT NOT NULL, type TEXT NOT NULL, source TEXT NOT NULL DEFAULT '',
                detected_date INTEGER NOT NULL, priority TEXT NOT NULL, potential INTEGER NOT NULL,
                status TEXT NOT NULL, last_update INTEGER NOT NULL, notes TEXT NOT NULL DEFAULT '')""",
            """CREATE TABLE follow_ups (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                opportunity_id INTEGER NOT NULL REFERENCES opportunities(id) ON DELETE CASCADE,
                user_id INTEGER NOT NULL REFERENCES users(id),
                action_type TEXT NOT NULL, action_date INTEGER NOT NULL,
                outcome TEXT NOT NULL DEFAULT '', next_action TEXT NOT NULL DEFAULT '',
                next_date INTEGER, next_done INTEGER NOT NULL DEFAULT 0,
                notes TEXT NOT NULL DEFAULT '')""",
            """CREATE TABLE status_changes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                opportunity_id INTEGER NOT NULL REFERENCES opportunities(id) ON DELETE CASCADE,
                from_status TEXT NOT NULL, to_status TEXT NOT NULL,
                change_date INTEGER NOT NULL, user_id INTEGER NOT NULL REFERENCES users(id))""",
            """CREATE TABLE activation_results (
                opportunity_id INTEGER PRIMARY KEY REFERENCES opportunities(id) ON DELETE CASCADE,
                result_date INTEGER NOT NULL, attendees INTEGER NOT NULL,
                contacts_generated INTEGER NOT NULL, interested INTEGER NOT NULL,
                signups INTEGER NOT NULL, rating INTEGER NOT NULL, lessons TEXT NOT NULL DEFAULT '')"""
        )
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        SCHEMA.forEach { db.execSQL(it) }
        DemoData.insert(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        TABLES.reversed().forEach { db.execSQL("DROP TABLE IF EXISTS $it") }
        onCreate(db)
    }
}

internal object DemoData {
    private const val DAY = 86_400_000L

    fun insert(db: SQLiteDatabase) {
        val now = System.currentTimeMillis()

        fun ins(table: String, vararg v: Pair<String, Any?>): Long =
            db.insertOrThrow(table, null, contentValuesOf(*v))

        ins("users", "id" to 1, "name" to "Usuario Demo 1", "email" to "usuario1@demo.cl",
            "password" to "1234", "profile" to "USUARIO", "zone" to "Santiago", "active" to 1)
        ins("users", "id" to 2, "name" to "Usuario Demo 2", "email" to "usuario2@demo.cl",
            "password" to "1234", "profile" to "USUARIO", "zone" to "Santiago", "active" to 1)
        ins("users", "id" to 3, "name" to "Usuario Demo 3", "email" to "usuario3@demo.cl",
            "password" to "1234", "profile" to "USUARIO", "zone" to "Valparaíso", "active" to 1)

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
            ins("follow_ups", "opportunity_id" to opp, "user_id" to 1, "action_type" to type.name,
                "action_date" to (now - daysAgo * DAY), "outcome" to outcome, "next_action" to nextAction,
                "next_date" to (if (nextInDays == null) null else now + nextInDays * DAY),
                "next_done" to 0, "notes" to "")
        }

        opp(e1, 1, "Activación Feria de Beneficios", OpportunityType.JORNADA_BENEFICIOS, "Sitio web", 2,
            Priority.ALTA, 5, OpportunityStatus.CONTACTO_PENDIENTE)

        val p2 = opp(e2, 1, "Activación Día del Trabajador", OpportunityType.ACTIVIDAD_TRABAJADORES, "Referencia", 8,
            Priority.MEDIA, 3, OpportunityStatus.PROPUESTA_ENVIADA)
        followUp(p2, ActionType.INVESTIGACION, 7, "Se identificó al área de Bienestar")
        followUp(p2, ActionType.PRIMER_CONTACTO, 5, "Contacto receptivo")
        followUp(p2, ActionType.ENVIO_PROPUESTA, 4, "Propuesta ficticia enviada", "Llamar para confirmar recepción", -2)

        val p3 = opp(e3, 1, "Stand Feria Empresarial", OpportunityType.FERIA_EMPRESARIAL, "Red social", 10,
            Priority.ALTA, 4, OpportunityStatus.EN_ESPERA)
        followUp(p3, ActionType.PRIMER_CONTACTO, 6, "Solicitan antecedentes")
        followUp(p3, ActionType.ENVIO_PROPUESTA, 3, "Propuesta enviada", "Consultar por condiciones", 2)

        val p4 = opp(e4, 1, "Jornada de Bienestar Corporativa", OpportunityType.JORNADA_BENEFICIOS, "Contacto directo", 15,
            Priority.ALTA, 5, OpportunityStatus.CONFIRMADA)
        followUp(p4, ActionType.CONFIRMACION, 2, "Participación confirmada por correo ficticio")

        val p5 = opp(e5, 1, "Feria Institucional Instituto Ejemplo", OpportunityType.FERIA_INSTITUCIONAL, "Referencia", 40,
            Priority.MEDIA, 3, OpportunityStatus.ACTIVACION_REALIZADA)
        followUp(p5, ActionType.CONFIRMACION, 30, "Confirmado")
        ins("activation_results", "opportunity_id" to p5, "result_date" to (now - 20 * DAY), "attendees" to 600,
            "contacts_generated" to 85, "interested" to 40, "signups" to 12, "rating" to 4,
            "lessons" to "Llegar temprano y llevar más material impreso (dato ficticio).")

        val p6 = opp(e6, 1, "Actividad Municipal Rural", OpportunityType.ACTIVIDAD_MUNICIPAL, "Sitio web", 12,
            Priority.BAJA, 2, OpportunityStatus.DESCARTADA)
        followUp(p6, ActionType.RESPUESTA, 3, "No hay espacios disponibles")

        opp(e7, 1, "Encuentro de Emprendedores", OpportunityType.ACTIVACION_COMERCIAL, "Red social", 1,
            Priority.MEDIA, 4, OpportunityStatus.EVENTO_IDENTIFICADO)
    }
}
