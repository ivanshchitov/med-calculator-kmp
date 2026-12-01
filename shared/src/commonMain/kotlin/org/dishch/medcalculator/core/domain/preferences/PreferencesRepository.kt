package org.dishch.medcalculator.core.domain.preferences

import kotlinx.coroutines.flow.Flow
import org.dishch.medcalculator.core.model.AgeUnit

interface PreferencesRepository {
    val weight: Flow<Double>
    val age: Flow<Int>
    val ageUnit: Flow<AgeUnit>
    val medicationId: Flow<String>

    suspend fun update(weight: Double, age: Int, ageUnit: AgeUnit, medId: String)
}
