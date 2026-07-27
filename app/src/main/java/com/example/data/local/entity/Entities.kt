package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val id: String = "default_user",
    val fullName: String = "Sarah Jenkins",
    val title: String = "Vice President of Talent Acquisition",
    val company: String = "Apex Placement Partners",
    val location: String = "New York, NY • Greater Metropolitan Area",
    val email: String = "s.jenkins@apexplacement.com",
    val accountType: String = "EXECUTIVE", // CANDIDATE, RECRUITER, EXECUTIVE, ENTERPRISE
    val isVerified: Boolean = true,
    val placementStatus: String = "OPEN_CONFIDENTIAL", // OPEN_CONFIDENTIAL, ACTIVELY_APPLYING, NOT_LOOKING
    val isStealthModeEnabled: Boolean = true, // Hide current employer from activity
    val profileVisibility: String = "RECRUITERS_ONLY", // PUBLIC, NETWORK_ONLY, RECRUITERS_ONLY
    val allowEnterpriseApiSync: Boolean = true,
    val confidentialInMailOnly: Boolean = true,
    val biometricSecurityEnabled: Boolean = true,
    val connectionsCount: Int = 1420,
    val profileViews: Int = 384,
    val searchAppearances: Int = 112,
    val bio: String = "Executive partner specializing in C-suite placements across AI, Fintech, and Enterprise SaaS. 15+ years in strategic leadership recruiting."
)

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val authorName: String,
    val authorTitle: String,
    val authorCompany: String,
    val authorAvatarInitials: String,
    val isAuthorVerified: Boolean,
    val timestampText: String,
    val content: String,
    val category: String, // EXECUTIVE_PLACEMENT, INDUSTRY_INSIGHT, CANDIDATE_SPOTLIGHT, NETWORK_NEWS
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val repostsCount: Int = 0,
    val isLiked: Boolean = false,
    val visibilityLevel: String = "PUBLIC" // PUBLIC, EXECUTIVE_NETWORK, RECRUITERS_ONLY
)

@Entity(tableName = "job_listings")
data class JobListingEntity(
    @PrimaryKey val id: String,
    val title: String,
    val companyName: String,
    val location: String,
    val salaryRange: String,
    val sourceApi: String, // Workday, Greenhouse, Lever, Taleo
    val experienceLevel: String, // C-Suite, VP, Director, Senior
    val workType: String, // Remote, Hybrid, Onsite
    val description: String,
    val requirements: String,
    val postedTimeAgo: String,
    val matchScore: Int, // e.g. 96 for 96% match
    val applicantsCount: Int,
    val isSaved: Boolean = false,
    val applicationStatus: String = "NOT_APPLIED" // NOT_APPLIED, SUBMITTED, IN_REVIEW, INTERVIEW, OFFER
)

@Entity(tableName = "connections")
data class ConnectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val title: String,
    val company: String,
    val initials: String,
    val mutualConnections: Int,
    val status: String, // CONNECTED, PENDING_INCOMING, PENDING_OUTGOING, RECOMMENDED
    val industry: String,
    val location: String
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val partnerName: String,
    val partnerTitle: String,
    val partnerCompany: String,
    val partnerInitials: String,
    val lastMessage: String,
    val timestamp: String,
    val unread: Boolean,
    val isConfidentialInMail: Boolean,
    val senderIsUser: Boolean = false
)

@Entity(tableName = "enterprise_api_configs")
data class EnterpriseApiConfigEntity(
    @PrimaryKey val apiId: String, // WORKDAY, GREENHOUSE, LEVER, TALEO
    val name: String,
    val status: String, // CONNECTED, SYNCING, READY, OFFLINE
    val endpointUrl: String,
    val lastSyncTime: String,
    val activeListingsCount: Int,
    val autoSyncEnabled: Boolean = true
)
