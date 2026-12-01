package org.dishch.medcalculator.feature.calculation.domain.usecase

import org.dishch.medcalculator.core.model.AgeUnit
import org.dishch.medcalculator.feature.calculation.domain.model.CalculationResults
import org.dishch.medcalculator.feature.medications.domain.model.DosageRegimen
import org.dishch.medcalculator.feature.medications.domain.model.Medication

class CalculateAndSaveUseCase(
    private val calculationUseCase: CalculationUseCase,
    private val saveStateUseCase: SaveStateUseCase
) {
    suspend operator fun invoke(
        weight: Double,
        age: Int,
        ageUnit: AgeUnit,
        medication: Medication?,
        dosageRegimens: List<DosageRegimen>
    ): CalculationResults? {
        val result = calculationUseCase(weight, age, ageUnit, medication, dosageRegimens)
        if (result != null) {
            saveStateUseCase(weight, age, ageUnit, medication?.id.toString())
        }
        return result
    }
}
