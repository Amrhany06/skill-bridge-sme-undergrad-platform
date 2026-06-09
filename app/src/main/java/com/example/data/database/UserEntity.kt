package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val email: String,
    val userType: String, // "STUDENT" or "COMPANY"
    val name: String,
    val bio: String,
    val skills: String = "", // comma-separated for students
    val portfolioLinks: String = "", // comma-separated
    val companyIndustry: String = "", // for companies
    val avatarUrl: String = "", // local generated placeholder ID
    // Brand new premium features
    val level: Int = 1, // 1 to 5 (Level 1: Explorer, Level 2: Contributor, Level 3: Builder, Level 4: Innovator, Level 5: Expert)
    val xp: Int = 100, // XP count
    val employabilityScore: Int = 580, // e.g. 300 to 1000
    val verifiedBadges: String = "", // e.g. "Flutter, React, AI, Cybersecurity"
    val cvFilename: String = "", // Mock CV document name
    val githubUrl: String = "",
    val linkedinUrl: String = "",
    val earnWhileLearningMode: Boolean = false, // prioritize lower-barrier entry tasks
    val teamName: String = "", // team profile matching state
    val companyTrustScore: Float = 4.8f, // 0 to 5
    val responseRateSec: String = "98%", // response time rating
    val isVerifiedCompany: Boolean = true // verified company status check
)
