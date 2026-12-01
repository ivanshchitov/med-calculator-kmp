package org.dishch.medcalculator.feature.medications.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Medication(
    val id: String,
    val name: String,
    val dosage: Double,
    val maxSingleDose: Double?,
    val ageLimit: Int
)
