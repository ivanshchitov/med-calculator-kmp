package org.dishch.medcalculator.feature.medications.data.local

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DatabaseInitializerTest {

    private val data = MedicationsDataJson(
        medications = listOf(
            MedicationJson(
                id = "test",
                nameRu = "Тест",
                nameLatin = "Test",
                dosageMgPerMl = 1.0,
                minAgeMonths = 0,
                maxSingleDoseMg = null,
                dosageRegimens = listOf(
                    DosageRegimenJson(
                        route = "IV",
                        rules = listOf(
                            RuleJson(
                                fromMonths = 0,
                                toMonths = 216,
                                fromKg = null,
                                toKg = null,
                                doseMin = 0.01,
                                doseMax = 0.01,
                                unit = "MG_PER_KG",
                                maxDoseMg = null,
                                note = null
                            )
                        )
                    )
                )
            )
        )
    )

    @Test
    fun skipsImportForTheSameVersion() = runTest {
        var loads = 0
        var replacements = 0
        var versionUpdates = 0

        val result = importMedicationData(
            storedVersion = 3,
            currentVersion = 3,
            loadJson = { loads++; data },
            replaceData = { _, _ -> replacements++ },
            updateVersion = { versionUpdates++ }
        )

        assertTrue(result.isSuccess)
        assertEquals(0, loads)
        assertEquals(0, replacements)
        assertEquals(0, versionUpdates)
    }

    @Test
    fun replacesDataAndStoresVersionOnUpgrade() = runTest {
        var medicationCount = 0
        var regimenCount = 0
        var versionUpdates = 0

        val result = importMedicationData(
            storedVersion = 2,
            currentVersion = 3,
            loadJson = { data },
            replaceData = { medications, regimens ->
                medicationCount = medications.size
                regimenCount = regimens.size
            },
            updateVersion = { versionUpdates++ }
        )

        assertTrue(result.isSuccess)
        assertEquals(1, medicationCount)
        assertEquals(1, regimenCount)
        assertEquals(1, versionUpdates)
    }

    @Test
    fun keepsStoredVersionWhenImportFails() = runTest {
        var versionUpdates = 0

        val result = importMedicationData(
            storedVersion = 2,
            currentVersion = 3,
            loadJson = { data },
            replaceData = { _, _ -> error("write failed") },
            updateVersion = { versionUpdates++ }
        )

        assertTrue(result.isFailure)
        assertEquals(0, versionUpdates)
    }
}
