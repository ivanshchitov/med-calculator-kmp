package org.dishch.medcalculator.core.data.preferences

import kotlinx.coroutines.flow.Flow
import org.dishch.medcalculator.core.data.preferences.PreferenceManager
import org.dishch.medcalculator.core.model.AgeUnit
import org.dishch.medcalculator.core.domain.preferences.PreferencesRepository

class PreferencesRepositoryImpl(
    private val preferenceManager: PreferenceManager
) : PreferencesRepository {

    override val weight: Flow<Double> = preferenceManager.weight
    override val age: Flow<Int> = preferenceManager.age
    override val ageUnit: Flow<AgeUnit> = preferenceManager.ageUnit
    override val medicationId: Flow<String> = preferenceManager.medicationId

    override suspend fun update(
        weight: Double,
        age: Int,
        ageUnit: AgeUnit,
        medId: String
    ) {
        preferenceManager.updatePreferences(weight, age, ageUnit, medId)
    }
}
