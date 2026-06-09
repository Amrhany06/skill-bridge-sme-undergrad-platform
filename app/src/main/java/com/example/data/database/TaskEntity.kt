package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val companyName: String,
    val title: String,
    val description: String,
    val skills: String = "", // comma-separated
    val budget: String,
    val deadline: String,
    val category: String, // "Development", "Design", "Marketing", "Remote Ops" etc.
    val difficulty: String, // "Beginner", "Intermediate", "Advanced"
    val isRemote: Boolean,
    val isCompleted: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
