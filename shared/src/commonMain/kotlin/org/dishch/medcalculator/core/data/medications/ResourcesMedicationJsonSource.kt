package org.dishch.medcalculator.core.data.medications

import medcalculator.shared.generated.resources.Res
import org.dishch.medcalculator.core.domain.medications.MedicationJsonSource
import org.jetbrains.compose.resources.ExperimentalResourceApi

class ResourcesMedicationJsonSource : MedicationJsonSource {

    @OptIn(ExperimentalResourceApi::class)
    override suspend fun readText(): String =
        Res.readBytes("files/medications.json").decodeToString()
}
