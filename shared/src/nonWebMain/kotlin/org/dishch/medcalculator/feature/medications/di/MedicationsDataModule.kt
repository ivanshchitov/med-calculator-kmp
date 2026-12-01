package org.dishch.medcalculator.feature.medications.di

import MedCalculator.shared.AppConfig
import org.dishch.medcalculator.core.data.preferences.PreferenceManager
import org.dishch.medcalculator.feature.medications.data.local.AppDatabase
import org.dishch.medcalculator.feature.medications.data.local.getRoomDatabase
import org.dishch.medcalculator.feature.medications.data.local.initializeDatabase
import org.dishch.medcalculator.feature.medications.data.repository.MedicationRepositoryImpl
import org.dishch.medcalculator.feature.medications.domain.repository.MedicationRepository
import org.koin.core.Koin
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module

val medicationRepositoryModule: Module = module {
    single { getRoomDatabase(get()) }
    single {
        MedicationRepositoryImpl(
            dao = get<AppDatabase>().getMedicationDao(),
            localeRepository = get()
        )
    } bind MedicationRepository::class
}

suspend fun initializeNonWebData(koin: Koin) {
    runCatching {
        initializeDatabase(
            database = koin.get<AppDatabase>(),
            preferenceManager = koin.get<PreferenceManager>(),
            jsonSource = koin.get(),
            currentVersion = AppConfig.VERSION_CODE
        ).getOrThrow()
    }.onFailure { error ->
        println("Database initialization failed: ${error.stackTraceToString()}")
    }
}
