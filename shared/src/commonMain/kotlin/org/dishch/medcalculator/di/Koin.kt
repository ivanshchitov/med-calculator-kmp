package org.dishch.medcalculator.di

import org.dishch.medcalculator.core.data.InitializationState
import org.dishch.medcalculator.core.di.coreModule
import org.dishch.medcalculator.feature.calculation.di.calculationModule
import org.dishch.medcalculator.feature.medications.di.medicationsModule
import org.koin.core.Koin
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

fun initKoin(appDeclaration: KoinAppDeclaration = {}) =
    startKoin {
        appDeclaration()
        modules(
            coreModule,
            medicationsModule,
            calculationModule,
            platformModule()
        )
    }.koin.also { koin ->
        val initializationState = koin.get<InitializationState>()
        MainScope().launch {
            runCatching {
                initializePlatformData(koin)
            }.onFailure { error ->
                initializationState.markFailed()
                println("Platform initialization failed: ${error.stackTraceToString()}")
            }
        }
    }

expect fun platformModule(): Module

expect suspend fun initializePlatformData(koin: Koin)
