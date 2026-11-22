package com.example.julioyclaudioproyecto.data.model

data class NewFollowUp(
    val opportunityId: Int, val userId: Int, val actionType: String, val result: String,
    val nextAction: String, val nextDate: Long?, val notes: String
)
