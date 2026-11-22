package com.example.julioyclaudioproyecto.repository

import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import androidx.core.content.contentValuesOf
import com.example.julioyclaudioproyecto.data.model.*
import com.example.julioyclaudioproyecto.local.AgenciaDbHelper

/** Acceso a la base de datos SQLite local de la agencia. */
class AgenciaRepository(private val helper: AgenciaDbHelper) {

    private companion object {
        const val DAY = 86_400_000L
        const val CLOSED = "('DESCARTADA','CERRADA','ACTIVACION_REALIZADA')"

        const val OPP_SELECT = """
            SELECT o.id AS id, o.event_id AS event_id, o.responsible_id AS responsible_id,
                   o.name AS name, o.type AS type, o.source AS source, o.detected_date AS detected_date,
                   o.priority AS priority, o.potential AS potential, o.status AS status,
                   o.last_update AS last_update, o.notes AS notes,
                   e.name AS event_name, e.start_date AS event_date, e.commune AS commune,
                   e.region AS region, g.name AS org_name, u.name AS responsible_name
            FROM opportunities o
            JOIN events e ON e.id = o.event_id
            JOIN organizations g ON g.id = e.organization_id
            JOIN users u ON u.id = o.responsible_id
        """
    }

    private fun Cursor.s(col: String): String = getString(getColumnIndexOrThrow(col)) ?: ""
    private fun Cursor.i(col: String): Int = getInt(getColumnIndexOrThrow(col))
    private fun Cursor.l(col: String): Long = getLong(getColumnIndexOrThrow(col))
    private fun Cursor.lOrNull(col: String): Long? {
        val idx = getColumnIndexOrThrow(col)
        return if (isNull(idx)) null else getLong(idx)
    }

    /** Ejecuta una consulta SQL y convierte cada fila con la función map. */
    private fun <T> query(sql: String, args: List<String> = emptyList(), map: (Cursor) -> T): List<T> =
        helper.readableDatabase.rawQuery(sql, args.toTypedArray()).use { c ->
            val out = ArrayList<T>()
            while (c.moveToNext()) out.add(map(c))
            out
        }

    private fun Cursor.toView() = OpportunityView(
        id = i("id"), eventId = i("event_id"), responsibleId = i("responsible_id"),
        name = s("name"), type = s("type"), source = s("source"),
        detectedDate = l("detected_date"), priority = s("priority"), potential = i("potential"),
        status = s("status"), lastUpdate = l("last_update"), notes = s("notes"),
        eventName = s("event_name"), eventDate = l("event_date"), commune = s("commune"),
        region = s("region"), orgName = s("org_name"), responsibleName = s("responsible_name")
    )

    private fun Cursor.toUser() = User(i("id"), s("name"), s("email"), s("zone"))
    private fun Cursor.toOrg() = Organization(i("id"), s("name"), s("type"), s("industry"), s("commune"), s("region"))
    private fun Cursor.toContact() = Contact(
        i("id"), i("organization_id"), s("name"), s("job_title"), s("area"), s("email"), s("phone")
    )

    private fun Cursor.toEvent() = Event(
        id = i("id"), organizationId = i("organization_id"), name = s("name"), type = s("type"),
        startDate = l("start_date"), endDate = l("end_date"), schedule = s("schedule"),
        commune = s("commune"), region = s("region"), targetAudience = s("target_audience"),
        expectedAttendees = i("expected_attendees"), conditions = s("conditions"),
        referenceCost = i("reference_cost")
    )

    /** Consulta oportunidades con datos de su evento, organización y responsable. */
    private fun queryViews(where: String, args: List<String> = emptyList()): List<OpportunityView> {
        val sql = OPP_SELECT + (if (where.isBlank()) "" else " WHERE $where") + " ORDER BY e.start_date ASC"
        return query(sql, args) { it.toView() }
    }

    /** Valida email y contraseña; retorna el usuario activo o null. */
    fun login(email: String, password: String): User? =
        query(
            "SELECT * FROM users WHERE LOWER(email) = LOWER(?) AND password = ? AND active = 1 LIMIT 1",
            listOf(email, password)
        ) { it.toUser() }.firstOrNull()

    /** Busca un usuario activo por id. */
    fun getUser(id: Int): User? =
        query("SELECT * FROM users WHERE id = ? AND active = 1", listOf(id.toString())) { it.toUser() }.firstOrNull()

    /** Lista los usuarios activos ordenados por nombre. */
    fun users(): List<User> = query("SELECT * FROM users WHERE active = 1 ORDER BY name") { it.toUser() }

    /** Lista las regiones distintas donde hay eventos. */
    fun regions(): List<String> =
        query("SELECT DISTINCT region FROM events ORDER BY region") { it.s("region") }

    /** Lista las oportunidades que cumplen el filtro indicado. */
    fun opportunities(f: OppFilter): List<OpportunityView> {
        val where = mutableListOf<String>()
        val args = mutableListOf<String>()
        if (f.text.isNotBlank()) {
            where.add("(o.name LIKE ? OR e.name LIKE ? OR g.name LIKE ?)")
            val like = "%${f.text.trim()}%"
            repeat(3) { args.add(like) }
        }
        f.status?.let { where.add("o.status = ?"); args.add(it) }
        f.priority?.let { where.add("o.priority = ?"); args.add(it) }
        f.region?.let { where.add("e.region = ?"); args.add(it) }
        f.responsibleId?.let { where.add("o.responsible_id = ?"); args.add(it.toString()) }
        f.statusIn?.let { list ->
            if (list.isNotEmpty()) {
                where.add("o.status IN (${list.joinToString(",") { "?" }})")
                args.addAll(list)
            }
        }
        return queryViews(where.joinToString(" AND "), args)
    }

    /** Crea el evento y la oportunidad en una transacción y registra el estado inicial. */
    fun createOpportunity(n: NewOpportunity, userId: Int): Long {
        val db = helper.writableDatabase
        db.beginTransaction()
        try {
            val now = System.currentTimeMillis()
            val eventId = db.insertOrThrow(
                "events", null,
                contentValuesOf(
                    "organization_id" to n.organizationId, "name" to n.eventName, "type" to n.type,
                    "start_date" to n.startDate, "end_date" to n.endDate, "schedule" to n.schedule,
                    "commune" to n.commune, "region" to n.region, "target_audience" to n.targetAudience,
                    "expected_attendees" to n.expectedAttendees, "conditions" to n.conditions,
                    "reference_cost" to n.referenceCost
                )
            )
            val status = OpportunityStatus.EVENTO_IDENTIFICADO.name
            val oppId = db.insertOrThrow(
                "opportunities", null,
                contentValuesOf(
                    "event_id" to eventId, "responsible_id" to n.responsibleId, "name" to n.name,
                    "type" to n.type, "source" to n.source, "detected_date" to now,
                    "priority" to n.priority, "potential" to n.potential, "status" to status,
                    "last_update" to now, "notes" to n.notes
                )
            )
            db.insertOrThrow(
                "status_changes", null,
                contentValuesOf("opportunity_id" to oppId, "from_status" to "", "to_status" to status,
                    "change_date" to now, "user_id" to userId)
            )
            db.setTransactionSuccessful()
            return oppId
        } finally {
            db.endTransaction()
        }
    }

    /** Actualiza la oportunidad y su evento en una transacción. */
    fun updateOpportunity(oppId: Int, n: NewOpportunity) {
        val db = helper.writableDatabase
        db.beginTransaction()
        try {
            val eventId = db.rawQuery("SELECT event_id FROM opportunities WHERE id = ?", arrayOf(oppId.toString()))
                .use { if (it.moveToFirst()) it.getInt(0) else null } ?: return
            db.update(
                "events",
                contentValuesOf(
                    "organization_id" to n.organizationId, "name" to n.eventName, "type" to n.type,
                    "start_date" to n.startDate, "end_date" to n.endDate, "schedule" to n.schedule,
                    "commune" to n.commune, "region" to n.region, "target_audience" to n.targetAudience,
                    "expected_attendees" to n.expectedAttendees, "conditions" to n.conditions,
                    "reference_cost" to n.referenceCost
                ),
                "id = ?", arrayOf(eventId.toString())
            )
            db.update(
                "opportunities",
                contentValuesOf(
                    "responsible_id" to n.responsibleId, "name" to n.name, "type" to n.type,
                    "source" to n.source, "priority" to n.priority, "potential" to n.potential,
                    "notes" to n.notes, "last_update" to System.currentTimeMillis()
                ),
                "id = ?", arrayOf(oppId.toString())
            )
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    /** Elimina la oportunidad y su evento si ya no tiene otras oportunidades. */
    fun deleteOpportunity(oppId: Int) {
        val db = helper.writableDatabase
        db.beginTransaction()
        try {
            val eventId = db.rawQuery("SELECT event_id FROM opportunities WHERE id = ?", arrayOf(oppId.toString()))
                .use { if (it.moveToFirst()) it.getInt(0) else null }
            db.delete("opportunities", "id = ?", arrayOf(oppId.toString()))
            if (eventId != null) {
                val remaining = db.rawQuery(
                    "SELECT COUNT(*) FROM opportunities WHERE event_id = ?", arrayOf(eventId.toString())
                ).use { if (it.moveToFirst()) it.getInt(0) else 0 }
                if (remaining == 0) db.delete("events", "id = ?", arrayOf(eventId.toString()))
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    /** Arma el detalle completo de una oportunidad. */
    fun detail(id: Int): OpportunityDetail? {
        val view = queryViews("o.id = ?", listOf(id.toString())).firstOrNull() ?: return null
        val event = event(view.eventId) ?: return null
        val org = organization(event.organizationId) ?: return null
        return OpportunityDetail(view, event, org, contacts(org.id), followUps(id), statusChanges(id), result(id))
    }

    /** Busca un evento por id. */
    fun event(id: Int): Event? =
        query("SELECT * FROM events WHERE id = ?", listOf(id.toString())) { it.toEvent() }.firstOrNull()

    /** Cambia el estado y guarda el cambio en el historial. */
    fun updateStatus(oppId: Int, newStatus: String, userId: Int) {
        val db = helper.writableDatabase
        db.beginTransaction()
        try {
            val old = db.rawQuery("SELECT status FROM opportunities WHERE id = ?", arrayOf(oppId.toString()))
                .use { if (it.moveToFirst()) it.getString(0) else null } ?: return
            if (old == newStatus) return
            val now = System.currentTimeMillis()
            db.update(
                "opportunities", contentValuesOf("status" to newStatus, "last_update" to now),
                "id = ?", arrayOf(oppId.toString())
            )
            db.insertOrThrow(
                "status_changes", null,
                contentValuesOf("opportunity_id" to oppId, "from_status" to old, "to_status" to newStatus,
                    "change_date" to now, "user_id" to userId)
            )
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    /** Cambia la prioridad de una oportunidad. */
    fun updatePriority(oppId: Int, priority: String) {
        helper.writableDatabase.update(
            "opportunities",
            contentValuesOf("priority" to priority, "last_update" to System.currentTimeMillis()),
            "id = ?", arrayOf(oppId.toString())
        )
    }

    /** Cambia el responsable de una oportunidad. */
    fun assign(oppId: Int, userId: Int) {
        helper.writableDatabase.update(
            "opportunities",
            contentValuesOf("responsible_id" to userId, "last_update" to System.currentTimeMillis()),
            "id = ?", arrayOf(oppId.toString())
        )
    }

    /** Lista los seguimientos de una oportunidad, del más reciente al más antiguo. */
    fun followUps(oppId: Int): List<FollowUp> = query(
        """SELECT f.id AS id, f.opportunity_id AS opportunity_id, f.user_id AS user_id, u.name AS user_name,
                  f.action_type AS action_type, f.action_date AS action_date, f.outcome AS outcome,
                  f.next_action AS next_action, f.next_date AS next_date, f.next_done AS next_done,
                  f.notes AS notes
           FROM follow_ups f JOIN users u ON u.id = f.user_id
           WHERE f.opportunity_id = ? ORDER BY f.action_date DESC""",
        listOf(oppId.toString())
    ) { c ->
        FollowUp(
            id = c.i("id"), opportunityId = c.i("opportunity_id"), userId = c.i("user_id"),
            userName = c.s("user_name"), actionType = c.s("action_type"), date = c.l("action_date"),
            result = c.s("outcome"), nextAction = c.s("next_action"), nextDate = c.lOrNull("next_date"),
            nextDone = c.i("next_done") == 1, notes = c.s("notes")
        )
    }

    /** Registra un seguimiento y actualiza la fecha de la oportunidad. */
    fun addFollowUp(n: NewFollowUp) {
        val db = helper.writableDatabase
        val now = System.currentTimeMillis()
        db.beginTransaction()
        try {
            db.insertOrThrow(
                "follow_ups", null,
                contentValuesOf(
                    "opportunity_id" to n.opportunityId, "user_id" to n.userId,
                    "action_type" to n.actionType, "action_date" to now, "outcome" to n.result,
                    "next_action" to n.nextAction, "next_date" to n.nextDate, "next_done" to 0,
                    "notes" to n.notes
                )
            )
            db.update(
                "opportunities", contentValuesOf("last_update" to now),
                "id = ?", arrayOf(n.opportunityId.toString())
            )
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    /** Marca como hecha la próxima acción de un seguimiento. */
    fun completeNext(followUpId: Int) {
        helper.writableDatabase.update(
            "follow_ups", contentValuesOf("next_done" to 1),
            "id = ?", arrayOf(followUpId.toString())
        )
    }

    /** Elimina un seguimiento. */
    fun deleteFollowUp(id: Int) {
        helper.writableDatabase.delete("follow_ups", "id = ?", arrayOf(id.toString()))
    }

    /** Lista el historial de cambios de estado de una oportunidad. */
    fun statusChanges(oppId: Int): List<StatusChange> = query(
        """SELECT s.id AS id, s.from_status AS from_status, s.to_status AS to_status,
                  s.change_date AS change_date, u.name AS user_name
           FROM status_changes s JOIN users u ON u.id = s.user_id
           WHERE s.opportunity_id = ? ORDER BY s.change_date DESC, s.id DESC""",
        listOf(oppId.toString())
    ) { c ->
        StatusChange(c.i("id"), c.s("from_status"), c.s("to_status"), c.l("change_date"), c.s("user_name"))
    }

    /** Obtiene el resultado de la activación, si existe. */
    fun result(oppId: Int): ActivationResult? = query(
        "SELECT * FROM activation_results WHERE opportunity_id = ?", listOf(oppId.toString())
    ) { c ->
        ActivationResult(
            opportunityId = c.i("opportunity_id"), date = c.l("result_date"), attendees = c.i("attendees"),
            contactsGenerated = c.i("contacts_generated"), interested = c.i("interested"),
            signups = c.i("signups"), rating = c.i("rating"), lessons = c.s("lessons")
        )
    }.firstOrNull()

    /** Guarda o reemplaza el resultado de la activación. */
    fun saveResult(r: ActivationResult) {
        helper.writableDatabase.insertWithOnConflict(
            "activation_results", null,
            contentValuesOf(
                "opportunity_id" to r.opportunityId, "result_date" to r.date, "attendees" to r.attendees,
                "contacts_generated" to r.contactsGenerated, "interested" to r.interested,
                "signups" to r.signups, "rating" to r.rating, "lessons" to r.lessons
            ),
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    /** Calcula las alertas: eventos próximos, sin contacto, en espera y acciones vencidas o por vencer. */
    fun alerts(now: Long): AlertsData {
        val upcoming = queryViews("e.start_date BETWEEN $now AND ${now + 14 * DAY} AND o.status NOT IN $CLOSED")
        val withoutContact = queryViews(
            "o.status NOT IN $CLOSED AND NOT EXISTS (SELECT 1 FROM follow_ups f WHERE f.opportunity_id = o.id)"
        )
        val awaiting = queryViews("o.status IN ('PROPUESTA_ENVIADA','EN_ESPERA')")
        val pending = query(
            """SELECT f.id AS id, f.opportunity_id AS opportunity_id, o.name AS opp_name,
                      f.next_action AS next_action, f.next_date AS next_date
               FROM follow_ups f JOIN opportunities o ON o.id = f.opportunity_id
               WHERE f.next_date IS NOT NULL AND f.next_done = 0 AND o.status NOT IN $CLOSED
               ORDER BY f.next_date"""
        ) { c ->
            PendingAction(c.i("id"), c.i("opportunity_id"), c.s("opp_name"), c.s("next_action"), c.l("next_date"))
        }
        return AlertsData(
            upcoming = upcoming,
            withoutContact = withoutContact,
            awaiting = awaiting,
            overdue = pending.filter { it.nextDate < now },
            dueSoon = pending.filter { it.nextDate in now..(now + 7 * DAY) }
        )
    }

    /** Lista todas las organizaciones. */
    fun organizations(): List<Organization> = query("SELECT * FROM organizations ORDER BY name") { it.toOrg() }

    /** Busca una organización por id. */
    fun organization(id: Int): Organization? =
        query("SELECT * FROM organizations WHERE id = ?", listOf(id.toString())) { it.toOrg() }.firstOrNull()

    /** Inserta una organización y retorna su id. */
    fun insertOrganization(name: String, type: String, industry: String, commune: String, region: String): Long =
        helper.writableDatabase.insertOrThrow(
            "organizations", null,
            contentValuesOf("name" to name, "type" to type, "industry" to industry,
                "commune" to commune, "region" to region)
        )

    /** Actualiza los datos de una organización. */
    fun updateOrganization(id: Int, name: String, type: String, industry: String, commune: String, region: String) {
        helper.writableDatabase.update(
            "organizations",
            contentValuesOf("name" to name, "type" to type, "industry" to industry,
                "commune" to commune, "region" to region),
            "id = ?", arrayOf(id.toString())
        )
    }

    /** Elimina la organización si no tiene eventos; retorna false si no se pudo. */
    fun deleteOrganization(id: Int): Boolean {
        val db = helper.writableDatabase
        val events = db.rawQuery("SELECT COUNT(*) FROM events WHERE organization_id = ?", arrayOf(id.toString()))
            .use { if (it.moveToFirst()) it.getInt(0) else 0 }
        if (events > 0) return false
        db.delete("organizations", "id = ?", arrayOf(id.toString()))
        return true
    }

    /** Lista todos los contactos. */
    fun allContacts(): List<Contact> = query("SELECT * FROM contacts ORDER BY name") { it.toContact() }

    /** Lista los contactos de una organización. */
    fun contacts(orgId: Int): List<Contact> =
        query("SELECT * FROM contacts WHERE organization_id = ? ORDER BY name", listOf(orgId.toString())) { it.toContact() }

    /** Inserta un contacto y retorna su id. */
    fun insertContact(orgId: Int, name: String, title: String, area: String, email: String, phone: String): Long =
        helper.writableDatabase.insertOrThrow(
            "contacts", null,
            contentValuesOf("organization_id" to orgId, "name" to name, "job_title" to title,
                "area" to area, "email" to email, "phone" to phone)
        )

    /** Actualiza los datos de un contacto. */
    fun updateContact(id: Int, name: String, title: String, area: String, email: String, phone: String) {
        helper.writableDatabase.update(
            "contacts",
            contentValuesOf("name" to name, "job_title" to title, "area" to area,
                "email" to email, "phone" to phone),
            "id = ?", arrayOf(id.toString())
        )
    }

    /** Elimina un contacto. */
    fun deleteContact(id: Int) {
        helper.writableDatabase.delete("contacts", "id = ?", arrayOf(id.toString()))
    }
}
