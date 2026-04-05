package com.example.planner.data.repository

import com.example.planner.data.local.dao.TaskDao
import com.example.planner.domain.model.Task
import com.example.planner.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TaskRepositoryImpl @Inject constructor(
    private val taskDao: TaskDao
) : TaskRepository {

    override fun getTasksByDay(dayStart: Long, dayEnd: Long): Flow<List<Task>> =
        taskDao.getTasksByDay(dayStart, dayEnd).map { entities ->
            entities.map { it.toDomain() }
        }

    override suspend fun getTaskById(id: Long): Task? =
        taskDao.getTaskById(id)?.toDomain()

    override suspend fun insertTask(task: Task): Long =
        taskDao.insertTask(task.toEntity())

    override fun getAllTasks(): Flow<List<Task>> =
        taskDao.getAllTasks().map { entities ->
            entities.map { it.toDomain() }
        }
}