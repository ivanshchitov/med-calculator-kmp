package org.dishch.medcalculator.ui.helpers

import org.dishch.medcalculator.domain.model.Medication
import org.dishch.medcalculator.formatAsDecimal

val Medication.formattedDosage: String
    get() = dosage.formatAsDecimal(3)

val Medication.formattedMaxSingleDose: String
    get() = maxSingleDose?.formatAsDecimal(3) ?: ""
