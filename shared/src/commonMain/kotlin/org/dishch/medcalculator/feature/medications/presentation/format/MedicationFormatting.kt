package org.dishch.medcalculator.feature.medications.presentation.format

import org.dishch.medcalculator.feature.medications.domain.model.Medication
import org.dishch.medcalculator.core.format.formatAsDecimal

val Medication.formattedDosage: String
    get() = dosage.formatAsDecimal(3)

val Medication.formattedMaxSingleDose: String
    get() = maxSingleDose?.formatAsDecimal(3) ?: ""
