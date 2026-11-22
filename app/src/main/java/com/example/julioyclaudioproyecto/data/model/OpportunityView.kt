package com.example.julioyclaudioproyecto.data.model

data class OpportunityView(
    val id: Int, val eventId: Int, val responsibleId: Int, val name: String, val type: String,
    val source: String, val detectedDate: Long, val priority: String, val potential: Int,
    val status: String, val lastUpdate: Long, val notes: String,
    val eventName: String, val eventDate: Long, val commune: String, val region: String,
    val orgName: String, val responsibleName: String
)
