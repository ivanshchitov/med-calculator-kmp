package org.dishch.medcalculator.core.data.locale

import kotlinx.browser.window

internal actual object LocaleHelper {

    actual fun getSystemLanguageCode(): String =
        window.navigator.language.substringBefore('-').lowercase()
}
