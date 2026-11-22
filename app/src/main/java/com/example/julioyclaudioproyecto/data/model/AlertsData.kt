package com.example.julioyclaudioproyecto.data.model

data class AlertsData(
    val upcoming: List<OpportunityView> = emptyList(),
    val withoutContact: List<OpportunityView> = emptyList(),
    val awaiting: List<OpportunityView> = emptyList(),
    val overdue: List<PendingAction> = emptyList(),
    val dueSoon: List<PendingAction> = emptyList()
)
