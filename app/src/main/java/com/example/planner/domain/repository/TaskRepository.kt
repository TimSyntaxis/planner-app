package com.example.planner.domain.repository

import com.example.planner.domain.model.Task
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun getTasksByDay(dayStart: Long, dayEnd: Long): Flow<List<Task>>
    suspend fun getTaskById(id: Long): Task?
    suspend fun insertTask(task: Task): Long
    fun getAllTasks(): Flow<List<Task>>
}