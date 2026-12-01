package org.dishch.medcalculator.feature.medications.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.dishch.medcalculator.feature.medications.domain.model.DosageRegimen
import org.dishch.medcalculator.feature.medications.domain.model.Medication
import org.dishch.medcalculator.feature.medications.domain.usecase.GetDosageRegimensUseCase
import org.dishch.medcalculator.feature.medications.domain.usecase.GetMedicationsUseCase

data class ChooseMedicationUiState(
    val searchQuery: String = "",
    val filteredMedications: List<Medication> = emptyList(),
    val selectedMedication: Medication? = null,
    val regimens: List<DosageRegimen> = emptyList(),
    val showInfo: Boolean = false
)

class ChooseMedicationViewModel(
    private val getMedicationsUseCase: GetMedicationsUseCase,
    private val getDosageRegimensUseCase: GetDosageRegimensUseCase
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedMedication = MutableStateFlow<Medication?>(null)
    private val regimens = MutableStateFlow<List<DosageRegimen>>(emptyList())
    private val showInfo = MutableStateFlow(false)

    val uiState: StateFlow<ChooseMedicationUiState> = combine(
        getMedicationsUseCase().flowOn(Dispatchers.Default),
        searchQuery,
        selectedMedication,
        regimens,
        showInfo
    ) { medications, query, selected, currentRegimens, infoVisible ->
        ChooseMedicationUiState(
            searchQuery = query,
            filteredMedications = medications.filter { it.name.startsWith(query, ignoreCase = true) },
            selectedMedication = selected,
            regimens = currentRegimens,
            showInfo = infoVisible
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ChooseMedicationUiState())

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onInfoClick(medication: Medication) {
        viewModelScope.launch {
            selectedMedication.value = medication
            regimens.value = getDosageRegimensUseCase(medication.id).first()
            showInfo.value = true
        }
    }

    fun onDismissInfo() {
        showInfo.value = false
        selectedMedication.value = null
        regimens.value = emptyList()
    }
}
