package org.dishch.medcalculator.feature.medications.domain.usecase

import kotlinx.coroutines.flow.Flow
import org.dishch.medcalculator.feature.medications.domain.model.Medication
import org.dishch.medcalculator.feature.medications.domain.repository.MedicationRepository

class GetMedicationByIdUseCase(private val repository: MedicationRepository) {

    operator fun invoke(medicationId: String): Flow<Medication?> =
        repository.getMedicationById(medicationId)
}