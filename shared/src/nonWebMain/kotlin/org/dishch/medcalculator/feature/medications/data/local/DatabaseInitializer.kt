package org.dishch.medcalculator.feature.medications.data.local

import androidx.room.useWriterConnection
import kotlinx.serialization.json.Json
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.dishch.medcalculator.core.data.preferences.PreferenceManager
import org.dishch.medcalculator.core.domain.medications.MedicationJsonSource
import kotlin.Unit

private val json = Json { ignoreUnknownKeys = true }

suspend fun initializeDatabase(
    database: AppDatabase,
    preferenceManager: PreferenceManager,
    jsonSource: MedicationJsonSource,
    currentVersion: Long
): Result<Unit> = runCatching {
    importMedicationData(
        storedVersion = preferenceManager.currentStoredVersion.first(),
        currentVersion = currentVersion,
        loadJson = {
            withContext(Dispatchers.IO) {
                json.decodeFromString<MedicationsDataJson>(jsonSource.readText())
            }
        },
        replaceData = { medications, dosageRegimens ->
            database.useWriterConnection {
                database.getMedicationDao().replaceMedicationData(
                    medications,
                    dosageRegimens
                )
            }
        },
        updateVersion = {
            preferenceManager.updateCurrentStoredVersion(currentVersion)
        }
    ).getOrThrow()
}

internal suspend fun importMedicationData(
    storedVersion: Long,
    currentVersion: Long,
    loadJson: suspend () -> MedicationsDataJson,
    replaceData: suspend (List<MedicationEntity>, List<DosageRegimenEntity>) -> Unit,
    updateVersion: suspend () -> Unit
): Result<Unit> = runCatching {
    if (storedVersion >= currentVersion)
        return@runCatching

    val dataJson = loadJson()
    val (medications, dosageRegimens) = DataImportConverter.convert(dataJson)
    replaceData(medications, dosageRegimens)
    updateVersion()
}
