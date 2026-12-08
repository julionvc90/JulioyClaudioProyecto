package com.example.julioyclaudioproyecto.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "status_changes",
    foreignKeys = [
        ForeignKey(
            entity = OpportunityEntity::class, parentColumns = ["id"], childColumns = ["opportunity_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["user_id"])
    ],
    indices = [Index("opportunity_id"), Index("user_id")]
)
data class StatusChangeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "opportunity_id") val opportunityId: Int,
    @ColumnInfo(name = "from_status") val fromStatus: String,
    @ColumnInfo(name = "to_status") val toStatus: String,
    @ColumnInfo(name = "change_date") val changeDate: Long,
    @ColumnInfo(name = "user_id") val userId: Int
)
