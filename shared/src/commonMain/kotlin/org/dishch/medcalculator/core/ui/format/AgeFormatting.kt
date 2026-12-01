package org.dishch.medcalculator.core.ui.format

import androidx.compose.runtime.Composable
import medcalculator.shared.generated.resources.Res
import medcalculator.shared.generated.resources.age_limit_months_plurals
import medcalculator.shared.generated.resources.age_limit_years_plurals
import medcalculator.shared.generated.resources.age_supporting_months
import medcalculator.shared.generated.resources.age_supporting_years
import medcalculator.shared.generated.resources.months_format
import medcalculator.shared.generated.resources.months_suffix
import medcalculator.shared.generated.resources.years_format
import medcalculator.shared.generated.resources.years_suffix
import org.dishch.medcalculator.core.model.AgeUnit
import org.dishch.medcalculator.core.model.ONE_YEAR_MONTHS
import org.dishch.medcalculator.core.model.isYears
import org.dishch.medcalculator.core.model.toAge
import org.jetbrains.compose.resources.PluralStringResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource

@Composable
fun Int.toFormattedAgeLimit(): String {
    return if (isYears() || this == 0) {
        val years = this / ONE_YEAR_MONTHS
        pluralStringResource(Res.plurals.age_limit_years_plurals, years, years)
    } else {
        pluralStringResource(Res.plurals.age_limit_months_plurals, this, this)
    }
}

@Composable
fun Int.toAgePluralsString(): String {
    val pluralsRes = if (isYears()) Res.plurals.years_format else Res.plurals.months_format
    return pluralStringResource(pluralsRes, this.toAge(), this.toAge())
}

val AgeUnit.suffix: PluralStringResource
    get() = when (this) {
        AgeUnit.MONTHS -> Res.plurals.months_suffix
        AgeUnit.YEARS -> Res.plurals.years_suffix
    }

val AgeUnit.supportingText: StringResource
    get() = when (this) {
        AgeUnit.MONTHS -> Res.string.age_supporting_months
        AgeUnit.YEARS -> Res.string.age_supporting_years
    }
