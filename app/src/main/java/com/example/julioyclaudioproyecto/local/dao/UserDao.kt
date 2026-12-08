package com.example.julioyclaudioproyecto.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.julioyclaudioproyecto.local.entity.UserEntity

/** Consultas de usuarios: login, registro, perfil y administración. */
@Dao
interface UserDao {

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    fun findByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id")
    fun findById(id: Int): UserEntity?

    @Query("SELECT * FROM users WHERE active = 1 ORDER BY name")
    fun activeUsers(): List<UserEntity>

    @Query("SELECT * FROM users ORDER BY name")
    fun allUsers(): List<UserEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insert(user: UserEntity): Long

    @Update
    fun update(user: UserEntity)

    @Query("UPDATE users SET password_hash = :hash WHERE id = :id")
    fun updatePassword(id: Int, hash: String)

    @Query("UPDATE users SET photo_path = :path WHERE id = :id")
    fun updatePhoto(id: Int, path: String?)

    @Query("UPDATE users SET role = :role WHERE id = :id")
    fun updateRole(id: Int, role: String)

    @Query("UPDATE users SET active = :active WHERE id = :id")
    fun setActive(id: Int, active: Boolean)
}
