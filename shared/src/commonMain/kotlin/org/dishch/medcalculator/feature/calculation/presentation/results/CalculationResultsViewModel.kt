package org.dishch.medcalculator.feature.calculation.presentation.results

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.dishch.medcalculator.feature.medications.domain.model.Route

data class CalculationResultsUiState(
    val availableRoutes: List<Route> = emptyList(),
    val selectedRoute: Route? = null
)

class CalculationResultsViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalculationResultsUiState())
    val uiState: StateFlow<CalculationResultsUiState> = _uiState.asStateFlow()

    private var initialized = false

    fun initialize(routes: List<Route>) {
        if (initialized) return
        initialized = true

        val restored = savedStateHandle.get<String>(SELECTED_ROUTE_KEY)
            ?.let { name -> Route.entries.firstOrNull { it.name == name } }

        _uiState.value = CalculationResultsUiState(
            availableRoutes = routes,
            selectedRoute = restored?.takeIf { it in routes } ?: routes.firstOrNull()
        )
    }

    fun selectRoute(route: Route) {
        if (route !in _uiState.value.availableRoutes) return
        savedStateHandle[SELECTED_ROUTE_KEY] = route.name
        _uiState.update { it.copy(selectedRoute = route) }
    }

    private companion object {
        const val SELECTED_ROUTE_KEY = "selected_route"
    }
}
