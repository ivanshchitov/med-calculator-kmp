package org.dishch.medcalculator.feature.calculation.domain.usecase

import org.dishch.medcalculator.core.model.AgeUnit
import org.dishch.medcalculator.core.domain.preferences.PreferencesRepository

class SaveStateUseCase(
    private val preferencesRepository: PreferencesRepository
) {

    suspend operator fun invoke(
        weight: Double,
        age: Int,
        ageUnit: AgeUnit,
        medicationId: String
    ) {
        preferencesRepository.update(weight, age, ageUnit, medicationId)
    }
}
