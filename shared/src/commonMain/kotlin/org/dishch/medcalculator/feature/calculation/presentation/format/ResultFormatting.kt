package org.dishch.medcalculator.feature.calculation.presentation.format

import androidx.compose.runtime.Composable
import medcalculator.shared.generated.resources.Res
import medcalculator.shared.generated.resources.mg_format
import medcalculator.shared.generated.resources.ml_format
import org.dishch.medcalculator.feature.calculation.domain.model.RouteCalculationResults
import org.dishch.medcalculator.core.format.formatAsDecimal
import org.jetbrains.compose.resources.stringResource

val RouteCalculationResults.formattedDoseRange: String
    get() = if (minDoseMg == maxDoseMg) {
        minDoseMg.formatAsDecimal()
    } else {
        "${minDoseMg.formatAsDecimal()}-${maxDoseMg.formatAsDecimal()}"
    }

val RouteCalculationResults.formattedVolumeRange: String
    get() = if (minVolMl == maxVolMl) {
        minVolMl.formatAsDecimal()
    } else {
        "${minVolMl.formatAsDecimal()}-${maxVolMl.formatAsDecimal()}"
    }

val RouteCalculationResults.formattedMaxSingleDose: String
    @Composable
    get() = stringResource(Res.string.mg_format, maxSingleDose?.formatAsDecimal() ?: "")

val RouteCalculationResults.formattedMaxSingleVolume: String
    @Composable
    get() = stringResource(Res.string.ml_format, maxSingleVolume?.formatAsDecimal() ?: "")
