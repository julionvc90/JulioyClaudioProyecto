package com.example.julioyclaudioproyecto.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Evidencia fotográfica de una activación. Solo se guarda la ruta del archivo interno. */
@Entity(
    tableName = "evidences",
    foreignKeys = [ForeignKey(
        entity = OpportunityEntity::class, parentColumns = ["id"], childColumns = ["opportunity_id"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("opportunity_id")]
)
data class EvidenceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "opportunity_id") val opportunityId: Int,
    @ColumnInfo(name = "file_path") val filePath: String,
    val description: String = "",
    @ColumnInfo(name = "created_at") val createdAt: Long
)
