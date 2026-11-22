package com.example.julioyclaudioproyecto.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object MicroserviceInstance {

    val oportunidades: OportunidadesApi by lazy {
        Retrofit.Builder()
            .baseUrl(ApiConfig.OPPORTUNITIES_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OportunidadesApi::class.java)
    }

    val organizaciones: OrganizacionesApi by lazy {
        Retrofit.Builder()
            .baseUrl(ApiConfig.ORGANIZATIONS_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OrganizacionesApi::class.java)
    }
}
