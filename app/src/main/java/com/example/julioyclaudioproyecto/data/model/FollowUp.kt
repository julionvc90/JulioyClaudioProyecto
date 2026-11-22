package com.example.julioyclaudioproyecto.data.model

data class FollowUp(
    val id: Int, val opportunityId: Int, val userId: Int, val userName: String,
    val actionType: String, val date: Long, val result: String, val nextAction: String,
    val nextDate: Long?, val nextDone: Boolean, val notes: String
)
