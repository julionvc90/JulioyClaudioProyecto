package com.example.julioyclaudioproyecto.data.model

data class StatusChange(
    val id: Int, val fromStatus: String, val toStatus: String, val date: Long, val userName: String
)
