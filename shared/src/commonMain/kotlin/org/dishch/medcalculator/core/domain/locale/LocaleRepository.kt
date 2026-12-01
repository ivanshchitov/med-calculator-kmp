package org.dishch.medcalculator.core.domain.locale

interface LocaleRepository {
    fun getCurrentLanguageCode(): String
}
