package com.example.planner.presentation.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planner.domain.model.Task
import com.example.planner.domain.usecase.GetTasksByDayUseCase
import com.example.planner.utils.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class CalendarUiState(
    val selectedDayTimestamp: Long = DateUtils.getCurrentDayTimestamp(),
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val getTasksByDayUseCase: GetTasksByDayUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    init {
        loadTasksForSelectedDay()
    }

    fun onDaySelected(timestamp: Long) {
        _uiState.update { it.copy(selectedDayTimestamp = timestamp) }
        loadTasksForSelectedDay()
    }

    private fun loadTasksForSelectedDay() {
        val dayStart = DateUtils.getStartOfDay(_uiState.value.selectedDayTimestamp)
        val dayEnd = DateUtils.getEndOfDay(_uiState.value.selectedDayTimestamp)

        getTasksByDayUseCase(dayStart, dayEnd)
            .onEach { tasks ->
                _uiState.update { it.copy(tasks = tasks, isLoading = false) }
            }
            .catch { e ->
                _uiState.update { it.copy(error = e.message, isLoading = false) }
            }
            .launchIn(viewModelScope)
    }
}