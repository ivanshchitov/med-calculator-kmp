package org.dishch.medcalculator.feature.medications.di

import org.dishch.medcalculator.feature.medications.domain.usecase.GetDosageRegimensUseCase
import org.dishch.medcalculator.feature.medications.domain.usecase.GetMedicationByIdUseCase
import org.dishch.medcalculator.feature.medications.domain.usecase.GetMedicationsUseCase
import org.dishch.medcalculator.feature.medications.presentation.ChooseMedicationViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val medicationsModule = module {
    factoryOf(::GetMedicationsUseCase)
    factoryOf(::GetDosageRegimensUseCase)
    factoryOf(::GetMedicationByIdUseCase)
    viewModelOf(::ChooseMedicationViewModel)
}
