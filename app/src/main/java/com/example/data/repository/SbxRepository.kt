package com.example.data.repository

import com.example.data.database.*
import kotlinx.coroutines.flow.Flow

class SbxRepository(private val dao: SbxDao) {

    suspend fun getUserByEmail(email: String): UserEntity? {
        return dao.getUserByEmail(email)
    }

    suspend fun insertUser(user: UserEntity) {
        dao.insertUser(user)
    }

    fun getAllUsers(): Flow<List<UserEntity>> {
        return dao.getAllUsers()
    }

    fun getAllTasks(): Flow<List<TaskEntity>> {
        return dao.getAllTasks()
    }

    fun getTaskById(id: Int): Flow<TaskEntity?> {
        return dao.getTaskById(id)
    }

    suspend fun insertTask(task: TaskEntity): Long {
        return dao.insertTask(task)
    }

    suspend fun deleteTaskById(id: Int) {
        dao.deleteTaskById(id)
    }

    fun getAllApplications(): Flow<List<ApplicationEntity>> {
        return dao.getAllApplications()
    }

    fun getApplicationsForStudent(email: String): Flow<List<ApplicationEntity>> {
        return dao.getApplicationsForStudent(email)
    }

    fun getApplicationsForTask(taskId: Int): Flow<List<ApplicationEntity>> {
        return dao.getApplicationsForTask(taskId)
    }

    suspend fun insertApplication(application: ApplicationEntity) {
        dao.insertApplication(application)
    }

    suspend fun updateApplicationStatus(id: Int, status: String) {
        dao.updateApplicationStatus(id, status)
    }

    fun getMessagesForChannel(channelId: String): Flow<List<MessageEntity>> {
        return dao.getMessagesForChannel(channelId)
    }

    suspend fun insertMessage(message: MessageEntity) {
        dao.insertMessage(message)
    }

    // --- Portfolio Projects ---
    fun getPortfolioProjectsForStudent(email: String): Flow<List<PortfolioProjectEntity>> {
        return dao.getPortfolioProjectsForStudent(email)
    }

    suspend fun insertPortfolioProject(project: PortfolioProjectEntity) {
        dao.insertPortfolioProject(project)
    }

    suspend fun deletePortfolioProject(id: Int) {
        dao.deletePortfolioProject(id)
    }

    // --- Interviews ---
    fun getInterviewsForStudent(email: String): Flow<List<InterviewEntity>> {
        return dao.getInterviewsForStudent(email)
    }

    fun getAllInterviews(): Flow<List<InterviewEntity>> {
        return dao.getAllInterviews()
    }

    suspend fun insertInterview(interview: InterviewEntity) {
        dao.insertInterview(interview)
    }

    suspend fun updateInterviewStatus(id: Int, status: String) {
        dao.updateInterviewStatus(id, status)
    }

    // --- Learning Tracks ---
    fun getLearningTracksForStudent(email: String): Flow<List<LearningTrackEntity>> {
        return dao.getLearningTracksForStudent(email)
    }

    suspend fun insertLearningTrack(track: LearningTrackEntity) {
        dao.insertLearningTrack(track)
    }

    // --- Reviews ---
    fun getReviewsForUser(targetEmail: String): Flow<List<ReviewEntity>> {
        return dao.getReviewsForUser(targetEmail)
    }

    suspend fun insertReview(review: ReviewEntity) {
        dao.insertReview(review)
    }

    // --- Achievements ---
    fun getAchievementsForStudent(email: String): Flow<List<AchievementEntity>> {
        return dao.getAchievementsForStudent(email)
    }

    suspend fun insertAchievement(achievement: AchievementEntity) {
        dao.insertAchievement(achievement)
    }

    // --- Resumes ---
    fun getResumeForStudent(email: String): Flow<ResumeEntity?> {
        return dao.getResumeForStudent(email)
    }

    suspend fun insertResume(resume: ResumeEntity) {
        dao.insertResume(resume)
    }

    // --- Admin Reports ---
    fun getAllAdminReports(): Flow<List<AdminReportEntity>> {
        return dao.getAllAdminReports()
    }

    suspend fun insertAdminReport(report: AdminReportEntity) {
        dao.insertAdminReport(report)
    }
}
