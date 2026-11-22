package com.example.julioyclaudioproyecto.data.model

data class Event(
    val id: Int, val organizationId: Int, val name: String, val type: String,
    val startDate: Long, val endDate: Long, val schedule: String,
    val commune: String, val region: String, val targetAudience: String,
    val expectedAttendees: Int, val conditions: String, val referenceCost: Int
)
