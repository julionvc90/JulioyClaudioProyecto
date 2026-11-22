package com.example.julioyclaudioproyecto.viewmodel

sealed interface Route {
    data object Home : Route
    data class Detail(val id: Int) : Route
    data object NewOpportunity : Route
    data class EditOpportunity(val id: Int) : Route
}
