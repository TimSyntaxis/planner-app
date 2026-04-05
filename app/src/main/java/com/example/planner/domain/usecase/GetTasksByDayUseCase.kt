package com.example.planner.domain.usecase

import com.example.planner.domain.model.Task
import com.example.planner.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTasksByDayUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    operator fun invoke(dayStart: Long, dayEnd: Long): Flow<List<Task>> =
        repository.getTasksByDay(dayStart, dayEnd)
}