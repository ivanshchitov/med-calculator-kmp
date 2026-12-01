package org.dishch.medcalculator.feature.calculation.presentation.main.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import medcalculator.shared.generated.resources.*
import org.dishch.medcalculator.core.ui.components.AppCard
import org.dishch.medcalculator.core.ui.components.InputTextField
import org.dishch.medcalculator.core.ui.theme.MedCalculatorAppTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun WeightCard(
    weight: String,
    supportingText: String? = null,
    onWeightChanged: (String) -> Unit,
    imeAction: ImeAction = ImeAction.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val isError = supportingText != null

    AppCard(
        title = stringResource(Res.string.patient_weight),
        icon = vectorResource(Res.drawable.ic_weight)
    ) {
        InputTextField(
            value = weight,
            onValueChange = onWeightChanged,
            modifier = Modifier.fillMaxWidth(),
            suffix = stringResource(Res.string.kg),
            isError = isError,
            supportingText = if (isError) supportingText else "",
            keyboardType = KeyboardType.Decimal,
            imeAction = imeAction,
            keyboardActions = keyboardActions,
            maxIntegerDigits = 3,
            maxFractionDigits = 1
        )
    }
}

@Composable
@Preview
fun WeightCardPreview() {
    MedCalculatorAppTheme {
        WeightCard("12.5",
            onWeightChanged = {}
        )
    }
}
