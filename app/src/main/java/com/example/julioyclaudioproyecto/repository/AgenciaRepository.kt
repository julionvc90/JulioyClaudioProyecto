package com.example.julioyclaudioproyecto.repository

import android.database.sqlite.SQLiteConstraintException
import com.example.julioyclaudioproyecto.data.model.*
import com.example.julioyclaudioproyecto.local.AppDatabase
import com.example.julioyclaudioproyecto.local.PasswordHasher
import com.example.julioyclaudioproyecto.local.entity.*

/**
 * Único punto de acceso a la base local (Room).
 * Convierte entidades en modelos de la app y aplica las reglas de negocio de los datos
 * (transacciones, historial de estados, validación de credenciales).
 */
class AgenciaRepository(private val db: AppDatabase) {

    private val users get() = db.userDao()
    private val orgs get() = db.organizationDao()
    private val opps get() = db.opportunityDao()

    private companion object {
        const val DAY = 86_400_000L
        val CLOSED = listOf("DESCARTADA", "CERRADA", "ACTIVACION_REALIZADA")
    }

    private fun now() = System.currentTimeMillis()

    // ---------- Conversión entidad -> modelo ----------

    private fun UserEntity.toModel() = User(
        id = id, name = name, email = email, zone = zone, role = UserRole.from(role),
        phone = phone, photoPath = photoPath, active = active
    )

    private fun OrganizationEntity.toModel() = Organization(id, name, type, industry, commune, region)

    private fun ContactEntity.toModel() = Contact(id, organizationId, name, jobTitle, area, email, phone)

    private fun EventEntity.toModel() = Event(
        id = id, organizationId = organizationId, name = name, type = type,
        startDate = startDate, endDate = endDate, schedule = schedule,
        commune = commune, region = region, targetAudience = targetAudience,
        expectedAttendees = expectedAttendees, conditions = conditions, referenceCost = referenceCost
    )

    private fun ActivationResultEntity.toModel() = ActivationResult(
        opportunityId, resultDate, attendees, contactsGenerated, interested, signups, rating, lessons, nextActions
    )

    private fun EvidenceEntity.toModel() = Evidence(id, opportunityId, filePath, description, createdAt)

    // ---------- Usuarios y sesión ----------

    /** Valida las credenciales. Lanza una excepción de negocio si no son válidas. */
    fun login(email: String, password: String): User {
        val u = users.findByEmail(email.trim()) ?: throw AppException.InvalidCredentials()
        if (!PasswordHasher.matches(password, u.passwordHash)) throw AppException.InvalidCredentials()
        if (!u.active) throw AppException.InactiveUser()
        return u.toModel()
    }

    /** Crea una cuenta nueva con el rol por defecto. */
    fun register(name: String, email: String, password: String, zone: String, phone: String): User {
        if (users.findByEmail(email.trim()) != null) throw AppException.EmailAlreadyRegistered()
        val id = try {
            users.insert(
                UserEntity(
                    name = name.trim(), email = email.trim().lowercase(),
                    passwordHash = PasswordHasher.hash(password), role = UserRole.default.code,
                    zone = zone.trim(), phone = phone.trim()
                )
            )
        } catch (e: SQLiteConstraintException) {
            throw AppException.EmailAlreadyRegistered()
        }
        return users.findById(id.toInt())!!.toModel()
    }

    fun emailExists(email: String): Boolean = users.findByEmail(email.trim()) != null

    /** Cambia la contraseña de la cuenta asociada al correo (recuperación). */
    fun resetPassword(email: String, newPassword: String) {
        val u = users.findByEmail(email.trim()) ?: throw AppException.UserNotFound()
        users.updatePassword(u.id, PasswordHasher.hash(newPassword))
    }

    fun getUser(id: Int): User? = users.findById(id)?.takeIf { it.active }?.toModel()

    fun users(): List<User> = users.activeUsers().map { it.toModel() }

    fun allUsers(): List<User> = users.allUsers().map { it.toModel() }

    /** Actualiza los datos del perfil. El correo no puede quedar repetido con otra cuenta. */
    fun updateProfile(id: Int, name: String, email: String, zone: String, phone: String): User {
        val current = users.findById(id) ?: throw AppException.UserNotFound()
        val other = users.findByEmail(email.trim())
        if (other != null && other.id != id) throw AppException.EmailAlreadyRegistered()
        users.update(
            current.copy(name = name.trim(), email = email.trim().lowercase(), zone = zone.trim(), phone = phone.trim())
        )
        return users.findById(id)!!.toModel()
    }

    fun changePassword(id: Int, currentPassword: String, newPassword: String) {
        val u = users.findById(id) ?: throw AppException.UserNotFound()
        if (!PasswordHasher.matches(currentPassword, u.passwordHash)) throw AppException.WrongCurrentPassword()
        users.updatePassword(id, PasswordHasher.hash(newPassword))
    }

    fun updatePhoto(id: Int, path: String?) = users.updatePhoto(id, path)

    fun updateRole(id: Int, role: UserRole) = users.updateRole(id, role.code)

    fun setActive(id: Int, active: Boolean) = users.setActive(id, active)

    // ---------- Oportunidades ----------

    fun regions(): List<String> = opps.regions()

    fun opportunities(f: OppFilter): List<OpportunityView> = opps.filter(
        text = f.text.trim().takeIf { it.isNotEmpty() }?.let { "%$it%" },
        status = f.status,
        priority = f.priority,
        region = f.region,
        responsibleId = f.responsibleId,
        anyStatus = f.statusIn.isNullOrEmpty(),
        statusIn = f.statusIn ?: emptyList()
    )

    /** Crea evento + oportunidad + primer registro del historial en una sola transacción. */
    fun createOpportunity(n: NewOpportunity, userId: Int): Long = db.runInTransaction<Long> {
        val now = now()
        val eventId = opps.insertEvent(n.toEvent(id = 0)).toInt()
        val status = OpportunityStatus.EVENTO_IDENTIFICADO.name
        val oppId = opps.insertOpportunity(
            OpportunityEntity(
                eventId = eventId, responsibleId = n.responsibleId, name = n.name, type = n.type,
                source = n.source, detectedDate = now, priority = n.priority, potential = n.potential,
                status = status, lastUpdate = now, notes = n.notes
            )
        )
        opps.insertStatusChange(StatusChangeEntity(0, oppId.toInt(), "", status, now, userId))
        oppId
    }

    fun updateOpportunity(oppId: Int, n: NewOpportunity) = db.runInTransaction {
        val current = opps.opportunity(oppId) ?: return@runInTransaction
        opps.updateEvent(n.toEvent(id = current.eventId))
        opps.updateOpportunity(
            current.copy(
                responsibleId = n.responsibleId, name = n.name, type = n.type, source = n.source,
                priority = n.priority, potential = n.potential, notes = n.notes, lastUpdate = now()
            )
        )
    }

    /** Elimina la oportunidad y su evento si ya no lo usa otra. Devuelve las fotos a borrar. */
    fun deleteOpportunity(oppId: Int): List<String> = db.runInTransaction<List<String>> {
        val current = opps.opportunity(oppId) ?: return@runInTransaction emptyList()
        val files = opps.evidences(oppId).map { it.filePath }
        opps.deleteOpportunity(oppId)
        if (opps.countByEvent(current.eventId) == 0) opps.deleteEvent(current.eventId)
        files
    }

    private fun NewOpportunity.toEvent(id: Int) = EventEntity(
        id = id, organizationId = organizationId, name = eventName, type = type,
        startDate = startDate, endDate = endDate, schedule = schedule, commune = commune,
        region = region, targetAudience = targetAudience, expectedAttendees = expectedAttendees,
        conditions = conditions, referenceCost = referenceCost
    )

    fun detail(id: Int): OpportunityDetail? {
        val view = opps.view(id) ?: return null
        val event = opps.event(view.eventId) ?: return null
        val org = orgs.findById(event.organizationId) ?: return null
        return OpportunityDetail(
            view = view,
            event = event.toModel(),
            organization = org.toModel(),
            contacts = orgs.contacts(org.id).map { it.toModel() },
            followUps = opps.followUps(id),
            statusChanges = opps.statusChanges(id),
            result = opps.result(id)?.toModel(),
            evidences = opps.evidences(id).map { it.toModel() }
        )
    }

    /** Cambia el estado y deja registro en el historial. */
    fun updateStatus(oppId: Int, newStatus: String, userId: Int) = db.runInTransaction {
        val old = opps.opportunity(oppId)?.status ?: return@runInTransaction
        if (old == newStatus) return@runInTransaction
        val now = now()
        opps.updateStatus(oppId, newStatus, now)
        opps.insertStatusChange(StatusChangeEntity(0, oppId, old, newStatus, now, userId))
    }

    fun updatePriority(oppId: Int, priority: String) = opps.updatePriority(oppId, priority, now())

    fun assign(oppId: Int, userId: Int) = opps.assign(oppId, userId, now())

    /** Registra las condiciones acordadas para la activación (stand, horario, materiales...). */
    fun updateConditions(oppId: Int, conditions: String) {
        val o = opps.opportunity(oppId) ?: return
        opps.updateConditions(o.eventId, conditions.trim())
        opps.touch(oppId, now())
    }

    // ---------- Gestiones ----------

    fun addFollowUp(n: NewFollowUp) = db.runInTransaction {
        val now = now()
        opps.insertFollowUp(
            FollowUpEntity(
                opportunityId = n.opportunityId, userId = n.userId, actionType = n.actionType,
                actionDate = now, outcome = n.result, nextAction = n.nextAction, nextDate = n.nextDate,
                notes = n.notes
            )
        )
        opps.touch(n.opportunityId, now)
    }

    fun completeNext(followUpId: Int) = opps.completeNext(followUpId)

    fun deleteFollowUp(id: Int) = opps.deleteFollowUp(id)

    // ---------- Resultado y evidencias ----------

    fun saveResult(r: ActivationResult) = opps.saveResult(
        ActivationResultEntity(
            r.opportunityId, r.date, r.attendees, r.contactsGenerated, r.interested,
            r.signups, r.rating, r.lessons, r.nextActions
        )
    )

    fun addEvidence(oppId: Int, filePath: String, description: String) {
        opps.insertEvidence(
            EvidenceEntity(opportunityId = oppId, filePath = filePath, description = description.trim(), createdAt = now())
        )
        opps.touch(oppId, now())
    }

    /** Borra el registro y devuelve la ruta del archivo para eliminarlo del almacenamiento. */
    fun deleteEvidence(id: Int): String? {
        val e = opps.evidence(id) ?: return null
        opps.deleteEvidence(id)
        return e.filePath
    }

    // ---------- Alertas ----------

    /** Alertas del usuario: si responsibleId es null se calculan para todas las oportunidades. */
    fun alerts(now: Long, responsibleId: Int? = null): AlertsData {
        val pending = opps.pendingActions(CLOSED, responsibleId)
        return AlertsData(
            upcoming = opps.upcoming(now, now + 14 * DAY, CLOSED, responsibleId),
            withoutContact = opps.withoutContact(CLOSED, responsibleId),
            awaiting = opps.withStatus(listOf("PROPUESTA_ENVIADA", "EN_ESPERA"), responsibleId),
            overdue = pending.filter { it.nextDate < now },
            dueSoon = pending.filter { it.nextDate in now..(now + 7 * DAY) }
        )
    }

    // ---------- Organizaciones y contactos ----------

    fun organizations(): List<Organization> = orgs.all().map { it.toModel() }

    fun organization(id: Int): Organization? = orgs.findById(id)?.toModel()

    fun insertOrganization(name: String, type: String, industry: String, commune: String, region: String): Long =
        orgs.insert(OrganizationEntity(name = name, type = type, industry = industry, commune = commune, region = region))

    fun updateOrganization(id: Int, name: String, type: String, industry: String, commune: String, region: String) =
        orgs.update(OrganizationEntity(id, name, type, industry, commune, region))

    /** Solo se puede eliminar si no tiene eventos asociados. */
    fun deleteOrganization(id: Int) {
        if (orgs.countEvents(id) > 0) throw AppException.OrganizationInUse()
        orgs.delete(id)
    }

    fun allContacts(): List<Contact> = orgs.allContacts().map { it.toModel() }

    fun contacts(orgId: Int): List<Contact> = orgs.contacts(orgId).map { it.toModel() }

    fun insertContact(orgId: Int, name: String, title: String, area: String, email: String, phone: String): Long =
        orgs.insertContact(ContactEntity(0, orgId, name, title, area, email, phone))

    fun updateContact(id: Int, name: String, title: String, area: String, email: String, phone: String) =
        orgs.updateContact(id, name, title, area, email, phone)

    fun deleteContact(id: Int) = orgs.deleteContact(id)
}
