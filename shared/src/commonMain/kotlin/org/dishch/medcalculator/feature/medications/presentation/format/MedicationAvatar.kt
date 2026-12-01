package org.dishch.medcalculator.feature.medications.presentation.format

import androidx.compose.ui.graphics.Color
import org.dishch.medcalculator.core.ui.theme.AppColors

fun medicationAvatarColor(name: String): Color =
    AppColors.AvatarColors[(name.hashCode() and Int.MAX_VALUE) % AppColors.AvatarColors.size]
