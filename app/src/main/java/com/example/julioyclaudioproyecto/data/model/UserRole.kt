package com.example.julioyclaudioproyecto.data.model

import com.example.julioyclaudioproyecto.data.model.Permission.*

/**
 * Rol de usuario (herencia + polimorfismo).
 * Cada subclase define sus propios permisos, pestañas y reglas; la UI solo pregunta al rol.
 */
sealed class UserRole(val code: String, val label: String, val description: String) {

    abstract val permissions: Set<Permission>
    abstract val sections: List<AppSection>

    fun can(permission: Permission): Boolean = permission in permissions

    /** Por defecto un rol puede editar cualquier oportunidad si tiene el permiso. */
    open fun canEditOpportunity(responsibleId: Int, userId: Int): Boolean = can(EDITAR_OPORTUNIDAD)

    /** Filtro de responsable que se aplica siempre al listar (null = ve todas). */
    open fun forcedResponsible(userId: Int): Int? = null

    object Administrador : UserRole("ADMIN", "Administrador", "Gestiona usuarios, roles y toda la información") {
        override val permissions = Permission.entries.toSet()
        override val sections = listOf(
            AppSection.USUARIOS, AppSection.OPORTUNIDADES, AppSection.ORGANIZACIONES,
            AppSection.REMOTO, AppSection.CUENTA
        )
    }

    object Supervisor : UserRole("SUPERVISOR", "Supervisor comercial", "Revisa, filtra y gestiona el estado de todas las oportunidades") {
        override val permissions = setOf(
            VER_TODAS_LAS_OPORTUNIDADES, CREAR_OPORTUNIDAD, EDITAR_OPORTUNIDAD, ELIMINAR_OPORTUNIDAD,
            CAMBIAR_ESTADO, ASIGNAR_RESPONSABLE, REGISTRAR_GESTION, GESTIONAR_ORGANIZACIONES,
            ELIMINAR_ORGANIZACIONES, VER_SERVICIOS_REMOTOS
        )
        override val sections = listOf(
            AppSection.OPORTUNIDADES, AppSection.ALERTAS, AppSection.ORGANIZACIONES,
            AppSection.REMOTO, AppSection.CUENTA
        )
    }

    object Ejecutivo : UserRole("EJECUTIVO", "Ejecutivo comercial", "Registra oportunidades y gestiona sus contactos y propuestas") {
        override val permissions = setOf(
            CREAR_OPORTUNIDAD, EDITAR_OPORTUNIDAD, REGISTRAR_GESTION,
            GESTIONAR_ORGANIZACIONES, VER_SERVICIOS_REMOTOS
        )
        override val sections = listOf(
            AppSection.OPORTUNIDADES, AppSection.ALERTAS, AppSection.ORGANIZACIONES,
            AppSection.REMOTO, AppSection.CUENTA
        )

        /** El ejecutivo solo edita las oportunidades de las que es responsable. */
        override fun canEditOpportunity(responsibleId: Int, userId: Int) = responsibleId == userId

        /** El ejecutivo solo ve sus propias oportunidades. */
        override fun forcedResponsible(userId: Int): Int = userId
    }

    object Activaciones : UserRole("ACTIVACIONES", "Gestión de activaciones", "Coordina activaciones confirmadas y registra sus resultados") {
        override val permissions = setOf(
            VER_TODAS_LAS_OPORTUNIDADES, COORDINAR_ACTIVACION, REGISTRAR_RESULTADO,
            REGISTRAR_GESTION, ASIGNAR_RESPONSABLE
        )
        override val sections = listOf(AppSection.ACTIVACIONES, AppSection.ALERTAS, AppSection.CUENTA)

        override fun canEditOpportunity(responsibleId: Int, userId: Int) = false
    }

    override fun toString(): String = label

    companion object {
        val all: List<UserRole> get() = listOf(Administrador, Supervisor, Ejecutivo, Activaciones)

        /** Rol asignado a quien se registra desde la app; el administrador puede cambiarlo. */
        val default: UserRole get() = Ejecutivo

        fun from(code: String): UserRole = all.firstOrNull { it.code == code } ?: default
    }
}
