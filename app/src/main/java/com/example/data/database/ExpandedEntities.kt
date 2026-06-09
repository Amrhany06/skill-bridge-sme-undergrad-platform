package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "portfolio_projects")
data class PortfolioProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentEmail: String,
    val title: String,
    val description: String,
    val skillsUsed: String, // comma-separated
    val githubUrl: String = "",
    val liveUrl: String = "",
    val rating: Float = 0f, // rated by company
    val feedback: String = ""
)

@Entity(tableName = "interviews")
data class InterviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val applicationId: Int,
    val taskId: Int,
    val studentEmail: String,
    val studentName: String,
    val companyName: String,
    val scheduledTime: String, // format e.g. "June 15, 2026 at 2:00 PM"
    val notes: String = "",
    val status: String = "SCHEDULED" // "SCHEDULED", "COMPLETED", "REJECTED"
)

@Entity(tableName = "learning_tracks")
data class LearningTrackEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val trackName: String, // "AI Engineer", "Cybersecurity Specialist", "Mobile Developer", "Frontend Developer", "Backend Developer", "Data Scientist"
    val description: String,
    val totalModules: Int,
    val currentModule: Int = 0,
    val studentEmail: String,
    val isCompleted: Boolean = false
)

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val reviewerEmail: String,
    val reviewerName: String,
    val targetEmail: String,
    val rating: Float, // 1.0f to 5.0f
    val feedback: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentEmail: String,
    val title: String,
    val description: String,
    val icon: String, // resource/name description
    val grantedDate: String
)

@Entity(tableName = "resumes")
data class ResumeEntity(
    @PrimaryKey val studentEmail: String,
    val education: String = "",
    val experience: String = "",
    val skills: String = "",
    val projects: String = "",
    val certifications: String = "",
    val aiSuggestions: String = ""
)

@Entity(tableName = "admin_reports")
data class AdminReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val reporterEmail: String,
    val reportedUserEmail: String,
    val reason: String,
    val comment: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "PENDING" // "PENDING", "RESOLVED", "DISMISSED"
)
