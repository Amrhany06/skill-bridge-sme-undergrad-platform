package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "applications")
data class ApplicationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val taskId: Int,
    val studentName: String,
    val studentEmail: String,
    val status: String, // "Pending", "Interviewing", "Accepted", "Declined"
    val appliedDate: String,
    val coverLetter: String = ""
)
