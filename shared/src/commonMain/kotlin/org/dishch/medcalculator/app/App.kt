package org.dishch.medcalculator.app

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import org.dishch.medcalculator.core.ui.theme.MedCalculatorAppTheme

@Composable
@Preview
fun App() {
    MedCalculatorAppTheme {
        AppNavigation()
    }
}
