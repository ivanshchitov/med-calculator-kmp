package org.dishch.medcalculator.core.di

import org.dishch.medcalculator.core.data.InitializationState
import org.dishch.medcalculator.core.data.locale.LocaleRepositoryImpl
import org.dishch.medcalculator.core.data.medications.ResourcesMedicationJsonSource
import org.dishch.medcalculator.core.data.preferences.PreferenceManager
import org.dishch.medcalculator.core.data.preferences.PreferencesRepositoryImpl
import org.dishch.medcalculator.core.domain.locale.LocaleRepository
import org.dishch.medcalculator.core.domain.medications.MedicationJsonSource
import org.dishch.medcalculator.core.domain.preferences.PreferencesRepository
import org.koin.dsl.bind
import org.koin.dsl.module

val coreModule = module {
    single { PreferenceManager(get()) }
    single { InitializationState() }
    single<LocaleRepository> { LocaleRepositoryImpl() }
    single<MedicationJsonSource> { ResourcesMedicationJsonSource() }
    single {
        PreferencesRepositoryImpl(get())
    } bind PreferencesRepository::class
}
