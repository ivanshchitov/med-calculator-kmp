package org.dishch.medcalculator.core.ui.format

import org.dishch.medcalculator.core.model.Medication
import org.dishch.medcalculator.core.format.formatAsDecimal

val Medication.formattedDosage: String
    get() = dosage.formatAsDecimal(3)

val Medication.formattedMaxSingleDose: String
    get() = maxSingleDose?.formatAsDecimal(3) ?: ""
