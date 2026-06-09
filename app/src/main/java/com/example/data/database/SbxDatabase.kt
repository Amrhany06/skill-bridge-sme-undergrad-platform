package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        TaskEntity::class,
        ApplicationEntity::class,
        MessageEntity::class,
        PortfolioProjectEntity::class,
        InterviewEntity::class,
        LearningTrackEntity::class,
        ReviewEntity::class,
        AchievementEntity::class,
        ResumeEntity::class,
        AdminReportEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class SbxDatabase : RoomDatabase() {
    abstract fun sbxDao(): SbxDao

    companion object {
        @Volatile
        private var INSTANCE: SbxDatabase? = null

        fun getDatabase(context: Context): SbxDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SbxDatabase::class.java,
                    "sbx_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
