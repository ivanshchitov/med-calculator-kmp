package org.dishch.medcalculator.feature.medications.data.local

import java.io.File
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.dishch.medcalculator.core.model.DosageUnit
import org.dishch.medcalculator.core.model.Route
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DataImportConverterTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun importsEveryMedicationAndRuleFromBundledJson() = runTest {
        val data = json.decodeFromString<MedicationsDataJson>(bundledJson())

        val (medications, regimens) = DataImportConverter.convert(data)

        val expectedRules = data.medications.sumOf { medication ->
            medication.dosageRegimens.sumOf { regimen -> regimen.rules.size }
        }
        assertEquals(25, medications.size)
        assertEquals(expectedRules, regimens.size)
        assertEquals(88, regimens.size)
        assertEquals(medications.size, medications.map { it.id }.distinct().size)
        assertTrue(regimens.all { it.medicationId in medications.map { medication -> medication.id } })
    }

    @Test
    fun keepsRoutesAndDosageUnits() = runTest {
        val data = json.decodeFromString<MedicationsDataJson>(bundledJson())

        val (_, regimens) = DataImportConverter.convert(data)

        assertEquals(setOf(Route.IV, Route.IM, Route.SC), regimens.map { it.route }.toSet())
        assertEquals(
            setOf(DosageUnit.MG, DosageUnit.MG_PER_KG),
            regimens.map { it.dosageUnit }.toSet()
        )
    }

    @Test
    fun importsMedicationAllowedFromBirth() = runTest {
        val data = json.decodeFromString<MedicationsDataJson>(bundledJson())

        val (medications, _) = DataImportConverter.convert(data)

        val adrenalin = medications.single { it.id == "adrenalin" }
        assertEquals(0, adrenalin.minAgeMonths)
    }

    private fun bundledJson(): String =
        listOf(
            File("src/commonMain/composeResources/files/medications.json"),
            File("shared/src/commonMain/composeResources/files/medications.json")
        ).first { it.isFile }.readText()
}
