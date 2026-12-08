package com.example.julioyclaudioproyecto.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.julioyclaudioproyecto.data.model.FollowUp
import com.example.julioyclaudioproyecto.data.model.OpportunityView
import com.example.julioyclaudioproyecto.data.model.PendingAction
import com.example.julioyclaudioproyecto.data.model.StatusChange
import com.example.julioyclaudioproyecto.local.entity.ActivationResultEntity
import com.example.julioyclaudioproyecto.local.entity.EventEntity
import com.example.julioyclaudioproyecto.local.entity.EvidenceEntity
import com.example.julioyclaudioproyecto.local.entity.FollowUpEntity
import com.example.julioyclaudioproyecto.local.entity.OpportunityEntity
import com.example.julioyclaudioproyecto.local.entity.StatusChangeEntity

/**
 * Consultas de oportunidades, eventos, gestiones, estados, resultados y evidencias.
 * Las consultas con JOIN devuelven directamente los modelos de la UI (OpportunityView, FollowUp...).
 */
@Dao
interface OpportunityDao {

    companion object {
        /** SELECT base: oportunidad + evento + organización + responsable. */
        const val VIEW = """
            SELECT o.id AS id, o.event_id AS eventId, o.responsible_id AS responsibleId,
                   o.name AS name, o.type AS type, o.source AS source, o.detected_date AS detectedDate,
                   o.priority AS priority, o.potential AS potential, o.status AS status,
                   o.last_update AS lastUpdate, o.notes AS notes,
                   e.name AS eventName, e.start_date AS eventDate, e.commune AS commune,
                   e.region AS region, g.name AS orgName, u.name AS responsibleName
            FROM opportunities o
            JOIN events e ON e.id = o.event_id
            JOIN organizations g ON g.id = e.organization_id
            JOIN users u ON u.id = o.responsible_id
        """
    }

    // ---------- Listados ----------

    @Query(
        VIEW + """
        WHERE (:text IS NULL OR o.name LIKE :text OR e.name LIKE :text OR g.name LIKE :text)
          AND (:status IS NULL OR o.status = :status)
          AND (:priority IS NULL OR o.priority = :priority)
          AND (:region IS NULL OR e.region = :region)
          AND (:responsibleId IS NULL OR o.responsible_id = :responsibleId)
          AND (:anyStatus = 1 OR o.status IN (:statusIn))
        ORDER BY e.start_date ASC"""
    )
    fun filter(
        text: String?, status: String?, priority: String?, region: String?,
        responsibleId: Int?, anyStatus: Boolean, statusIn: List<String>
    ): List<OpportunityView>

    @Query(VIEW + " WHERE o.id = :id")
    fun view(id: Int): OpportunityView?

    @Query("SELECT DISTINCT region FROM events ORDER BY region")
    fun regions(): List<String>

    // ---------- Alertas ----------

    @Query(
        VIEW + """
        WHERE e.start_date BETWEEN :from AND :to AND o.status NOT IN (:closed)
          AND (:responsibleId IS NULL OR o.responsible_id = :responsibleId)
        ORDER BY e.start_date"""
    )
    fun upcoming(from: Long, to: Long, closed: List<String>, responsibleId: Int?): List<OpportunityView>

    @Query(
        VIEW + """
        WHERE o.status NOT IN (:closed)
          AND NOT EXISTS (SELECT 1 FROM follow_ups f WHERE f.opportunity_id = o.id)
          AND (:responsibleId IS NULL OR o.responsible_id = :responsibleId)
        ORDER BY e.start_date"""
    )
    fun withoutContact(closed: List<String>, responsibleId: Int?): List<OpportunityView>

    @Query(
        VIEW + """
        WHERE o.status IN (:statuses) AND (:responsibleId IS NULL OR o.responsible_id = :responsibleId)
        ORDER BY e.start_date"""
    )
    fun withStatus(statuses: List<String>, responsibleId: Int?): List<OpportunityView>

    @Query(
        """SELECT f.id AS followUpId, f.opportunity_id AS opportunityId, o.name AS opportunityName,
                  f.next_action AS nextAction, f.next_date AS nextDate
           FROM follow_ups f JOIN opportunities o ON o.id = f.opportunity_id
           WHERE f.next_date IS NOT NULL AND f.next_done = 0 AND o.status NOT IN (:closed)
             AND (:responsibleId IS NULL OR o.responsible_id = :responsibleId)
           ORDER BY f.next_date"""
    )
    fun pendingActions(closed: List<String>, responsibleId: Int?): List<PendingAction>

    // ---------- Oportunidad y evento ----------

    @Query("SELECT * FROM opportunities WHERE id = :id")
    fun opportunity(id: Int): OpportunityEntity?

    @Insert
    fun insertOpportunity(o: OpportunityEntity): Long

    @Update
    fun updateOpportunity(o: OpportunityEntity)

    @Query("DELETE FROM opportunities WHERE id = :id")
    fun deleteOpportunity(id: Int)

    @Query("UPDATE opportunities SET status = :status, last_update = :now WHERE id = :id")
    fun updateStatus(id: Int, status: String, now: Long)

    @Query("UPDATE opportunities SET priority = :priority, last_update = :now WHERE id = :id")
    fun updatePriority(id: Int, priority: String, now: Long)

    @Query("UPDATE opportunities SET responsible_id = :userId, last_update = :now WHERE id = :id")
    fun assign(id: Int, userId: Int, now: Long)

    @Query("UPDATE opportunities SET last_update = :now WHERE id = :id")
    fun touch(id: Int, now: Long)

    @Query("SELECT * FROM events WHERE id = :id")
    fun event(id: Int): EventEntity?

    @Insert
    fun insertEvent(e: EventEntity): Long

    @Update
    fun updateEvent(e: EventEntity)

    @Query("UPDATE events SET conditions = :conditions WHERE id = :eventId")
    fun updateConditions(eventId: Int, conditions: String)

    @Query("DELETE FROM events WHERE id = :id")
    fun deleteEvent(id: Int)

    @Query("SELECT COUNT(*) FROM opportunities WHERE event_id = :eventId")
    fun countByEvent(eventId: Int): Int

    // ---------- Historial de estados ----------

    @Insert
    fun insertStatusChange(s: StatusChangeEntity): Long

    @Query(
        """SELECT s.id AS id, s.from_status AS fromStatus, s.to_status AS toStatus,
                  s.change_date AS date, u.name AS userName
           FROM status_changes s JOIN users u ON u.id = s.user_id
           WHERE s.opportunity_id = :oppId ORDER BY s.change_date DESC, s.id DESC"""
    )
    fun statusChanges(oppId: Int): List<StatusChange>

    // ---------- Gestiones (seguimiento) ----------

    @Insert
    fun insertFollowUp(f: FollowUpEntity): Long

    @Query(
        """SELECT f.id AS id, f.opportunity_id AS opportunityId, f.user_id AS userId, u.name AS userName,
                  f.action_type AS actionType, f.action_date AS date, f.outcome AS result,
                  f.next_action AS nextAction, f.next_date AS nextDate, f.next_done AS nextDone,
                  f.notes AS notes
           FROM follow_ups f JOIN users u ON u.id = f.user_id
           WHERE f.opportunity_id = :oppId ORDER BY f.action_date DESC"""
    )
    fun followUps(oppId: Int): List<FollowUp>

    @Query("UPDATE follow_ups SET next_done = 1 WHERE id = :id")
    fun completeNext(id: Int)

    @Query("DELETE FROM follow_ups WHERE id = :id")
    fun deleteFollowUp(id: Int)

    // ---------- Resultado y evidencias ----------

    @Query("SELECT * FROM activation_results WHERE opportunity_id = :oppId")
    fun result(oppId: Int): ActivationResultEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun saveResult(r: ActivationResultEntity)

    @Query("SELECT * FROM evidences WHERE opportunity_id = :oppId ORDER BY created_at DESC")
    fun evidences(oppId: Int): List<EvidenceEntity>

    @Query("SELECT * FROM evidences WHERE id = :id")
    fun evidence(id: Int): EvidenceEntity?

    @Insert
    fun insertEvidence(e: EvidenceEntity): Long

    @Query("DELETE FROM evidences WHERE id = :id")
    fun deleteEvidence(id: Int)
}
