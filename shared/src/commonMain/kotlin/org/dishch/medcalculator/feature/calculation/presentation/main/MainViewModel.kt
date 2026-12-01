package org.dishch.medcalculator.feature.calculation.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.dishch.medcalculator.core.model.AgeUnit
import org.dishch.medcalculator.feature.calculation.domain.usecase.CalculateAndSaveUseCase
import org.dishch.medcalculator.feature.medications.domain.usecase.GetDosageRegimensUseCase
import org.dishch.medcalculator.feature.calculation.domain.usecase.ValidateInputUseCase
import org.dishch.medcalculator.feature.calculation.domain.model.CalculationResults
import org.dishch.medcalculator.core.model.DosageRegimen
import org.dishch.medcalculator.core.model.Medication
import org.dishch.medcalculator.core.data.InitializationState
import org.dishch.medcalculator.core.domain.preferences.PreferencesRepository
import org.dishch.medcalculator.feature.medications.domain.usecase.GetMedicationByIdUseCase
import org.dishch.medcalculator.feature.calculation.domain.usecase.ValidationError
import org.dishch.medcalculator.feature.calculation.domain.usecase.ValidationErrorCode
import org.dishch.medcalculator.feature.calculation.domain.usecase.ValidationState
import org.dishch.medcalculator.core.model.isYears

data class MainUiState(
    val weight: String = "12.5",
    val age: String = "3",
    val ageUnit: AgeUnit = AgeUnit.YEARS,
    val selectedMedication: Medication? = null,
    val dosageRegimens: List<DosageRegimen> = emptyList(),
    val minMonths: Int = 1,
    val minWeight: Double? = 1.0,
    val disableMonths: Boolean = minMonths.isYears(),
    val ageValidationError: ValidationError? = null,
    val weightValidationError: ValidationError? = null,
    val isCalculationEnabled: Boolean = false,
    val initializationError: Boolean = false
)

class MainViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val calculateAndSaveUseCase: CalculateAndSaveUseCase,
    private val validateInputUseCase: ValidateInputUseCase,
    private val getMedicationByIdUseCase: GetMedicationByIdUseCase,
    private val getDosageRegimensUseCase: GetDosageRegimensUseCase,
    private val initializationState: InitializationState
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    val isCalculationEnabled: StateFlow<Boolean> = _uiState
        .map { it.isCalculationEnabled }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    init {
        viewModelScope.launch {
            initializationState.failed.collectLatest { failed ->
                setState { it.copy(initializationError = failed) }
            }
        }
        viewModelScope.launch {
            preferencesRepository.weight.collectLatest { weight ->
                setState { it.copy(weight = weight.toString()) }
            }
        }
        viewModelScope.launch {
            preferencesRepository.age.collectLatest { age ->
                setState { it.copy(age = age.toString()) }
            }
        }
        viewModelScope.launch {
            preferencesRepository.ageUnit.collectLatest { ageUnit ->
                setState { it.copy(ageUnit = ageUnit) }
            }
        }
        viewModelScope.launch {
            preferencesRepository.medicationId.collectLatest { id ->
                getMedicationByIdUseCase(id).collect { medication ->
                    setState { it.copy(selectedMedication = medication) }
                }
            }
        }

        viewModelScope.launch {
            _uiState
                .map { it.selectedMedication?.id }
                .distinctUntilChanged()
                .collectLatest { medicationId ->
                    if (medicationId == null) return@collectLatest
                    getDosageRegimensUseCase(medicationId).collect { regimens ->
                        val medication = _uiState.value.selectedMedication ?: return@collect
                        setState {
                            it.copy(
                                dosageRegimens = regimens,
                                minMonths = medication.ageLimit,
                                minWeight = regimens.mapNotNull { regimen -> regimen.fromKg }.minOrNull(),
                                disableMonths = medication.ageLimit.isYears()
                            )
                        }
                    }
                }
        }
    }

    private fun setState(transform: (MainUiState) -> MainUiState) {
        val next = transform(_uiState.value)
        // Do not validate against the default limits before the regimen data arrives.
        val validationState = if (next.dosageRegimens.isEmpty()) {
            ValidationState(isValid = true)
        } else {
            validateInputUseCase(
                weightString = next.weight,
                ageString = next.age,
                ageUnit = next.ageUnit,
                minMonths = next.minMonths,
                minWeight = next.minWeight
            )
        }
        _uiState.value = next.copy(
            ageUnit = if (next.disableMonths) AgeUnit.YEARS else next.ageUnit,
            ageValidationError = validationState.errors.firstOrNull {
                it.code is ValidationErrorCode.InvalidAgeFormat ||
                it.code is ValidationErrorCode.MonthsTooLow ||
                it.code is ValidationErrorCode.YearsTooLow
            },
            weightValidationError = validationState.errors.firstOrNull {
                it.code is ValidationErrorCode.InvalidWeightFormat ||
                it.code is ValidationErrorCode.WeightTooLow
            },
            isCalculationEnabled = validationState.isValid &&
                !next.initializationError &&
                next.selectedMedication != null &&
                next.dosageRegimens.isNotEmpty()
        )
    }

    suspend fun calculate(): CalculationResults? {
        val state = _uiState.value
        val weight = state.weight.toDoubleOrNull() ?: return null
        val age = state.age.toIntOrNull() ?: return null
        
        return calculateAndSaveUseCase(
            weight = weight,
            age = age,
            ageUnit = state.ageUnit,
            medication = state.selectedMedication,
            dosageRegimens = state.dosageRegimens
        )
    }

    fun onWeightChanged(newWeight: String) {
        setState { it.copy(weight = newWeight) }
    }

    fun onAgeChanged(newAge: String) {
        setState { it.copy(age = newAge) }
    }

    fun onAgeUnitChanged(newUnit: AgeUnit) {
        setState { it.copy(ageUnit = newUnit) }
    }

    fun onMedicationChanged(medication: Medication) {
        setState { it.copy(selectedMedication = medication) }
    }
}
