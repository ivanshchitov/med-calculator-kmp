package org.dishch.medcalculator.core.platform

import kotlinx.browser.window

actual val isWebPlatform: Boolean = true

actual fun needsManualKeyboardScroll(): Boolean {
    val navigator = window.navigator
    val userAgent = navigator.userAgent
    val isIPad = navigator.platform == "MacIntel" && navigator.maxTouchPoints > 1
    return userAgent.contains("iPhone", ignoreCase = true) ||
        userAgent.contains("iPad", ignoreCase = true) ||
        userAgent.contains("iPod", ignoreCase = true) ||
        isIPad
}
