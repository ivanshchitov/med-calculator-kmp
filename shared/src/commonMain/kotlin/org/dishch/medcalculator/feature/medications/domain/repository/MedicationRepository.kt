package org.dishch.medcalculator.feature.medications.domain.repository

import kotlinx.coroutines.flow.Flow
import org.dishch.medcalculator.core.model.DosageRegimen
import org.dishch.medcalculator.core.model.Medication

interface MedicationRepository {
    fun getAllMedications(): Flow<List<Medication>>
    fun getRegimensByMedicationId(medicationId: String): Flow<List<DosageRegimen>>
    fun getMedicationById(medicationId: String): Flow<Medication?>
}