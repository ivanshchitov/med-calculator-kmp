package org.dishch.medcalculator.core.data.locale

import platform.Foundation.NSLocale
import platform.Foundation.currentLocale
import platform.Foundation.languageCode

internal actual object LocaleHelper {

    actual fun getSystemLanguageCode(): String = NSLocale.currentLocale.languageCode ?: "en"
}