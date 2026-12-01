package org.dishch.medcalculator.feature.calculation.presentation.main.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import medcalculator.shared.generated.resources.Res
import medcalculator.shared.generated.resources.chosen_medication
import org.dishch.medcalculator.core.ui.components.AppCard
import org.dishch.medcalculator.core.ui.theme.AppColors
import org.dishch.medcalculator.core.ui.theme.MedCalculatorAppTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun MedicationCard(
    medicationName: String,
    medicationDose: String,
    onClick: () -> Unit = {}
) {
    AppCard(
        title = stringResource(Res.string.chosen_medication),
        icon = Icons.Outlined.Medication,
        verticalAlignment = Alignment.CenterVertically,
        trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        onClick = onClick
    ) {
        Text(
            text = medicationName,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        )

        Text(
            text = medicationDose,
            style = MaterialTheme.typography.bodyMedium,
            color = AppColors.TextSecondary
        )
    }
}

@Composable
@Preview
fun MedicationCardPreview() {
    MedCalculatorAppTheme {
        MedicationCard("Paracetamol", "120 mg/ml")
    }
}
