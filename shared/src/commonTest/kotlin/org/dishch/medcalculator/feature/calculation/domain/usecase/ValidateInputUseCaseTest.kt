package org.dishch.medcalculator.feature.calculation.domain.usecase

import org.dishch.medcalculator.core.model.AgeUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ValidateInputUseCaseTest {

    private val useCase = ValidateInputUseCase()

    private fun validate(
        weight: String = "12.5",
        age: String = "3",
        ageUnit: AgeUnit = AgeUnit.YEARS,
        minMonths: Int = 0,
        minWeight: Double? = 1.0
    ) = useCase(
        weightString = weight,
        ageString = age,
        ageUnit = ageUnit,
        minMonths = minMonths,
        minWeight = minWeight
    )

    @Test
    fun acceptsValidInput() {
        val result = validate()

        assertTrue(result.isValid)
        assertTrue(result.errors.isEmpty())
    }

    @Test
    fun rejectsBlankWeight() {
        val result = validate(weight = "")

        assertEquals(listOf(ValidationErrorCode.InvalidWeightFormat), result.errors.map { it.code })
    }

    @Test
    fun rejectsZeroWeight() {
        val result = validate(weight = "0")

        assertEquals(listOf(ValidationErrorCode.WeightTooLow), result.errors.map { it.code })
    }

    @Test
    fun rejectsWeightAboveLimit() {
        val result = validate(weight = "151")

        assertEquals(listOf(ValidationErrorCode.InvalidWeightFormat), result.errors.map { it.code })
    }

    @Test
    fun acceptsWeightAtLimit() {
        val result = validate(weight = "150")

        assertTrue(result.isValid)
    }

    @Test
    fun rejectsWeightBelowMinimum() {
        val result = validate(weight = "0.5", minWeight = 1.0)

        assertEquals(listOf(ValidationErrorCode.WeightTooLow), result.errors.map { it.code })
    }

    @Test
    fun rejectsBlankAgeWhenMinimumIsPositive() {
        val result = validate(age = "", minMonths = 6)

        assertEquals(listOf(ValidationErrorCode.InvalidAgeFormat), result.errors.map { it.code })
    }

    @Test
    fun rejectsBlankAgeWhenMinimumIsZero() {
        val result = validate(age = "", minMonths = 0)

        assertEquals(listOf(ValidationErrorCode.InvalidAgeFormat), result.errors.map { it.code })
    }

    @Test
    fun rejectsZeroAge() {
        val result = validate(age = "0")

        assertEquals(listOf(ValidationErrorCode.InvalidAgeFormat), result.errors.map { it.code })
    }

    @Test
    fun acceptsZeroMonthsWhenMinimumIsZero() {
        val result = validate(age = "0", ageUnit = AgeUnit.MONTHS, minMonths = 0)

        assertTrue(result.isValid)
    }

    @Test
    fun rejectsZeroMonthsWhenMinimumIsPositive() {
        val result = validate(age = "0", ageUnit = AgeUnit.MONTHS, minMonths = 6)

        assertEquals(listOf(ValidationErrorCode.MonthsTooLow), result.errors.map { it.code })
    }

    @Test
    fun rejectsAgeAboveYearLimit() {
        val result = validate(age = "18", ageUnit = AgeUnit.YEARS)

        assertEquals(listOf(ValidationErrorCode.InvalidAgeFormat), result.errors.map { it.code })
    }

    @Test
    fun acceptsAgeAtYearLimit() {
        val result = validate(age = "17", ageUnit = AgeUnit.YEARS)

        assertTrue(result.isValid)
    }

    @Test
    fun rejectsAgeAboveMonthLimit() {
        val result = validate(age = "12", ageUnit = AgeUnit.MONTHS)

        assertEquals(listOf(ValidationErrorCode.InvalidAgeFormat), result.errors.map { it.code })
    }

    @Test
    fun acceptsAgeAtMonthLimit() {
        val result = validate(age = "11", ageUnit = AgeUnit.MONTHS)

        assertTrue(result.isValid)
    }

    @Test
    fun rejectsAgeBelowYearMinimum() {
        val result = validate(age = "1", ageUnit = AgeUnit.YEARS, minMonths = 24)

        assertEquals(listOf(ValidationErrorCode.YearsTooLow), result.errors.map { it.code })
    }

    @Test
    fun rejectsAgeBelowMonthMinimum() {
        val result = validate(age = "3", ageUnit = AgeUnit.MONTHS, minMonths = 6)

        assertEquals(listOf(ValidationErrorCode.MonthsTooLow), result.errors.map { it.code })
    }

    @Test
    fun reportsWeightAndAgeErrorsTogether() {
        val result = validate(weight = "0", age = "0")

        assertEquals(
            listOf(ValidationErrorCode.WeightTooLow, ValidationErrorCode.InvalidAgeFormat),
            result.errors.map { it.code }
        )
    }
}
