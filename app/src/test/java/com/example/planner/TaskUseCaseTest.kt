package com.example.planner

import com.example.planner.domain.model.Task
import com.example.planner.domain.repository.TaskRepository
import com.example.planner.domain.usecase.CreateTaskUseCase
import com.example.planner.domain.usecase.GetTasksByDayUseCase
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.mockito.kotlin.verify

class TaskUseCaseTest {

    private lateinit var repository: TaskRepository
    private lateinit var getTasksByDayUseCase: GetTasksByDayUseCase
    private lateinit var createTaskUseCase: CreateTaskUseCase

    @Before
    fun setUp() {
        repository = mock()
        getTasksByDayUseCase = GetTasksByDayUseCase(repository)
        createTaskUseCase = CreateTaskUseCase(repository)
    }

    @Test
    fun getTasksByDay_returns_tasks_for_selected_day() = runTest {
        // Arrange
        val dayStart = 1_700_000_000_000L
        val dayEnd = 1_700_086_399_999L
        val expectedTasks = listOf(
            Task(
                id = 1L,
                dateStart = 1_700_010_000_000L,
                dateFinish = 1_700_013_600_000L,
                name = "Встреча",
                description = "Обсуждение проекта"
            ),
            Task(
                id = 2L,
                dateStart = 1_700_050_000_000L,
                dateFinish = 1_700_053_600_000L,
                name = "Обед",
                description = ""
            )
        )
        whenever(repository.getTasksByDay(dayStart, dayEnd)).thenReturn(flowOf(expectedTasks))

        // Act
        val result = getTasksByDayUseCase(dayStart, dayEnd).first()

        // Assert
        assertEquals(2, result.size)
        assertEquals("Встреча", result[0].name)
        assertEquals("Обед", result[1].name)
    }

    @Test
    fun createTask_saves_task_and_returns_generated_id() = runTest {
        // Arrange
        val task = Task(
            id = 0L,
            dateStart = 1_700_010_000_000L,
            dateFinish = 1_700_013_600_000L,
            name = "Новое дело",
            description = "Описание"
        )
        val expectedId = 42L
        whenever(repository.insertTask(task)).thenReturn(expectedId)

        // Act
        val resultId = createTaskUseCase(task)

        // Assert
        assertEquals(expectedId, resultId)
        verify(repository).insertTask(task)
    }
}