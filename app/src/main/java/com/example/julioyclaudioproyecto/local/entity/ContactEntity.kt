package com.example.julioyclaudioproyecto.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "contacts",
    foreignKeys = [ForeignKey(
        entity = OrganizationEntity::class, parentColumns = ["id"], childColumns = ["organization_id"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("organization_id")]
)
data class ContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "organization_id") val organizationId: Int,
    val name: String,
    @ColumnInfo(name = "job_title") val jobTitle: String = "",
    val area: String,
    val email: String = "",
    val phone: String = ""
)
