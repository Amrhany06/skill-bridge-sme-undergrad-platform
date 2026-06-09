package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val channelId: String, // e.g. "general" or "dm_company_student"
    val senderName: String,
    val senderRole: String, // "STUDENT" or "COMPANY"
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val attachmentName: String? = null
)
