package org.dishch.medcalculator.di

import org.dishch.medcalculator.core.data.preferences.createDataStore
import org.dishch.medcalculator.feature.medications.di.medicationsWebModule
import org.koin.core.Koin
import org.koin.dsl.module

actual fun platformModule() = module {
    includes(medicationsWebModule)
    single { createDataStore() }
}

actual suspend fun initializePlatformData(koin: Koin) = Unit
