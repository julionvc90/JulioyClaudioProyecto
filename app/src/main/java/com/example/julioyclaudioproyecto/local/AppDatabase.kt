package com.example.julioyclaudioproyecto.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.julioyclaudioproyecto.local.dao.OpportunityDao
import com.example.julioyclaudioproyecto.local.dao.OrganizationDao
import com.example.julioyclaudioproyecto.local.dao.UserDao
import com.example.julioyclaudioproyecto.local.entity.*

/**
 * Base de datos local con Room. Guarda todo lo que el equipo comercial gestiona en el teléfono.
 * Los microservicios tienen su propia base (H2) y no se mezclan con esta.
 */
@Database(
    entities = [
        UserEntity::class, OrganizationEntity::class, ContactEntity::class, EventEntity::class,
        OpportunityEntity::class, FollowUpEntity::class, StatusChangeEntity::class,
        ActivationResultEntity::class, EvidenceEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun organizationDao(): OrganizationDao
    abstract fun opportunityDao(): OpportunityDao

    companion object {
        private const val DB_NAME = "agencia_room.db"

        @Volatile
        private var instance: AppDatabase? = null

        /** Singleton: una sola conexión a la base para toda la app. */
        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, DB_NAME)
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) = DemoData.insert(db)
                })
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
                .also { instance = it }
        }
    }
}
