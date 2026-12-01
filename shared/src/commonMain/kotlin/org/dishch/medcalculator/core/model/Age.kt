package org.dishch.medcalculator.core.model

const val ONE_YEAR_MONTHS = 12
const val ADULT_AGE_MONTHS = 18 * ONE_YEAR_MONTHS

fun Int.isYears(): Boolean = this >= ONE_YEAR_MONTHS
fun Int.toAge(): Int = if (isYears()) this / ONE_YEAR_MONTHS else this
