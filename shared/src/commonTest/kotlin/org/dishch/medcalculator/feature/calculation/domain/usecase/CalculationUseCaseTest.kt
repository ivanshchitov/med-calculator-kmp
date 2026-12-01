package org.dishch.medcalculator.feature.calculation.domain.usecase

import org.dishch.medcalculator.core.model.AgeUnit
import org.dishch.medcalculator.feature.medications.domain.model.DosageRegimen
import org.dishch.medcalculator.feature.medications.domain.model.DosageUnit
import org.dishch.medcalculator.feature.medications.domain.model.Medication
import org.dishch.medcalculator.feature.medications.domain.model.Route
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CalculationUseCaseTest {

    private val useCase = CalculationUseCase()

    private val medication = Medication(
        id = "atropine",
        name = "Atropinum",
        dosage = 1.0,
        maxSingleDose = 1.0,
        ageLimit = 0
    )

    private fun regimen(
        fromMonths: Int = 0,
        toMonths: Int = 216,
        fromKg: Double? = null,
        toKg: Double? = null,
        minDose: Double? = 0.01,
        maxDose: Double? = 0.02,
        maxDoseMg: Double? = null,
        route: Route = Route.IV,
        dosageUnit: DosageUnit = DosageUnit.MG_PER_KG
    ) = DosageRegimen(
        id = 1,
        fromMonths = fromMonths,
        toMonths = toMonths,
        fromKg = fromKg,
        toKg = toKg,
        minDose = minDose,
        maxDose = maxDose,
        maxDoseMg = maxDoseMg,
        route = route,
        dosageUnit = dosageUnit,
        medicationId = medication.id
    )

    @Test
    fun returnsNullWithoutMedication() {
        val result = useCase(weight = 12.5, age = 3, ageUnit = AgeUnit.YEARS, selectedMedication = null, dosageRegimens = listOf(regimen()))
        assertNull(result)
    }

    @Test
    fun returnsNullForNonPositiveConcentration() {
        val result = useCase(
            weight = 12.5,
            age = 3,
            ageUnit = AgeUnit.YEARS,
            selectedMedication = medication.copy(dosage = 0.0),
            dosageRegimens = listOf(regimen())
        )
        assertNull(result)
    }

    @Test
    fun returnsNullWithoutRegimens() {
        val result = useCase(weight = 12.5, age = 3, ageUnit = AgeUnit.YEARS, selectedMedication = medication, dosageRegimens = emptyList())
        assertNull(result)
    }

    @Test
    fun calculatesMilligramsForWeightRange() {
        val result = useCase(
            weight = 12.5,
            age = 3,
            ageUnit = AgeUnit.YEARS,
            selectedMedication = medication,
            dosageRegimens = listOf(
                regimen(fromKg = 10.0, toKg = 20.0, minDose = 0.01, maxDose = 0.02, dosageUnit = DosageUnit.MG)
            )
        )

        val iv = result!!.resultsByRoute.getValue(Route.IV)
        assertEquals(0.01, iv.minDoseMg)
        assertEquals(0.02, iv.maxDoseMg)
        assertEquals(0.01, iv.minVolMl)
        assertEquals(0.02, iv.maxVolMl)
        assertFalse(iv.contraindicated)
        assertFalse(iv.isMaxDailyDoseExceeded)
    }

    @Test
    fun calculatesMilligramsPerKilogramForWeightRange() {
        val result = useCase(
            weight = 10.0,
            age = 3,
            ageUnit = AgeUnit.YEARS,
            selectedMedication = medication,
            dosageRegimens = listOf(
                regimen(fromKg = 5.0, toKg = 20.0, minDose = 0.1, maxDose = 0.2, dosageUnit = DosageUnit.MG_PER_KG)
            )
        )

        val iv = result!!.resultsByRoute.getValue(Route.IV)
        assertEquals(1.0, iv.minDoseMg)
        assertEquals(2.0, iv.maxDoseMg)
        assertEquals(1.0, iv.minVolMl)
        assertEquals(2.0, iv.maxVolMl)
    }

    @Test
    fun selectsRegimenByAgeWhenWeightRangeIsMissing() {
        val result = useCase(
            weight = 12.5,
            age = 3,
            ageUnit = AgeUnit.YEARS,
            selectedMedication = medication,
            dosageRegimens = listOf(
                regimen(fromMonths = 24, toMonths = 216, minDose = 0.1, maxDose = 0.2, dosageUnit = DosageUnit.MG)
            )
        )

        assertEquals(setOf(Route.IV), result!!.resultsByRoute.keys)
    }

    @Test
    fun skipsRegimenOutsideAgeRange() {
        val result = useCase(
            weight = 12.5,
            age = 1,
            ageUnit = AgeUnit.YEARS,
            selectedMedication = medication,
            dosageRegimens = listOf(
                regimen(fromMonths = 24, toMonths = 216)
            )
        )

        assertTrue(result!!.resultsByRoute.isEmpty())
    }

    @Test
    fun marksContraindicatedWhenDoseIsMissing() {
        val result = useCase(
            weight = 12.5,
            age = 3,
            ageUnit = AgeUnit.YEARS,
            selectedMedication = medication,
            dosageRegimens = listOf(
                regimen(minDose = null, maxDose = null, dosageUnit = DosageUnit.MG)
            )
        )

        val iv = result!!.resultsByRoute.getValue(Route.IV)
        assertTrue(iv.contraindicated)
        assertEquals(0.0, iv.minDoseMg)
        assertEquals(0.0, iv.maxDoseMg)
    }

    @Test
    fun flagsExceededMaxSingleDose() {
        val result = useCase(
            weight = 10.0,
            age = 3,
            ageUnit = AgeUnit.YEARS,
            selectedMedication = medication,
            dosageRegimens = listOf(
                regimen(
                    fromKg = 5.0,
                    toKg = 20.0,
                    minDose = 0.1,
                    maxDose = 0.2,
                    maxDoseMg = 0.15,
                    dosageUnit = DosageUnit.MG_PER_KG
                )
            )
        )

        val iv = result!!.resultsByRoute.getValue(Route.IV)
        assertTrue(iv.isMaxDailyDoseExceeded)
        assertEquals(0.15, iv.maxSingleDose)
        assertEquals(0.15, iv.maxSingleVolume)
    }

    @Test
    fun usesMedicationMaxSingleDoseWhenRegimenHasNone() {
        val result = useCase(
            weight = 10.0,
            age = 3,
            ageUnit = AgeUnit.YEARS,
            selectedMedication = medication.copy(maxSingleDose = 0.5),
            dosageRegimens = listOf(
                regimen(fromKg = 5.0, toKg = 20.0, minDose = 0.1, maxDose = 0.2, dosageUnit = DosageUnit.MG_PER_KG)
            )
        )

        val iv = result!!.resultsByRoute.getValue(Route.IV)
        assertEquals(0.5, iv.maxSingleDose)
        assertEquals(0.5, iv.maxSingleVolume)
    }

    @Test
    fun returnsResultsForEveryMatchedRoute() {
        val result = useCase(
            weight = 10.0,
            age = 3,
            ageUnit = AgeUnit.YEARS,
            selectedMedication = medication,
            dosageRegimens = listOf(
                regimen(route = Route.IV),
                regimen(route = Route.IM, minDose = 0.02, maxDose = 0.03),
                regimen(route = Route.SC, minDose = 0.04, maxDose = 0.05)
            )
        )

        assertEquals(setOf(Route.IV, Route.IM, Route.SC), result!!.resultsByRoute.keys)
        assertEquals(0.2, result.resultsByRoute.getValue(Route.IM).minDoseMg)
        assertEquals(0.4, result.resultsByRoute.getValue(Route.SC).minDoseMg)
    }
}
