package org.dishch.medcalculator.core.data.locale

import org.dishch.medcalculator.core.data.locale.LocaleHelper
import org.dishch.medcalculator.core.domain.locale.LocaleRepository

class LocaleRepositoryImpl : LocaleRepository {

    override fun getCurrentLanguageCode(): String = LocaleHelper.getSystemLanguageCode()
}