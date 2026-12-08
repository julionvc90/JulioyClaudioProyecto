package com.example.julioyclaudioproyecto.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.julioyclaudioproyecto.local.entity.ContactEntity
import com.example.julioyclaudioproyecto.local.entity.OrganizationEntity

/** Consultas de organizaciones y sus contactos. */
@Dao
interface OrganizationDao {

    @Query("SELECT * FROM organizations ORDER BY name")
    fun all(): List<OrganizationEntity>

    @Query("SELECT * FROM organizations WHERE id = :id")
    fun findById(id: Int): OrganizationEntity?

    @Insert
    fun insert(org: OrganizationEntity): Long

    @Update
    fun update(org: OrganizationEntity)

    @Query("DELETE FROM organizations WHERE id = :id")
    fun delete(id: Int)

    @Query("SELECT COUNT(*) FROM events WHERE organization_id = :id")
    fun countEvents(id: Int): Int

    @Query("SELECT * FROM contacts ORDER BY name")
    fun allContacts(): List<ContactEntity>

    @Query("SELECT * FROM contacts WHERE organization_id = :orgId ORDER BY name")
    fun contacts(orgId: Int): List<ContactEntity>

    @Insert
    fun insertContact(contact: ContactEntity): Long

    @Query(
        """UPDATE contacts SET name = :name, job_title = :jobTitle, area = :area,
           email = :email, phone = :phone WHERE id = :id"""
    )
    fun updateContact(id: Int, name: String, jobTitle: String, area: String, email: String, phone: String)

    @Query("DELETE FROM contacts WHERE id = :id")
    fun deleteContact(id: Int)
}
