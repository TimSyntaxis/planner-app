package com.example.planner.data.repository

import com.example.planner.data.local.entity.TaskEntity
import com.example.planner.domain.model.Task

fun TaskEntity.toDomain(): Task = Task(
    id = id,
    dateStart = dateStart,
    dateFinish = dateFinish,
    name = name,
    description = description
)

fun Task.toEntity(): TaskEntity = TaskEntity(
    id = id,
    dateStart = dateStart,
    dateFinish = dateFinish,
    name = name,
    description = description
)