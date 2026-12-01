package org.dishch.medcalculator.di

import org.dishch.medcalculator.core.data.preferences.createDataStore
import org.dishch.medcalculator.feature.medications.data.local.getDatabaseBuilder
import org.dishch.medcalculator.feature.medications.di.initializeNonWebData
import org.dishch.medcalculator.feature.medications.di.medicationRepositoryModule
import org.koin.core.Koin
import org.koin.dsl.module

actual fun platformModule() = module {
    includes(medicationRepositoryModule)
    single { getDatabaseBuilder(get()) }
    single { createDataStore(get()) }
}

actual suspend fun initializePlatformData(koin: Koin) {
    initializeNonWebData(koin)
}
