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
    val storedVersion = preferenceManager.currentStoredVersion.first()

    if (storedVersion >= currentVersion)
        return@runCatching

    withContext(Dispatchers.IO) {
        val dataJson = json.decodeFromString<MedicationsDataJson>(jsonSource.readText())
        val (medications, dosageRegimens) = DataImportConverter.convert(dataJson)
        database.useWriterConnection {
            database.getMedicationDao().replaceMedicationData(
                medications,
                dosageRegimens
            )
        }

        preferenceManager.updateCurrentStoredVersion(currentVersion)
    }
}
