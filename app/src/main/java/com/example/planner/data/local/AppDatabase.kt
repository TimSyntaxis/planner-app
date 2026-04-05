package com.example.planner.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.planner.data.local.dao.TaskDao
import com.example.planner.data.local.entity.TaskEntity

@Database(
    entities = [TaskEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
}