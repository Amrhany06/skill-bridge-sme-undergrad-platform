package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SbxDao {
    // --- Users ---
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<UserEntity>>

    // --- Tasks ---
    @Query("SELECT * FROM tasks ORDER BY timestamp DESC")
    fun getAllTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    fun getTaskById(id: Int): Flow<TaskEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTaskById(id: Int)

    // --- Applications ---
    @Query("SELECT * FROM applications ORDER BY id DESC")
    fun getAllApplications(): Flow<List<ApplicationEntity>>

    @Query("SELECT * FROM applications WHERE studentEmail = :email ORDER BY id DESC")
    fun getApplicationsForStudent(email: String): Flow<List<ApplicationEntity>>

    @Query("SELECT * FROM applications WHERE taskId = :taskId ORDER BY id DESC")
    fun getApplicationsForTask(taskId: Int): Flow<List<ApplicationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApplication(application: ApplicationEntity)

    @Query("UPDATE applications SET status = :status WHERE id = :id")
    suspend fun updateApplicationStatus(id: Int, status: String)

    // --- Messages ---
    @Query("SELECT * FROM messages WHERE channelId = :channelId ORDER BY timestamp ASC")
    fun getMessagesForChannel(channelId: String): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    // --- Portfolio Projects ---
    @Query("SELECT * FROM portfolio_projects WHERE studentEmail = :email")
    fun getPortfolioProjectsForStudent(email: String): Flow<List<PortfolioProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPortfolioProject(project: PortfolioProjectEntity)

    @Query("DELETE FROM portfolio_projects WHERE id = :id")
    suspend fun deletePortfolioProject(id: Int)

    // --- Interviews ---
    @Query("SELECT * FROM interviews WHERE studentEmail = :email ORDER BY id DESC")
    fun getInterviewsForStudent(email: String): Flow<List<InterviewEntity>>

    @Query("SELECT * FROM interviews ORDER BY id DESC")
    fun getAllInterviews(): Flow<List<InterviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInterview(interview: InterviewEntity)

    @Query("UPDATE interviews SET status = :status WHERE id = :id")
    suspend fun updateInterviewStatus(id: Int, status: String)

    // --- Learning Tracks ---
    @Query("SELECT * FROM learning_tracks WHERE studentEmail = :email")
    fun getLearningTracksForStudent(email: String): Flow<List<LearningTrackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLearningTrack(track: LearningTrackEntity)

    // --- Reviews ---
    @Query("SELECT * FROM reviews WHERE targetEmail = :targetEmail ORDER BY timestamp DESC")
    fun getReviewsForUser(targetEmail: String): Flow<List<ReviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: ReviewEntity)

    // --- Achievements ---
    @Query("SELECT * FROM achievements WHERE studentEmail = :email ORDER BY id DESC")
    fun getAchievementsForStudent(email: String): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievement(achievement: AchievementEntity)

    // --- Resumes ---
    @Query("SELECT * FROM resumes WHERE studentEmail = :email LIMIT 1")
    fun getResumeForStudent(email: String): Flow<ResumeEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResume(resume: ResumeEntity)

    // --- Admin Reports ---
    @Query("SELECT * FROM admin_reports ORDER BY timestamp DESC")
    fun getAllAdminReports(): Flow<List<AdminReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdminReport(report: AdminReportEntity)
}
