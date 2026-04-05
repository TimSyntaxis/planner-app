package com.example.planner.presentation.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planner.domain.model.Task
import com.example.planner.domain.usecase.CreateTaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CreateTaskUiState(
    val name: String = "",
    val description: String = "",
    val dateStart: Long = System.currentTimeMillis(),
    val dateFinish: Long = System.currentTimeMillis() + 3600000L,
    val isSaved: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class CreateTaskViewModel @Inject constructor(
    private val createTaskUseCase: CreateTaskUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateTaskUiState())
    val uiState: StateFlow<CreateTaskUiState> = _uiState.asStateFlow()

    fun onNameChanged(name: String) {
        _uiState.update { it.copy(name = name) }
    }

    fun onDescriptionChanged(description: String) {
        _uiState.update { it.copy(description = description) }
    }

    fun onDateStartChanged(timestamp: Long) {
        _uiState.update { it.copy(dateStart = timestamp) }
    }

    fun onDateFinishChanged(timestamp: Long) {
        _uiState.update { it.copy(dateFinish = timestamp) }
    }

    fun saveTask() {
        val state = _uiState.value
        if (state.name.isBlank()) {
            _uiState.update { it.copy(error = "Название не может быть пустым") }
            return
        }
        if (state.dateFinish <= state.dateStart) {
            _uiState.update { it.copy(error = "Время окончания должно быть позже начала") }
            return
        }
        viewModelScope.launch {
            try {
                createTaskUseCase(
                    Task(
                        dateStart = state.dateStart,
                        dateFinish = state.dateFinish,
                        name = state.name,
                        description = state.description
                    )
                )
                _uiState.update { it.copy(isSaved = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }
}