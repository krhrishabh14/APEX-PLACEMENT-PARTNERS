package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CareerDao {
    // --- User Stats Queries ---
    @Query("SELECT * FROM user_stats WHERE id = 1 LIMIT 1")
    fun getUserStatsFlow(): Flow<UserStats?>

    @Query("SELECT * FROM user_stats WHERE id = 1 LIMIT 1")
    suspend fun getUserStats(): UserStats?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserStats(stats: UserStats)

    @Update
    suspend fun updateUserStats(stats: UserStats)

    // --- Completed Steps Queries ---
    @Query("SELECT * FROM completed_steps")
    fun getCompletedStepsFlow(): Flow<List<CompletedStep>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markStepCompleted(step: CompletedStep)

    @Query("DELETE FROM completed_steps WHERE stepId = :stepId")
    suspend fun removeCompletedStep(stepId: String)

    // --- Bookmarked Jobs Queries ---
    @Query("SELECT * FROM bookmarked_jobs ORDER BY jobId DESC")
    fun getBookmarkedJobsFlow(): Flow<List<BookmarkedJob>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun bookmarkJob(job: BookmarkedJob)

    @Query("DELETE FROM bookmarked_jobs WHERE jobId = :jobId")
    suspend fun deleteBookmarkedJob(jobId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarked_jobs WHERE jobId = :jobId)")
    fun isJobBookmarkedFlow(jobId: String): Flow<Boolean>

    // --- Saved Feedback Queries ---
    @Query("SELECT * FROM saved_feedback ORDER BY timestamp DESC")
    fun getSavedFeedbackFlow(): Flow<List<SavedFeedback>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveFeedback(feedback: SavedFeedback)

    @Query("DELETE FROM saved_feedback WHERE id = :id")
    suspend fun deleteFeedback(id: Int)

    // --- Job Alert Notifications Queries ---
    @Query("SELECT * FROM job_alert_notifications ORDER BY timestamp DESC")
    fun getJobAlertNotificationsFlow(): Flow<List<JobAlertNotification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJobAlertNotification(notification: JobAlertNotification): Long

    @Query("UPDATE job_alert_notifications SET isRead = 1 WHERE id = :id")
    suspend fun markAlertRead(id: Int)

    @Query("DELETE FROM job_alert_notifications WHERE id = :id")
    suspend fun deleteJobAlertNotification(id: Int)

    @Query("DELETE FROM job_alert_notifications")
    suspend fun clearAllNotifications()
}
