package org.dishch.medcalculator.core.domain.medications

interface MedicationJsonSource {
    suspend fun readText(): String
}
