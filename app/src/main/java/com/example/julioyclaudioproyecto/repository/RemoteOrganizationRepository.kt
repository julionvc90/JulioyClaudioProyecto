package com.example.julioyclaudioproyecto.repository

import com.example.julioyclaudioproyecto.data.model.RemoteOrganization
import com.example.julioyclaudioproyecto.remote.MicroserviceInstance
import com.example.julioyclaudioproyecto.remote.OrganizacionesApi

open class RemoteOrganizationRepository(
    private val api: OrganizacionesApi = MicroserviceInstance.organizaciones
) {

    open suspend fun getAll(): List<RemoteOrganization> = api.listar()

    open suspend fun create(item: RemoteOrganization): RemoteOrganization = api.crear(item)

    open suspend fun update(item: RemoteOrganization): RemoteOrganization {
        val id = item.id ?: throw IllegalArgumentException("La organización no tiene id")
        return api.actualizar(id, item)
    }

    open suspend fun delete(id: Long) {
        val response = api.eliminar(id)
        if (!response.isSuccessful) throw IllegalStateException("Error HTTP ${response.code()}")
    }
}
