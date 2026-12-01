package org.dishch.medcalculator.feature.calculation.di

import org.dishch.medcalculator.feature.calculation.domain.usecase.CalculateAndSaveUseCase
import org.dishch.medcalculator.feature.calculation.domain.usecase.CalculationUseCase
import org.dishch.medcalculator.feature.calculation.domain.usecase.SaveStateUseCase
import org.dishch.medcalculator.feature.calculation.domain.usecase.ValidateInputUseCase
import org.dishch.medcalculator.feature.calculation.presentation.main.MainViewModel
import org.dishch.medcalculator.feature.calculation.presentation.results.CalculationResultsViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val calculationModule = module {
    factoryOf(::CalculationUseCase)
    factoryOf(::SaveStateUseCase)
    factoryOf(::CalculateAndSaveUseCase)
    factoryOf(::ValidateInputUseCase)
    viewModelOf(::MainViewModel)
    viewModelOf(::CalculationResultsViewModel)
}
