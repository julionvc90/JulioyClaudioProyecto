package com.example.julioyclaudioproyecto.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Resultado de una activación realizada (una fila por oportunidad). */
@Entity(
    tableName = "activation_results",
    foreignKeys = [ForeignKey(
        entity = OpportunityEntity::class, parentColumns = ["id"], childColumns = ["opportunity_id"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class ActivationResultEntity(
    @PrimaryKey @ColumnInfo(name = "opportunity_id") val opportunityId: Int,
    @ColumnInfo(name = "result_date") val resultDate: Long,
    val attendees: Int,
    @ColumnInfo(name = "contacts_generated") val contactsGenerated: Int,
    val interested: Int,
    val signups: Int,
    val rating: Int,
    val lessons: String = "",
    @ColumnInfo(name = "next_actions") val nextActions: String = ""
)
