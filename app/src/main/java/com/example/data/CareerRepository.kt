package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class CareerRepository(private val careerDao: CareerDao) {

    val userStatsFlow: Flow<UserStats?> = careerDao.getUserStatsFlow()
    val completedStepsFlow: Flow<List<CompletedStep>> = careerDao.getCompletedStepsFlow()
    val bookmarkedJobsFlow: Flow<List<BookmarkedJob>> = careerDao.getBookmarkedJobsFlow()
    val savedFeedbackFlow: Flow<List<SavedFeedback>> = careerDao.getSavedFeedbackFlow()
    val jobAlertNotificationsFlow: Flow<List<JobAlertNotification>> = careerDao.getJobAlertNotificationsFlow()

    suspend fun getOrInitializeUserStats(): UserStats {
        val existing = careerDao.getUserStats()
        return if (existing == null) {
            val defaultStats = UserStats()
            careerDao.insertUserStats(defaultStats)
            defaultStats
        } else {
            existing
        }
    }

    suspend fun updateUserProfile(fullName: String, targetRole: String) {
        val stats = getOrInitializeUserStats()
        val updated = stats.copy(fullName = fullName, targetRole = targetRole)
        careerDao.insertUserStats(updated)
    }

    suspend fun incrementPoints(amount: Int) {
        val stats = getOrInitializeUserStats()
        var newPoints = stats.points + amount
        var newTier = stats.currentTier

        // Check tier progression (Tier 3 -> Tier 2 -> Tier 1)
        // Let's say:
        // Points 0 - 500: Tier 3 (Intermediate / Core Preparation)
        // Points 500 - 1000: Tier 2 (Advanced / Mid-Market Readiness)
        // Points >= 1000: Tier 1 (Elite FAANG / Big Tech Excellence)
        if (newPoints >= 1000 && stats.currentTier > 1) {
            newTier = 1
        } else if (newPoints >= 500 && stats.currentTier > 2) {
            newTier = 2
        }

        val updated = stats.copy(points = newPoints, currentTier = newTier)
        careerDao.insertUserStats(updated)
    }

    suspend fun decrementPoints(amount: Int) {
        val stats = getOrInitializeUserStats()
        var newPoints = (stats.points - amount).coerceAtLeast(0)
        var newTier = stats.currentTier

        if (newPoints < 500) {
            newTier = 3
        } else if (newPoints < 1000) {
            newTier = 2
        }

        val updated = stats.copy(points = newPoints, currentTier = newTier)
        careerDao.insertUserStats(updated)
    }

    suspend fun toggleStepCompleted(stepId: String, pointsAwarded: Int = 100) {
        val currentCompleted = completedStepsFlow.firstOrNull() ?: emptyList()
        val isCompleted = currentCompleted.any { it.stepId == stepId }

        if (isCompleted) {
            careerDao.removeCompletedStep(stepId)
            decrementPoints(pointsAwarded)
        } else {
            careerDao.markStepCompleted(CompletedStep(stepId))
            incrementPoints(pointsAwarded)
        }
    }

    suspend fun addJobBookmark(job: BookmarkedJob) {
        careerDao.bookmarkJob(job)
    }

    suspend fun removeJobBookmark(jobId: String) {
        careerDao.deleteBookmarkedJob(jobId)
    }

    suspend fun saveAiFeedback(resumeSummary: String, targetRole: String, feedbackText: String) {
        careerDao.saveFeedback(
            SavedFeedback(
                resumeSummary = resumeSummary,
                targetRole = targetRole,
                feedbackText = feedbackText
            )
        )
    }

    suspend fun deleteAiFeedback(id: Int) {
        careerDao.deleteFeedback(id)
    }

    suspend fun insertJobAlertNotification(notification: JobAlertNotification): Long {
        return careerDao.insertJobAlertNotification(notification)
    }

    suspend fun markAlertRead(id: Int) {
        careerDao.markAlertRead(id)
    }

    suspend fun deleteJobAlertNotification(id: Int) {
        careerDao.deleteJobAlertNotification(id)
    }

    suspend fun clearAllNotifications() {
        careerDao.clearAllNotifications()
    }
}
