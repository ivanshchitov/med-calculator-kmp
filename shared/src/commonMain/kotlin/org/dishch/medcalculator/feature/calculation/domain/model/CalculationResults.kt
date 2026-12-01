package org.dishch.medcalculator.feature.calculation.domain.model

import kotlinx.serialization.Serializable
import org.dishch.medcalculator.core.model.AgeUnit
import org.dishch.medcalculator.feature.medications.domain.model.DosageRegimen
import org.dishch.medcalculator.feature.medications.domain.model.Medication
import org.dishch.medcalculator.feature.medications.domain.model.Route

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