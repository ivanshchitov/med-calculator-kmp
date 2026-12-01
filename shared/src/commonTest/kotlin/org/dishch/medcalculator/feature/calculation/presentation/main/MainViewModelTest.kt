package org.dishch.medcalculator.feature.calculation.presentation.main

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.dishch.medcalculator.core.data.InitializationState
import org.dishch.medcalculator.core.domain.preferences.PreferencesRepository
import org.dishch.medcalculator.core.model.AgeUnit
import org.dishch.medcalculator.core.model.DosageRegimen
import org.dishch.medcalculator.core.model.DosageUnit
import org.dishch.medcalculator.core.model.Medication
import org.dishch.medcalculator.core.model.Route
import org.dishch.medcalculator.feature.calculation.domain.usecase.CalculateAndSaveUseCase
import org.dishch.medcalculator.feature.calculation.domain.usecase.CalculationUseCase
import org.dishch.medcalculator.feature.calculation.domain.usecase.SaveStateUseCase
import org.dishch.medcalculator.feature.calculation.domain.usecase.ValidateInputUseCase
import org.dishch.medcalculator.feature.calculation.domain.usecase.ValidationErrorCode
import org.dishch.medcalculator.feature.medications.domain.repository.MedicationRepository
import org.dishch.medcalculator.feature.medications.domain.usecase.GetDosageRegimensUseCase
import org.dishch.medcalculator.feature.medications.domain.usecase.GetMedicationByIdUseCase
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    private val mainDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(mainDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun calculationStaysDisabledUntilMedicationAndRegimensLoad() = viewModelTest {
        val viewModel = createViewModel(
            medications = FakeMedicationRepository(medication = null, regimens = emptyList())
        )

        assertFalse(viewModel.isCalculationEnabled.value)
        assertFalse(viewModel.uiState.value.isCalculationEnabled)
    }

    @Test
    fun calculationBecomesEnabledAfterDataLoads() = viewModelTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals(TEST_MEDICATION, viewModel.uiState.value.selectedMedication)
        assertEquals(listOf(TEST_REGIMEN), viewModel.uiState.value.dosageRegimens)
        assertTrue(viewModel.isCalculationEnabled.first { it })
    }

    @Test
    fun invalidInputDisablesCalculationAndReportsFormatErrors() = viewModelTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onWeightChanged("")
        viewModel.onAgeChanged("")

        assertEquals(ValidationErrorCode.InvalidWeightFormat, viewModel.uiState.value.weightValidationError?.code)
        assertEquals(ValidationErrorCode.InvalidAgeFormat, viewModel.uiState.value.ageValidationError?.code)
        assertFalse(viewModel.uiState.value.isCalculationEnabled)
    }

    @Test
    fun calculationSavesCurrentInput() = viewModelTest {
        val preferences = FakePreferencesRepository()
        val viewModel = createViewModel(preferences = preferences)
        advanceUntilIdle()

        val result = viewModel.calculate()

        assertNotNull(result)
        assertEquals(
            SavedState(12.5, 3, AgeUnit.YEARS, "adrenalin"),
            preferences.saved
        )
    }

    @Test
    fun initializationFailureIsExposedToTheMainScreen() = viewModelTest {
        val initializationState = InitializationState()
        val viewModel = createViewModel(initializationState = initializationState)
        advanceUntilIdle()

        initializationState.markFailed()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.initializationError)
        assertFalse(viewModel.uiState.value.isCalculationEnabled)
    }

    private fun createViewModel(
        preferences: FakePreferencesRepository = FakePreferencesRepository(),
        medications: FakeMedicationRepository = FakeMedicationRepository(),
        initializationState: InitializationState = InitializationState()
    ) = MainViewModel(
        preferencesRepository = preferences,
        calculateAndSaveUseCase = CalculateAndSaveUseCase(
            CalculationUseCase(),
            SaveStateUseCase(preferences)
        ),
        validateInputUseCase = ValidateInputUseCase(),
        getMedicationByIdUseCase = GetMedicationByIdUseCase(medications),
        getDosageRegimensUseCase = GetDosageRegimensUseCase(medications),
        initializationState = initializationState
    )

    private fun viewModelTest(block: suspend TestScope.() -> Unit) =
        runTest(mainDispatcher) { block() }
}

private data class SavedState(
    val weight: Double,
    val age: Int,
    val ageUnit: AgeUnit,
    val medicationId: String
)

private class FakePreferencesRepository : PreferencesRepository {

    private val weightFlow = MutableStateFlow(12.5)
    private val ageFlow = MutableStateFlow(3)
    private val ageUnitFlow = MutableStateFlow(AgeUnit.YEARS)
    private val medicationIdFlow = MutableStateFlow("adrenalin")

    var saved: SavedState? = null

    override val weight: Flow<Double> = weightFlow
    override val age: Flow<Int> = ageFlow
    override val ageUnit: Flow<AgeUnit> = ageUnitFlow
    override val medicationId: Flow<String> = medicationIdFlow

    override suspend fun update(weight: Double, age: Int, ageUnit: AgeUnit, medId: String) {
        saved = SavedState(weight, age, ageUnit, medId)
    }
}

private class FakeMedicationRepository(
    medication: Medication? = TEST_MEDICATION,
    regimens: List<DosageRegimen> = listOf(TEST_REGIMEN)
) : MedicationRepository {

    private val medicationFlow = MutableStateFlow(medication)
    private val regimensFlow = MutableStateFlow(regimens)

    override fun getAllMedications(): Flow<List<Medication>> =
        flowOf(listOfNotNull(medicationFlow.value))

    override fun getRegimensByMedicationId(medicationId: String): Flow<List<DosageRegimen>> =
        regimensFlow

    override fun getMedicationById(medicationId: String): Flow<Medication?> = medicationFlow
}

private val TEST_MEDICATION = Medication(
    id = "adrenalin",
    name = "Adrenalinum",
    dosage = 1.0,
    maxSingleDose = 1.0,
    ageLimit = 0
)

private val TEST_REGIMEN = DosageRegimen(
    id = 1,
    fromMonths = 0,
    toMonths = 216,
    fromKg = null,
    toKg = null,
    minDose = 0.01,
    maxDose = 0.01,
    maxDoseMg = null,
    route = Route.IV,
    dosageUnit = DosageUnit.MG_PER_KG,
    medicationId = "adrenalin"
)
