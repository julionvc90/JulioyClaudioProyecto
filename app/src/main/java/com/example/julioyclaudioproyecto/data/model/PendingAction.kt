package com.example.julioyclaudioproyecto.data.model

data class PendingAction(
    val followUpId: Int, val opportunityId: Int, val opportunityName: String,
    val nextAction: String, val nextDate: Long
)
