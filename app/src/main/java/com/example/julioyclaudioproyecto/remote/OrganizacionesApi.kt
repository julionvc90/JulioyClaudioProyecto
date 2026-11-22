package com.example.julioyclaudioproyecto.remote

import com.example.julioyclaudioproyecto.data.model.RemoteOrganization
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface OrganizacionesApi {

    @GET("api/organizaciones")
    suspend fun listar(): List<RemoteOrganization>

    @GET("api/organizaciones/{id}")
    suspend fun obtener(@Path("id") id: Long): RemoteOrganization

    @POST("api/organizaciones")
    suspend fun crear(@Body organizacion: RemoteOrganization): RemoteOrganization

    @PUT("api/organizaciones/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body organizacion: RemoteOrganization): RemoteOrganization

    @DELETE("api/organizaciones/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
}
