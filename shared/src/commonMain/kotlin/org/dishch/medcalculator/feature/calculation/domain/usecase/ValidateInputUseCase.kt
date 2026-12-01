package org.dishch.medcalculator.feature.calculation.domain.usecase

import org.dishch.medcalculator.core.model.ONE_YEAR_MONTHS
import org.dishch.medcalculator.core.model.isYears
import org.dishch.medcalculator.core.model.AgeUnit
import kotlin.text.isBlank

data class ValidationState(
    val isValid: Boolean,
    val errors: List<ValidationError> = emptyList()
)

sealed interface ValidationErrorCode {
    object InvalidWeightFormat : ValidationErrorCode
    object WeightTooLow : ValidationErrorCode
    object InvalidAgeFormat : ValidationErrorCode
    object MonthsTooLow : ValidationErrorCode
    object YearsTooLow : ValidationErrorCode
}

data class ValidationError(
    val code: ValidationErrorCode,
    val minWeight: Double? = null,
    val minMonths: Int = 0,
    val ageUnit: AgeUnit? = null,
)

class ValidateInputUseCase {

    operator fun invoke(
        weightString: String,
        ageString: String,
        ageUnit: AgeUnit,
        minMonths: Int,
        minWeight: Double?
    ): ValidationState {
        val errors = buildList {
            addAll(validateWeight(weightString, minWeight))
            addAll(validateAge(ageString, ageUnit, minMonths))
        }

        return ValidationState(
            isValid = errors.isEmpty(),
            errors = errors
        )
    }

    private fun validateWeight(weightString: String, minWeight: Double?): List<ValidationError> {
        val weight = weightString.toDoubleOrNull()
        val invalidFormat = ValidationError(
            code = ValidationErrorCode.InvalidWeightFormat,
            minWeight = minWeight ?: 1.0
        )

        if (weightString.isBlank() || weight == null || weight > 150.0) {
            return listOf(invalidFormat)
        }
        if (weight <= 0.0 && (minWeight == null || minWeight <= 0.0)) {
            return listOf(invalidFormat)
        }
        if (minWeight != null && weight < minWeight) {
            return listOf(ValidationError(
                code = ValidationErrorCode.WeightTooLow,
                minWeight = minWeight
            ))
        }
        return emptyList()
    }

    private fun validateAge(ageString: String, ageUnit: AgeUnit, minMonths: Int): List<ValidationError> {
        val age = ageString.toIntOrNull()
        val maxAge = if (ageUnit == AgeUnit.YEARS) 17 else 11
        val invalidFormat = ValidationError(
            code = ValidationErrorCode.InvalidAgeFormat,
            minMonths = minMonths,
            ageUnit = ageUnit
        )

        if (ageString.isBlank() || age == null || age < 0 || age > maxAge) {
            return listOf(invalidFormat)
        }

        val ageInMonths = if (ageUnit == AgeUnit.YEARS) age * ONE_YEAR_MONTHS else age

        if (ageInMonths < minMonths) {
            return if (minMonths.isYears()) {
                listOf(ValidationError(
                    code = ValidationErrorCode.YearsTooLow,
                    minMonths = minMonths
                ))
            } else {
                listOf(ValidationError(
                    code = ValidationErrorCode.MonthsTooLow,
                    minMonths = minMonths
                ))
            }
        }

        val isZeroAllowed = ageUnit == AgeUnit.MONTHS && minMonths == 0
        if (age == 0 && !isZeroAllowed) {
            return listOf(invalidFormat)
        }

        return emptyList()
    }
}
