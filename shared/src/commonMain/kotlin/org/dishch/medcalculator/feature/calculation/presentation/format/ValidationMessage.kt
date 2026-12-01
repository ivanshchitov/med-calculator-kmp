package org.dishch.medcalculator.feature.calculation.presentation.format

import androidx.compose.runtime.Composable
import medcalculator.shared.generated.resources.Res
import medcalculator.shared.generated.resources.min_months_supporting_text
import medcalculator.shared.generated.resources.min_weight_supporting_text
import medcalculator.shared.generated.resources.min_years_supporting_text
import medcalculator.shared.generated.resources.weight_supporting_text
import org.dishch.medcalculator.core.format.formatAsDecimal
import org.dishch.medcalculator.core.model.AgeUnit
import org.dishch.medcalculator.core.model.isYears
import org.dishch.medcalculator.core.model.toAge
import org.dishch.medcalculator.core.ui.format.supportingText
import org.dishch.medcalculator.feature.calculation.domain.usecase.ValidationError
import org.dishch.medcalculator.feature.calculation.domain.usecase.ValidationErrorCode
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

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
