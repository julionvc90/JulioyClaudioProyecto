package com.example.julioyclaudioproyecto.data.model

data class NewOpportunity(
    val organizationId: Int, val name: String, val type: String, val source: String,
    val priority: String, val potential: Int, val responsibleId: Int, val notes: String,
    val eventName: String, val startDate: Long, val endDate: Long, val schedule: String,
    val commune: String, val region: String, val targetAudience: String,
    val expectedAttendees: Int, val conditions: String, val referenceCost: Int
)
