package org.dishch.medcalculator.feature.medications.di

import org.dishch.medcalculator.feature.medications.data.repository.WebMedicationRepository
import org.dishch.medcalculator.feature.medications.domain.repository.MedicationRepository
import org.koin.dsl.bind
import org.koin.dsl.module

val medicationsWebModule = module {
    single { WebMedicationRepository(get(), get()) } bind MedicationRepository::class
}
