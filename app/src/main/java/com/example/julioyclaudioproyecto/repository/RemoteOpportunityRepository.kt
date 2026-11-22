package com.example.julioyclaudioproyecto.repository

import com.example.julioyclaudioproyecto.data.model.RemoteOpportunity
import com.example.julioyclaudioproyecto.remote.MicroserviceInstance
import com.example.julioyclaudioproyecto.remote.OportunidadesApi

open class RemoteOpportunityRepository(
    private val api: OportunidadesApi = MicroserviceInstance.oportunidades
) {

    open suspend fun getAll(): List<RemoteOpportunity> = api.listar()

    open suspend fun create(item: RemoteOpportunity): RemoteOpportunity = api.crear(item)

    open suspend fun update(item: RemoteOpportunity): RemoteOpportunity {
        val id = item.id ?: throw IllegalArgumentException("La oportunidad no tiene id")
        return api.actualizar(id, item)
    }

    open suspend fun delete(id: Long) {
        val response = api.eliminar(id)
        if (!response.isSuccessful) throw IllegalStateException("Error HTTP ${response.code()}")
    }
}
