package com.example.julioyclaudioproyecto.data.model

data class OppFilter(
    val text: String = "",
    val status: String? = null,
    val priority: String? = null,
    val region: String? = null,
    val responsibleId: Int? = null,
    val statusIn: List<String>? = null
)
