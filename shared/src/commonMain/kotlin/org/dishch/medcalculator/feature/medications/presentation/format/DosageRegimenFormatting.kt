package org.dishch.medcalculator.feature.medications.presentation.format

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChildFriendly
import androidx.compose.material.icons.outlined.Face2
import androidx.compose.material.icons.outlined.Face3
import androidx.compose.material.icons.outlined.Face6
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import medcalculator.shared.generated.resources.Res
import medcalculator.shared.generated.resources.age_range_format
import medcalculator.shared.generated.resources.contraindicated
import medcalculator.shared.generated.resources.from_kg_format
import medcalculator.shared.generated.resources.mg_format
import medcalculator.shared.generated.resources.mg_per_kg_format
import medcalculator.shared.generated.resources.weight_range_format
import org.dishch.medcalculator.core.format.formatAsDecimal
import org.dishch.medcalculator.core.model.ADULT_AGE_MONTHS
import org.dishch.medcalculator.core.model.isYears
import org.dishch.medcalculator.core.model.toAge
import org.dishch.medcalculator.core.ui.format.toAgePluralsString
import org.dishch.medcalculator.core.ui.format.toFormattedAgeLimit
import org.dishch.medcalculator.feature.medications.domain.model.DosageRegimen
import org.dishch.medcalculator.feature.medications.domain.model.DosageUnit
import org.dishch.medcalculator.feature.medications.domain.model.isFromKgValid
import org.dishch.medcalculator.feature.medications.domain.model.isWeightRangeValid
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

val DosageRegimen.formattedMinDose: String
    get() = minDose?.formatAsDecimal(3) ?: ""

val DosageRegimen.formattedMaxDose: String
    get() = maxDose?.formatAsDecimal(3) ?: ""

val DosageRegimen.formattedDoseRange: String
    get() = if (minDose == maxDose)
        formattedMinDose
    else
        "$formattedMinDose-$formattedMaxDose"

val DosageRegimen.formattedAgeRange: String
    @Composable
    get() = when {
        toMonths >= ADULT_AGE_MONTHS -> fromMonths.toFormattedAgeLimit()
        else -> {
            var startAgeString = fromMonths.toAge().toString()
            if (fromMonths.isYears() != toMonths.isYears()) {
                startAgeString = fromMonths.toAgePluralsString()
            }
            stringResource(
                Res.string.age_range_format,
                startAgeString,
                toMonths.toAgePluralsString()
            )
        }
    }

val DosageRegimen.formattedWeightRange: String
    @Composable
    get() = if (isWeightRangeValid()) {
        stringResource(
            Res.string.weight_range_format,
            fromKg?.formatAsDecimal() ?: "",
            toKg?.formatAsDecimal() ?: ""
        )
    } else if (isFromKgValid()) {
        stringResource(Res.string.from_kg_format, fromKg?.formatAsDecimal() ?: "")
    } else ""

val DosageRegimen.unitStringFormat: StringResource
    get() = if (dosageUnit == DosageUnit.MG_PER_KG)
        Res.string.mg_per_kg_format
    else
        Res.string.mg_format

val DosageRegimen.doseDisplayString: String
    @Composable
    get() = if (minDose == null || maxDose == null)
        stringResource(Res.string.contraindicated)
    else
        stringResource(unitStringFormat, formattedDoseRange)

val DosageRegimen.formattedMaxSingleDose: String
    @Composable
    get() = stringResource(Res.string.mg_format, maxDoseMg?.formatAsDecimal(3) ?: "")

val DosageRegimen.icon: ImageVector
    get() = when {
        fromMonths < 12 -> Icons.Outlined.ChildFriendly
        fromMonths.toAge() < 8 -> Icons.Outlined.Face3
        fromMonths.toAge() < 14 -> Icons.Outlined.Face2
        else -> Icons.Outlined.Face6
    }
