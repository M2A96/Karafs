package ir.miare.androidcodechallenge.feature.favourite.impl.ui


import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.squareup.anvil.annotations.ContributesMultibinding
import ir.miare.androidcodechallenge.core.di.common.CompositeErrorMapper
import ir.miare.androidcodechallenge.core.di.scope.MainScreenScope
import ir.miare.androidcodechallenge.core.di.viewmodel.ViewModelKey
import ir.miare.androidcodechallenge.core.tooling.extension.coroutines.eventsFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import android.util.Log
import androidx.annotation.RequiresApi
import ir.miare.androidcodechallenge.feature.favourite.impl.domain.model.FoodLog
import ir.miare.androidcodechallenge.feature.favourite.impl.domain.usecase.AddFoodLogUseCase
import ir.miare.androidcodechallenge.feature.favourite.impl.domain.usecase.DeleteFoodLogUseCase
import ir.miare.androidcodechallenge.feature.favourite.impl.domain.usecase.GetTodayFoodLogsUseCase
import ir.miare.androidcodechallenge.feature.favourite.impl.domain.usecase.UpdateFoodLogUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onEach
import java.time.LocalDate

/**
 * ViewModel for Today Screen
 * Manages food logs for the current day with undo functionality
 */
@ContributesMultibinding(
    scope = MainScreenScope::class,
    boundType = ViewModel::class
)
@RequiresApi(Build.VERSION_CODES.O)
@ViewModelKey(TodayViewModel::class)
class TodayViewModel @Inject constructor(
    private val getTodayFoodLogsUseCase: GetTodayFoodLogsUseCase,
    private val addFoodLogUseCase: AddFoodLogUseCase,
    private val deleteFoodLogUseCase: DeleteFoodLogUseCase,
    private val updateFoodLogUseCase: UpdateFoodLogUseCase,
    private val errorMapper: CompositeErrorMapper,
) : ViewModel() {

    private val _events = viewModelScope.eventsFlow<TodayUiEvent>()
    val events: Flow<TodayUiEvent> = _events

    // Undo state
    private var pendingDeletedLog: FoodLog? = null
    private var undoJob: Job? = null

    // BottomSheet state
    private val _showBottomSheet = MutableStateFlow(false)
    val showBottomSheet: StateFlow<Boolean> = _showBottomSheet

    private val _editingLog = MutableStateFlow<FoodLogUiModel?>(null)
    val editingLog: StateFlow<FoodLogUiModel?> = _editingLog

    val uiState: StateFlow<TodayUiState>

    init {
        uiState = getTodayFoodLogsFlow()
            .map { result ->
                result.fold(
                    onSuccess = { logs ->
                        val uiModels = logs.map { it.toUiModel() }
                        val totalCalories = logs.sumOf { it.amount * 10 }
                        TodayUiState.Success(
                            foodLogs = uiModels,
                            totalCalories = totalCalories
                        )
                    },
                    onFailure = { throwable ->
                        handleError(throwable)
                        TodayUiState.Success(
                            foodLogs = emptyList(),
                            totalCalories = 0
                        )
                    }
                )
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                TodayUiState.Loading
            )
    }

    private fun getTodayFoodLogsFlow() = flow {
        emitAll(getTodayFoodLogsUseCase())
    }

    private fun FoodLog.toUiModel(): FoodLogUiModel {
        return FoodLogUiModel(
            id = id,
            foodTitle = foodTitle,
            unit = unit,
            amount = amount,
            calories = amount * 10, // calories = amount × 10
            createdAt = createdAt,
            epochDay = epochDay
        )
    }

    fun onAddClick() {
        Log.d(TAG, "Add button clicked")
        _editingLog.value = null
        _showBottomSheet.value = true
    }

    fun onDismissBottomSheet() {
        Log.d(TAG, "BottomSheet dismissed")
        _showBottomSheet.value = false
        _editingLog.value = null
    }
    fun onSaveFoodLog(foodTitle: String, unit: String, amount: Int) {
        Log.d(TAG, "Save food log: $foodTitle, $unit, $amount")
        viewModelScope.launch {
            val editingLogValue = _editingLog.value

            val result = if (editingLogValue != null) {
                // Update existing log
                Log.d(TAG, "Updating existing log: ${editingLogValue.id}")
                updateFoodLogUseCase(
                    foodLog = FoodLog(
                        id = editingLogValue.id,
                        foodTitle = foodTitle,
                        unit = unit,
                        amount = amount,
                        epochDay = editingLogValue.epochDay,
                        createdAt = editingLogValue.createdAt
                    ),
                )
            } else {
                // Add new log
                Log.d(TAG, "Adding new log")
                addFoodLogUseCase(
                    id = "",
                    foodTitle = foodTitle,
                    unit = unit,
                    amount = amount
                )
            }

            result
                .onSuccess {
                    Log.d(TAG, "Food log saved successfully")
                    _showBottomSheet.value = false
                    _editingLog.value = null
                    _events.emit(
                        TodayUiEvent.ShowSnackbar(
                            if (editingLogValue != null) "Updated $foodTitle"
                            else "Added $foodTitle"
                        )
                    )
                }
                .onFailure { throwable ->
                    Log.e(TAG, "Error saving food log", throwable)
                    handleError(throwable)
                }
        }
    }

    fun onEditClick(logId: String) {
        Log.d(TAG, "Edit clicked for log: $logId")
        viewModelScope.launch {
            val currentState = uiState.value
            if (currentState is TodayUiState.Success) {
                val logToEdit = currentState.foodLogs.find { it.id == logId }
                _editingLog.value = logToEdit
                _showBottomSheet.value = true
            }
        }
    }

    fun onDeleteClick(logId: String) {
        Log.d(TAG, "Delete clicked for log: $logId")

        // Cancel any pending undo operation
        undoJob?.cancel()

        viewModelScope.launch {
            // Find the log to delete
            val currentState = uiState.value
            if (currentState is TodayUiState.Success) {
                val logToDelete = currentState.foodLogs.find { it.id == logId }

                if (logToDelete != null) {
                    // Store for potential undo
                    pendingDeletedLog = FoodLog(
                        id = logToDelete.id,
                        epochDay = getTodayEpochDay(),
                        foodTitle = logToDelete.foodTitle,
                        unit = logToDelete.unit,
                        amount = logToDelete.amount,
                        createdAt = logToDelete.createdAt
                    )

                    // Show undo snackbar immediately
                    _events.emit(
                        TodayUiEvent.ShowUndoSnackbar(
                            message = "Deleted ${logToDelete.foodTitle}"
                        )
                    )

                    // Schedule actual deletion after 3-5 seconds
                    undoJob = launch {
                        delay(4000) // 4 seconds undo window

                        // Perform actual deletion if not undone
                        pendingDeletedLog?.let { log ->
                            deleteFoodLogUseCase(log.id)
                                .onSuccess {
                                    Log.d(TAG, "Food log deleted permanently: ${log.id}")
                                    pendingDeletedLog = null
                                }
                                .onFailure { throwable ->
                                    Log.e(TAG, "Error deleting food log", throwable)
                                    handleError(throwable)
                                    pendingDeletedLog = null
                                }
                        }
                    }

                    // Optimistic delete from UI
                    deleteFoodLogUseCase(logId)
                        .onFailure { throwable ->
                            Log.e(TAG, "Error in optimistic delete", throwable)
                            // Note: The UI will still show as deleted, actual deletion happens after undo window
                        }
                }
            }
        }
    }

    fun onUndoDelete() {
        Log.d(TAG, "Undo delete clicked")

        // Cancel scheduled deletion
        undoJob?.cancel()

        viewModelScope.launch {
            pendingDeletedLog?.let { log ->
                // Restore the log
                addFoodLogUseCase(
                    foodTitle = log.foodTitle,
                    unit = log.unit,
                    amount = log.amount,
                    id = ""
                )
                    .onSuccess {
                        Log.d(TAG, "Food log restored: ${log.foodTitle}")
                        _events.emit(TodayUiEvent.ShowSnackbar("Restored ${log.foodTitle}"))
                        pendingDeletedLog = null
                    }
                    .onFailure { throwable ->
                        Log.e(TAG, "Error restoring food log", throwable)
                        handleError(throwable)
                        pendingDeletedLog = null
                    }
            }
        }
    }

    private fun getTodayEpochDay(): Long {
        // This should use the timezone from requirements (Asia/Tehran)
        // For now using system default
        return LocalDate.now().toEpochDay()
    }

    private fun handleError(throwable: Throwable) {
        viewModelScope.launch {
            _events.emit(TodayUiEvent.ShowSnackbar(errorMapper.getErrorMessage(throwable)))
        }
    }

    companion object {
        private const val TAG = "TodayViewModel"
    }
}