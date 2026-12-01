package org.dishch.medcalculator.feature.medications.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import medcalculator.shared.generated.resources.Res
import medcalculator.shared.generated.resources.administration_routes
import medcalculator.shared.generated.resources.ic_syringe
import org.dishch.medcalculator.feature.medications.domain.model.Route
import org.dishch.medcalculator.core.ui.components.AppSegmentedButton
import org.dishch.medcalculator.core.ui.components.AppSegmentedButtonRow
import org.dishch.medcalculator.feature.medications.presentation.format.labelRes
import org.dishch.medcalculator.core.ui.theme.AppColors
import org.dishch.medcalculator.core.ui.theme.AppDimens
import org.dishch.medcalculator.core.ui.theme.MedCalculatorAppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteSelectionCard(
    textStyle: TextStyle = MaterialTheme.typography.bodyMedium,
    routes: List<Route>,
    selectedRoute: Route,
    isSubCard: Boolean = false,
    onRouteSelected: (Route) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(AppDimens.CornerMediumSmall),
        border = BorderStroke(if (isSubCard) AppDimens.SubCardBorderWidth else AppDimens.CardBorderWidth, AppColors.Border),
        color = AppColors.Surface,

    ) {
        Row(
            modifier = Modifier
                .padding(AppDimens.SpacingMediumSmall)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(AppDimens.ResultIconContainerSize),
                shape = RoundedCornerShape(AppDimens.CornerSmall),
                color = AppColors.InfoContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_syringe),
                        contentDescription = null,
                        tint = AppColors.Primary,
                        modifier = Modifier.size(AppDimens.IconSize)
                    )
                }
            }
            Spacer(modifier = Modifier.width(AppDimens.SpacingSmall))
            Text(
                text = stringResource(Res.string.administration_routes),
                style = textStyle,
                fontWeight = FontWeight.Bold,
                color = AppColors.Primary,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(AppDimens.SpacingSmall))

            // Segmented buttons
            AppSegmentedButtonRow(
                modifier = Modifier.wrapContentWidth(),
                space = AppDimens.CornerSmall
            ) {
                routes.forEach { route ->
                    AppSegmentedButton(
                        selected = selectedRoute == route,
                        onClick = { onRouteSelected(route) },
                        label = stringResource(route.labelRes),
                        modifier = Modifier.width(52.dp)
                    )
                }
            }
        }
    }
}

@Composable
@Preview
fun RouteSelectionCardPreview() {
    MedCalculatorAppTheme {
        RouteSelectionCard(
            routes = listOf(Route.IV, Route.IM, Route.SC),
            selectedRoute = Route.IV,
            isSubCard = true,
            onRouteSelected = {}
        )
    }
}