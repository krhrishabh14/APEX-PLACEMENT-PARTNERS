package com.example.data.repository

import com.example.data.local.ApexDatabase
import com.example.data.local.entity.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.*

class ApexRepository(private val db: ApexDatabase) {

    val userProfile: Flow<UserProfileEntity?> = db.userProfileDao().getUserProfile()
    val posts: Flow<List<PostEntity>> = db.postDao().getAllPosts()
    val jobs: Flow<List<JobListingEntity>> = db.jobListingDao().getAllJobs()
    val savedJobs: Flow<List<JobListingEntity>> = db.jobListingDao().getSavedJobs()
    val appliedJobs: Flow<List<JobListingEntity>> = db.jobListingDao().getAppliedJobs()
    val connections: Flow<List<ConnectionEntity>> = db.connectionDao().getAllConnections()
    val messages: Flow<List<MessageEntity>> = db.messageDao().getAllMessages()
    val apiConfigs: Flow<List<EnterpriseApiConfigEntity>> = db.enterpriseApiDao().getAllConfigs()

    suspend fun seedDatabaseIfEmpty() {
        // Seed Profile
        val currentProfile = db.userProfileDao().getUserProfile().first()
        if (currentProfile == null) {
            db.userProfileDao().insertOrUpdateProfile(UserProfileEntity())
        }

        // Seed Posts
        val currentPosts = db.postDao().getAllPosts().first()
        if (currentPosts.isEmpty()) {
            db.postDao().insertAllPosts(
                listOf(
                    PostEntity(
                        authorName = "Marcus Sterling",
                        authorTitle = "Managing Director, Executive Search",
                        authorCompany = "Apex Placement Partners",
                        authorAvatarInitials = "MS",
                        isAuthorVerified = true,
                        timestampText = "1h ago",
                        content = "🎉 Excited to announce that Apex Placement Partners has successfully placed former Senior VP of Google Cloud as Chief Technology Officer at Quantis AI! \n\nOur confidential executive pipeline continues to connect top-tier tech leaders with high-growth unicorns.",
                        category = "EXECUTIVE_PLACEMENT",
                        likesCount = 342,
                        commentsCount = 48,
                        repostsCount = 19,
                        visibilityLevel = "PUBLIC"
                    ),
                    PostEntity(
                        authorName = "Elena Rostova",
                        authorTitle = "Global Head of HR & Enterprise Talent",
                        authorCompany = "Workday Global Network",
                        authorAvatarInitials = "ER",
                        isAuthorVerified = true,
                        timestampText = "3h ago",
                        content = "The 2026 Executive Compensation Benchmark Report is live! Major insights:\n\n1. Equity & Performance Retention grants increased by 22% for AI/ML Executives.\n2. 84% of passive C-suite candidates prioritize 'Confidential Placement Channels' over public job boards.\n\nRead full report via our Workday Enterprise API partnership with Apex Placement.",
                        category = "INDUSTRY_INSIGHT",
                        likesCount = 512,
                        commentsCount = 89,
                        repostsCount = 67,
                        visibilityLevel = "EXECUTIVE_NETWORK"
                    ),
                    PostEntity(
                        authorName = "David Chen",
                        authorTitle = "Partner & Tech Practice Lead",
                        authorCompany = "Apex Placement Partners",
                        authorAvatarInitials = "DC",
                        isAuthorVerified = true,
                        timestampText = "5h ago",
                        content = "🔥 CONFIDENTIAL EXECUTIVE OPPORTUNITY 🔥\n\nRole: VP of Platform & Security\nComp: $420k - $550k + Equity\nLocation: New York / Hybrid\n\nThis position is unlisted publicly and accessible only through Apex Placement stealth application portal. Qualified leaders can express confidential interest directly.",
                        category = "CANDIDATE_SPOTLIGHT",
                        likesCount = 289,
                        commentsCount = 31,
                        repostsCount = 14,
                        visibilityLevel = "RECRUITERS_ONLY"
                    )
                )
            )
        }

        // Seed Jobs
        val currentJobs = db.jobListingDao().getAllJobs().first()
        if (currentJobs.isEmpty()) {
            db.jobListingDao().insertAllJobs(
                listOf(
                    JobListingEntity(
                        id = "JOB-APEX-901",
                        title = "Chief Technology Officer (CTO)",
                        companyName = "Apex Enterprise AI Capital",
                        location = "New York, NY • Hybrid (3 days onsite)",
                        salaryRange = "$450,000 - $650,000 + 1.5% Equity",
                        sourceApi = "Workday Enterprise API",
                        experienceLevel = "C-Suite",
                        workType = "Hybrid",
                        description = "Leading the technology strategy and engineering organisation of a $2B AUM AI venture studio. Architecting next-gen LLM infrastructure and scaling engineering teams from 100 to 300+.",
                        requirements = "12+ years experience in Tech Leadership, MS/PhD in CS/AI, proven track record of scaling distributed systems to 50M+ DAU.",
                        postedTimeAgo = "2h ago",
                        matchScore = 98,
                        applicantsCount = 12
                    ),
                    JobListingEntity(
                        id = "JOB-APEX-902",
                        title = "Vice President of Global Talent & Operations",
                        companyName = "Apex Placement Strategic Client",
                        location = "San Francisco, CA • Remote / Flex",
                        salaryRange = "$320,000 - $420,000 + Annual Bonus",
                        sourceApi = "Greenhouse Pro",
                        experienceLevel = "VP Level",
                        workType = "Remote",
                        description = "Directing global executive placement initiatives, leadership development, and enterprise talent acquisitions across 14 international hubs.",
                        requirements = "10+ years in executive talent strategy, experience with Workday/Greenhouse API integrations, strong employer brand portfolio.",
                        postedTimeAgo = "1d ago",
                        matchScore = 94,
                        applicantsCount = 28
                    ),
                    JobListingEntity(
                        id = "JOB-APEX-903",
                        title = "Head of Enterprise AI Infrastructure",
                        companyName = "CyberShield Security Corp",
                        location = "Austin, TX • Onsite",
                        salaryRange = "$380,000 - $500,000 + LTI",
                        sourceApi = "Lever Enterprise",
                        experienceLevel = "Director / VP",
                        workType = "Onsite",
                        description = "Supervising zero-trust cyber AI architectures, SOC2 enterprise compliance, and cloud security deployments for Global 2000 clients.",
                        requirements = "Expertise in AWS/GCP AI security protocols, CISSP/CISM credentials, 8+ years leading enterprise cloud infrastructure.",
                        postedTimeAgo = "2d ago",
                        matchScore = 89,
                        applicantsCount = 18
                    ),
                    JobListingEntity(
                        id = "JOB-APEX-904",
                        title = "Managing Director - Fintech Strategy",
                        companyName = "Apex Global Capital",
                        location = "London, UK / New York • Hybrid",
                        salaryRange = "£300,000 - £450,000 + Performance Equity",
                        sourceApi = "Taleo Direct",
                        experienceLevel = "Executive Director",
                        workType = "Hybrid",
                        description = "Steering digital banking transformations, cross-border payment partnerships, and regulatory technology integrations.",
                        requirements = "Deep expertise in institutional finance, cross-border payments, FCA/SEC regulatory frameworks.",
                        postedTimeAgo = "3d ago",
                        matchScore = 86,
                        applicantsCount = 9
                    )
                )
            )
        }

        // Seed Connections
        val currentConnections = db.connectionDao().getAllConnections().first()
        if (currentConnections.isEmpty()) {
            db.connectionDao().insertAllConnections(
                listOf(
                    ConnectionEntity(
                        name = "Victoria Vance",
                        title = "Chief Executive Officer @ Apex Venture Lab",
                        company = "Apex Venture Lab",
                        initials = "VV",
                        mutualConnections = 42,
                        status = "PENDING_INCOMING",
                        industry = "Venture Capital & AI",
                        location = "New York, NY"
                    ),
                    ConnectionEntity(
                        name = "Jonathan Hayes",
                        title = "VP of Engineering @ Stripe",
                        company = "Stripe",
                        initials = "JH",
                        mutualConnections = 28,
                        status = "PENDING_INCOMING",
                        industry = "Fintech & Payments",
                        location = "San Francisco, CA"
                    ),
                    ConnectionEntity(
                        name = "Rachel Kim",
                        title = "Senior Partner & Head of Executive Search",
                        company = "Apex Placement Partners",
                        initials = "RK",
                        mutualConnections = 84,
                        status = "CONNECTED",
                        industry = "Executive Placement",
                        location = "New York, NY"
                    ),
                    ConnectionEntity(
                        name = "Alexander Wright",
                        title = "Chief Information Security Officer",
                        company = "Goldman Sachs",
                        initials = "AW",
                        mutualConnections = 19,
                        status = "RECOMMENDED",
                        industry = "Financial Services",
                        location = "New York, NY"
                    )
                )
            )
        }

        // Seed Messages
        val currentMessages = db.messageDao().getAllMessages().first()
        if (currentMessages.isEmpty()) {
            db.messageDao().insertAllMessages(
                listOf(
                    MessageEntity(
                        partnerName = "Rachel Kim",
                        partnerTitle = "Senior Partner @ Apex Placement",
                        partnerCompany = "Apex Placement Partners",
                        partnerInitials = "RK",
                        lastMessage = "Hi Sarah, the board approved the confidential CTO package for the AI Capital role. Let's touch base at 3 PM.",
                        timestamp = "10:42 AM",
                        unread = true,
                        isConfidentialInMail = true,
                        senderIsUser = false
                    ),
                    MessageEntity(
                        partnerName = "Marcus Sterling",
                        partnerTitle = "Managing Director @ Apex",
                        partnerCompany = "Apex Placement Partners",
                        partnerInitials = "MS",
                        lastMessage = "Your profile stealth mode is active. All Workday Enterprise API syncs are restricted to verified hiring leads.",
                        timestamp = "Yesterday",
                        unread = false,
                        isConfidentialInMail = true,
                        senderIsUser = false
                    )
                )
            )
        }

        // Seed Enterprise API Configs
        val currentConfigs = db.enterpriseApiDao().getAllConfigs().first()
        if (currentConfigs.isEmpty()) {
            val now = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date())
            db.enterpriseApiDao().insertAllConfigs(
                listOf(
                    EnterpriseApiConfigEntity(
                        apiId = "WORKDAY",
                        name = "Workday Enterprise Job Gateway",
                        status = "CONNECTED",
                        endpointUrl = "https://api.workday.com/v1/apexplacement/jobs",
                        lastSyncTime = now,
                        activeListingsCount = 142
                    ),
                    EnterpriseApiConfigEntity(
                        apiId = "GREENHOUSE",
                        name = "Greenhouse Executive Placement API",
                        status = "CONNECTED",
                        endpointUrl = "https://harvest.greenhouse.io/v2/apex/harvest",
                        lastSyncTime = now,
                        activeListingsCount = 89
                    ),
                    EnterpriseApiConfigEntity(
                        apiId = "LEVER",
                        name = "Lever Enterprise Search Gateway",
                        status = "READY",
                        endpointUrl = "https://api.lever.co/v1/apexplacement/postings",
                        lastSyncTime = "1h ago",
                        activeListingsCount = 56
                    ),
                    EnterpriseApiConfigEntity(
                        apiId = "TALEO",
                        name = "Oracle Taleo Strategic Talent Sync",
                        status = "READY",
                        endpointUrl = "https://taleo.oracle.com/api/v3/apex/enterprise",
                        lastSyncTime = "3h ago",
                        activeListingsCount = 38
                    )
                )
            )
        }
    }

    // Repository Actions
    suspend fun updatePlacementStatus(status: String) = db.userProfileDao().updatePlacementStatus(status)
    suspend fun updateStealthMode(enabled: Boolean) = db.userProfileDao().updateStealthMode(enabled)
    suspend fun updateProfileVisibility(visibility: String) = db.userProfileDao().updateProfileVisibility(visibility)
    suspend fun updateEnterpriseApiSync(enabled: Boolean) = db.userProfileDao().updateEnterpriseApiSync(enabled)
    suspend fun updateProfile(profile: UserProfileEntity) = db.userProfileDao().insertOrUpdateProfile(profile)

    suspend fun createPost(post: PostEntity) = db.postDao().insertPost(post)
    suspend fun toggleLike(postId: Int, isLiked: Boolean) = db.postDao().toggleLike(postId, isLiked)

    suspend fun setJobSaved(jobId: String, saved: Boolean) = db.jobListingDao().setSavedStatus(jobId, saved)
    suspend fun applyForJob(jobId: String) = db.jobListingDao().updateApplicationStatus(jobId, "SUBMITTED")

    suspend fun respondToConnection(connectionId: Int, newStatus: String) = db.connectionDao().updateConnectionStatus(connectionId, newStatus)
    suspend fun sendMessage(message: MessageEntity) = db.messageDao().insertMessage(message)

    suspend fun triggerEnterpriseApiSync(apiId: String) {
        val now = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date())
        db.enterpriseApiDao().updateStatus(apiId, "SYNCING", now)
        kotlinx.coroutines.delay(1200) // Simulate real-time API handshake
        db.enterpriseApiDao().updateStatus(apiId, "CONNECTED", now)
    }
}
