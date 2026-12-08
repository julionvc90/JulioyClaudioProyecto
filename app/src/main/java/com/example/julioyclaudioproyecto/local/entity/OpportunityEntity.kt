package com.example.julioyclaudioproyecto.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "opportunities",
    foreignKeys = [
        ForeignKey(entity = EventEntity::class, parentColumns = ["id"], childColumns = ["event_id"]),
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["responsible_id"])
    ],
    indices = [Index("event_id"), Index("responsible_id")]
)
data class OpportunityEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "event_id") val eventId: Int,
    @ColumnInfo(name = "responsible_id") val responsibleId: Int,
    val name: String,
    val type: String,
    val source: String = "",
    @ColumnInfo(name = "detected_date") val detectedDate: Long,
    val priority: String,
    val potential: Int,
    val status: String,
    @ColumnInfo(name = "last_update") val lastUpdate: Long,
    val notes: String = ""
)
