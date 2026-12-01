package org.dishch.medcalculator.feature.medications.presentation.format

import medcalculator.shared.generated.resources.Res
import medcalculator.shared.generated.resources.route_im
import medcalculator.shared.generated.resources.route_iv
import medcalculator.shared.generated.resources.route_sc
import org.dishch.medcalculator.feature.medications.domain.model.Route
import org.jetbrains.compose.resources.StringResource

val Route.labelRes: StringResource
    get() = when (this) {
        Route.IV -> Res.string.route_iv
        Route.IM -> Res.string.route_im
        Route.SC -> Res.string.route_sc
    }
