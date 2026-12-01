package org.dishch.medcalculator.feature.medications.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.dishch.medcalculator.feature.medications.domain.model.DosageRegimen
import org.dishch.medcalculator.feature.medications.domain.repository.MedicationRepository

class GetDosageRegimensUseCase(private val repository: MedicationRepository) {

    operator fun invoke(medicationId: String): Flow<List<DosageRegimen>> =
        repository.getRegimensByMedicationId(medicationId)
}
