package org.dishch.medcalculator.ui.helpers

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChildFriendly
import androidx.compose.material.icons.outlined.Face2
import androidx.compose.material.icons.outlined.Face3
import androidx.compose.material.icons.outlined.Face6
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import medcalculator.shared.generated.resources.Res
import medcalculator.shared.generated.resources.age_limit_months_plurals
import medcalculator.shared.generated.resources.age_limit_years_plurals
import medcalculator.shared.generated.resources.age_range_format
import medcalculator.shared.generated.resources.age_supporting_months
import medcalculator.shared.generated.resources.age_supporting_years
import medcalculator.shared.generated.resources.contraindicated
import medcalculator.shared.generated.resources.from_kg_format
import medcalculator.shared.generated.resources.mg_format
import medcalculator.shared.generated.resources.mg_per_kg_format
import medcalculator.shared.generated.resources.months_format
import medcalculator.shared.generated.resources.min_months_supporting_text
import medcalculator.shared.generated.resources.min_weight_supporting_text
import medcalculator.shared.generated.resources.min_years_supporting_text
import medcalculator.shared.generated.resources.months_suffix
import medcalculator.shared.generated.resources.weight_range_format
import medcalculator.shared.generated.resources.weight_supporting_text
import medcalculator.shared.generated.resources.years_format
import medcalculator.shared.generated.resources.years_suffix
import org.dishch.medcalculator.core.model.ADULT_AGE_MONTHS
import org.dishch.medcalculator.core.model.ONE_YEAR_MONTHS
import org.dishch.medcalculator.core.model.isYears
import org.dishch.medcalculator.core.model.toAge
import org.dishch.medcalculator.domain.model.AgeUnit
import org.dishch.medcalculator.domain.model.DosageRegimen
import org.dishch.medcalculator.domain.model.DosageUnit
import org.dishch.medcalculator.domain.model.isFromKgValid
import org.dishch.medcalculator.domain.model.isWeightRangeValid
import org.dishch.medcalculator.domain.usecase.ValidationError
import org.dishch.medcalculator.domain.usecase.ValidationErrorCode
import org.dishch.medcalculator.formatAsDecimal
import org.jetbrains.compose.resources.PluralStringResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

// Age formatting helpers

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

// DosageRegimen extensions

val DosageRegimen.formattedMinDose: String
    get() = minDose?.formatAsDecimal(3) ?: ""

val DosageRegimen.formattedMaxDose: String
    get() = maxDose?.formatAsDecimal(3) ?: ""

val DosageRegimen.formattedDoseRange: String
    get() = if (minDose == maxDose)
        formattedMinDose
    else
        "$formattedMinDose-$formattedMaxDose"

val DosageRegimen.formattedAgeRange: String
    @Composable
    get() = when {
        toMonths >= ADULT_AGE_MONTHS -> fromMonths.toFormattedAgeLimit()
        else -> {
            var startAgeString = fromMonths.toAge().toString()
            if (fromMonths.isYears() != toMonths.isYears()) {
                startAgeString = fromMonths.toAgePluralsString()
            }
            stringResource(Res.string.age_range_format,
                startAgeString,
                toMonths.toAgePluralsString()
            )
        }
    }

val DosageRegimen.formattedWeightRange: String
    @Composable
    get() = if (isWeightRangeValid()) {
        stringResource(
            Res.string.weight_range_format,
            fromKg?.formatAsDecimal() ?: "",
            toKg?.formatAsDecimal() ?: ""
        )
    } else if (isFromKgValid()) {
        stringResource(Res.string.from_kg_format, fromKg?.formatAsDecimal() ?: "")
    } else ""

val DosageRegimen.unitStringFormat: StringResource
    get() = if (dosageUnit == DosageUnit.MG_PER_KG)
        Res.string.mg_per_kg_format
    else
        Res.string.mg_format

val DosageRegimen.doseDisplayString: String
    @Composable
    get() =  if (minDose == null || maxDose == null)
        stringResource(Res.string.contraindicated)
    else
        stringResource(unitStringFormat, formattedDoseRange)

val DosageRegimen.formattedMaxSingleDose: String
    @Composable
    get() = stringResource(Res.string.mg_format, maxDoseMg?.formatAsDecimal(3) ?: "")

val DosageRegimen.icon: ImageVector
    get() = when {
        fromMonths < 12 -> Icons.Outlined.ChildFriendly   // less than 1 year
        fromMonths.toAge() < 8 -> Icons.Outlined.Face3    // less than 8 years
        fromMonths.toAge() < 14 -> Icons.Outlined.Face2   // less than 14
        else -> Icons.Outlined.Face6                      // 15 years and older
    }

// AgeUnit formatting helpers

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

// ValidationError formatting

@Composable
fun ValidationError.toMessage(): String = when (code) {
    ValidationErrorCode.InvalidWeightFormat -> stringResource(
        Res.string.weight_supporting_text,
        (minWeight ?: 1.0).formatAsDecimal()
    )

    ValidationErrorCode.WeightTooLow -> stringResource(
        Res.string.min_weight_supporting_text,
        (minWeight ?: 0.0).formatAsDecimal()
    )

    ValidationErrorCode.InvalidAgeFormat -> {
        val unit = ageUnit ?: AgeUnit.YEARS
        stringResource(
            unit.supportingText,
            if (unit == AgeUnit.YEARS && !minMonths.isYears()) 1 else minMonths.toAge().coerceAtLeast(1)
        )
    }

    ValidationErrorCode.MonthsTooLow -> stringResource(
        Res.string.min_months_supporting_text,
        minMonths.toAge().coerceAtLeast(1)
    )

    ValidationErrorCode.YearsTooLow -> {
        val years = minMonths.toAge().coerceAtLeast(1)
        pluralStringResource(Res.plurals.min_years_supporting_text, years, years)
    }
}
