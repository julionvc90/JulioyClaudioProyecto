package com.example.julioyclaudioproyecto.remote

import com.example.julioyclaudioproyecto.data.model.RemoteOpportunity
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface OportunidadesApi {

    @GET("api/oportunidades")
    suspend fun listar(): List<RemoteOpportunity>

    @GET("api/oportunidades/{id}")
    suspend fun obtener(@Path("id") id: Long): RemoteOpportunity

    @POST("api/oportunidades")
    suspend fun crear(@Body oportunidad: RemoteOpportunity): RemoteOpportunity

    @PUT("api/oportunidades/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body oportunidad: RemoteOpportunity): RemoteOpportunity

    @DELETE("api/oportunidades/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
}
