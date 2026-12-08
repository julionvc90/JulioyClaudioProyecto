package com.example.julioyclaudioproyecto.data.model

data class OpportunityDetail(
    val view: OpportunityView,
    val event: Event,
    val organization: Organization,
    val contacts: List<Contact>,
    val followUps: List<FollowUp>,
    val statusChanges: List<StatusChange>,
    val result: ActivationResult?,
    val evidences: List<Evidence> = emptyList()
)
