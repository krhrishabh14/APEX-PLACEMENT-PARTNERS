package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_stats")
data class UserStats(
    @PrimaryKey val id: Int = 1,
    val currentTier: Int = 3, // Starts at Tier 3, aims for Tier 1
    val points: Int = 350,
    val dailyStreak: Int = 4,
    val targetRole: String = "Software Engineer",
    val fullName: String = "Aspiring Tier 1 Engineer"
)

@Entity(tableName = "completed_steps")
data class CompletedStep(
    @PrimaryKey val stepId: String,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bookmarked_jobs")
data class BookmarkedJob(
    @PrimaryKey val jobId: String,
    val title: String,
    val company: String,
    val location: String,
    val atsScore: Int,
    val salary: String,
    val tags: String, // Comma-separated tags
    val isBookmarked: Boolean = true,
    val sector: String = "PVT", // "GOVT" or "PVT"
    val education: String = "DEGREE ( BACHELORS )" // "10TH", "ITI", "12TH", "DIPLOMA", "DEGREE ( BACHELORS )", "MASTERS", "POST GRADUATE"
)

@Entity(tableName = "saved_feedback")
data class SavedFeedback(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val resumeSummary: String,
    val targetRole: String,
    val feedbackText: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "job_alert_notifications")
data class JobAlertNotification(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val company: String,
    val location: String,
    val salary: String,
    val atsScore: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)
