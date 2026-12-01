package org.dishch.medcalculator.core.data.medications

import org.dishch.medcalculator.core.domain.medications.MedicationJsonSource

class FakeMedicationJsonSource(private val content: String) : MedicationJsonSource {

    override suspend fun readText(): String = content
}
