package com.example.julioyclaudioproyecto.data.model

data class ActivationResult(
    val opportunityId: Int, val date: Long, val attendees: Int, val contactsGenerated: Int,
    val interested: Int, val signups: Int, val rating: Int, val lessons: String,
    val nextActions: String = ""
)
