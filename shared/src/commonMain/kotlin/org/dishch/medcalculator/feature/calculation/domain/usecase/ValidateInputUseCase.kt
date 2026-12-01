package org.dishch.medcalculator.feature.calculation.domain.usecase

import org.dishch.medcalculator.core.model.ONE_YEAR_MONTHS
import org.dishch.medcalculator.core.model.isYears
import org.dishch.medcalculator.core.model.toAge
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
        val weight = weightString.toDoubleOrNull() ?: 0.0
        val isWeightLessThanMin = minWeight != null && weight < minWeight
        val isWeightInputIncorrect = weightString.isBlank() || weight == 0.0 || weight > 150.0
        if (isWeightLessThanMin) {
            return listOf(ValidationError(
                code = ValidationErrorCode.WeightTooLow,
                minWeight = minWeight
            ))
        }
        if (isWeightInputIncorrect) {
            return listOf(ValidationError(
                code = ValidationErrorCode.InvalidWeightFormat,
                minWeight = minWeight ?: 1.0
            ))
        }
        return emptyList()
    }

    private fun validateAge(ageString: String, ageUnit: AgeUnit, minMonths: Int): List<ValidationError> {
        val age = ageString.toIntOrNull() ?: 0
        val ageInMonths = if (ageUnit == AgeUnit.YEARS) age * ONE_YEAR_MONTHS else age
        val maxAge = if (ageUnit == AgeUnit.YEARS) 17 else 11
        val isAgeLessThanMin = (ageString.isBlank() && minMonths > 0) || ageInMonths < minMonths
        val isAgeInputIncorrect = (ageString.isBlank() && minMonths == 0) || age == 0 || age > maxAge

        if (isAgeLessThanMin) {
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

        if (isAgeInputIncorrect) {
            return listOf(ValidationError(
                code = ValidationErrorCode.InvalidAgeFormat,
                minMonths = minMonths,
                ageUnit = ageUnit
            ))
        }

        return emptyList()
    }
}
