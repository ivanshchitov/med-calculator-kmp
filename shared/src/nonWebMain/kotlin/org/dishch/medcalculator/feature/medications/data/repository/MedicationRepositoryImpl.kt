package org.dishch.medcalculator.feature.medications.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.dishch.medcalculator.feature.medications.data.local.MedicationDao
import org.dishch.medcalculator.feature.medications.data.local.toDomain
import org.dishch.medcalculator.feature.medications.domain.model.DosageRegimen
import org.dishch.medcalculator.feature.medications.domain.model.Medication
import org.dishch.medcalculator.core.domain.locale.LocaleRepository
import org.dishch.medcalculator.feature.medications.domain.repository.MedicationRepository

class MedicationRepositoryImpl(
    private val dao: MedicationDao,
    private val localeRepository: LocaleRepository
) : MedicationRepository {

    override fun getAllMedications(): Flow<List<Medication>> =
        dao.getAllMedications().map { entities ->
            entities.map { it.toDomain(languageCode = localeRepository.getCurrentLanguageCode()) }
        }

    override fun getRegimensByMedicationId(medicationId: String): Flow<List<DosageRegimen>> =
        dao.getRegimensByMedicationId(medicationId).map { entities ->
            entities.map { it.toDomain() }
        }

    override fun getMedicationById(medicationId: String): Flow<Medication?> =
        dao.getMedicationById(medicationId).map {
            it?.toDomain(languageCode = localeRepository.getCurrentLanguageCode())
        }
}