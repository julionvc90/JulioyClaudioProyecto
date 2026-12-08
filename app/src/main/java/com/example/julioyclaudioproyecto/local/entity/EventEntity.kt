package com.example.julioyclaudioproyecto.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "events",
    foreignKeys = [ForeignKey(
        entity = OrganizationEntity::class, parentColumns = ["id"], childColumns = ["organization_id"]
    )],
    indices = [Index("organization_id")]
)
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "organization_id") val organizationId: Int,
    val name: String,
    val type: String,
    @ColumnInfo(name = "start_date") val startDate: Long,
    @ColumnInfo(name = "end_date") val endDate: Long,
    val schedule: String = "",
    val commune: String,
    val region: String,
    @ColumnInfo(name = "target_audience") val targetAudience: String = "",
    @ColumnInfo(name = "expected_attendees") val expectedAttendees: Int = 0,
    val conditions: String = "",
    @ColumnInfo(name = "reference_cost") val referenceCost: Int = 0
)
