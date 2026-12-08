package com.example.julioyclaudioproyecto.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Gestión registrada sobre una oportunidad (llamada, propuesta, reunión, etc.). */
@Entity(
    tableName = "follow_ups",
    foreignKeys = [
        ForeignKey(
            entity = OpportunityEntity::class, parentColumns = ["id"], childColumns = ["opportunity_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["user_id"])
    ],
    indices = [Index("opportunity_id"), Index("user_id")]
)
data class FollowUpEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "opportunity_id") val opportunityId: Int,
    @ColumnInfo(name = "user_id") val userId: Int,
    @ColumnInfo(name = "action_type") val actionType: String,
    @ColumnInfo(name = "action_date") val actionDate: Long,
    val outcome: String = "",
    @ColumnInfo(name = "next_action") val nextAction: String = "",
    @ColumnInfo(name = "next_date") val nextDate: Long? = null,
    @ColumnInfo(name = "next_done") val nextDone: Boolean = false,
    val notes: String = ""
)
