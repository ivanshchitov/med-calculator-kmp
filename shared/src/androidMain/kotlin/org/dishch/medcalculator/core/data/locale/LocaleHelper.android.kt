package org.dishch.medcalculator.core.data.locale

import java.util.Locale

internal actual object LocaleHelper {

    actual fun getSystemLanguageCode(): String = Locale.getDefault().language
}