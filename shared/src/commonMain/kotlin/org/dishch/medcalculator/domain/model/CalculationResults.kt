package org.dishch.medcalculator.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class CalculationResults(
    val weight: Double,
    val age: Int,
    val ageUnit: AgeUnit,
    val medication: Medication,
    val dosageRegimens: List<DosageRegimen>,
    val resultsByRoute: Map<Route, RouteCalculationResults>
)

@Serializable
data class RouteCalculationResults(
    val minDoseMg: Double,
    val maxDoseMg: Double,
    val minVolMl: Double,
    val maxVolMl: Double,
    val maxSingleDose: Double?,
    val maxSingleVolume: Double?,
    val contraindicated: Boolean,
    val isMaxDailyDoseExceeded: Boolean,
)