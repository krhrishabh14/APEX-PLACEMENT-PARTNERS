package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.*
import com.example.network.GeminiContent
import com.example.network.GeminiPart
import com.example.network.GeminiRequest
import com.example.network.GeminiRetrofitClient
import com.example.network.GeminiConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

enum class Screen {
    DASHBOARD,
    ROADMAPS,
    COURSES,
    RESUME_OPTIMIZER,
    PEERS_JOBS
}

// --- Roadmap Data Models ---
data class RoadmapStep(
    val id: String,
    val title: String,
    val description: String,
    val points: Int,
    val category: String // "Soft Skills", "Tools", "Resume", "Technical", "Interview"
)

data class CareerPath(
    val id: String,
    val title: String,
    val description: String,
    val steps: List<RoadmapStep>
)

// --- Course Data Models ---
data class CourseModule(
    val id: String,
    val title: String,
    val duration: String
)

data class Course(
    val id: String,
    val title: String,
    val instructor: String,
    val badge: String,
    val pointsAwarded: Int,
    val modules: List<CourseModule>
)

// --- Mock / Static Content Data Providers ---
object CareerDataProvider {
    val paths = listOf(
        CareerPath(
            id = "swe",
            title = "Software Engineering Accelerator",
            description = "Train to move from regional code monkey to global-scale engineering standards (Google, Stripe, Uber tier).",
            steps = listOf(
                RoadmapStep("swe_soft", "Soft Skills: Technical Storytelling & Peer Alignment", "Learn to write clean design docs (RFCs) and present complex architectures clearly without losing key stakeholders.", 100, "Soft Skills"),
                RoadmapStep("swe_tools", "Software Tools: Git Branching Strategies & CI/CD Pipelines", "Master advanced trunk-based development, rebase, pre-commit hooks, and secure continuous integration configs.", 100, "Tools"),
                RoadmapStep("swe_resume", "Resume: Bullet Point Reframing & ATS Scoring", "Reframe ordinary projects as high-impact system outcomes. Learn to measure scalability rather than simple 'UI creation'.", 100, "Resume"),
                RoadmapStep("swe_tech", "Technical: System Design & API Contract Modeling", "Deep dive into sharding, asynchronous queues, load balancers, rate limiters, and type-safe API schemas.", 100, "Technical"),
                RoadmapStep("swe_interview", "Interview: Behavioral Storyboarding with STAR", "Build a grid of 5-8 career stories matching core leadership principles. Rehearse with rigorous tier-1 peer evaluations.", 100, "Interview")
            )
        ),
        CareerPath(
            id = "pm",
            title = "Product Management Accelerator",
            description = "Master cross-functional leadership, metrics framing, and scalable product lifecycle management.",
            steps = listOf(
                RoadmapStep("pm_soft", "Soft Skills: Stakeholder Influence & Multi-discipline Alignment", "Practice driving consensus between engineers, visual designers, and commercial marketing directors.", 100, "Soft Skills"),
                RoadmapStep("pm_tools", "PM Tools: Product Analytics (Mixpanel/Amplitude) & SQL Basics", "Write custom queries to analyze user drop-off funnels and construct data-driven hypothesis tests.", 100, "Tools"),
                RoadmapStep("pm_resume", "Resume: Metrics-driven Outcomes & Strategic Framing", "Showcase quantifiable ownership like conversion lift, revenue increase, and retention improvements.", 100, "Resume"),
                RoadmapStep("pm_tech", "Technical: Engineering System Basics & API Lifecycles", "Learn how microservices communicate, what cache engines do, and how to define scalable product APIs.", 100, "Technical"),
                RoadmapStep("pm_interview", "Interview: Product Sense & Strategic Case Execution", "Formulate frameworks to answer ambiguous growth, monetization, and system design questions.", 100, "Interview")
            )
        ),
        CareerPath(
            id = "da",
            title = "Data Analytics Accelerator",
            description = "Transition from simple spreadsheet tracking to high-impact data modeling and executive decision intelligence.",
            steps = listOf(
                RoadmapStep("da_soft", "Soft Skills: Executive Presenting & Business Translation", "Learn to translate complex statistical variance into simple, strategic, high-value business moves.", 100, "Soft Skills"),
                RoadmapStep("da_tools", "Analytics Tools: Advanced SQL & Tableau Dashboarding", "Master window functions, CTEs, query optimization, and constructing interactive, scalable executive panels.", 100, "Tools"),
                RoadmapStep("da_resume", "Resume: Analytical Frameworks & Impact Modeling", "Frame projects by the strategic choices they triggered, emphasizing business growth and cost savings.", 100, "Resume"),
                RoadmapStep("da_tech", "Technical: Python Modeling & Predictive Analytics", "Implement regression, clustering, and data pipelines to automatically ingest, clean, and enrich datasets.", 100, "Technical"),
                RoadmapStep("da_interview", "Interview: Business Analytics & Live Query Drills", "Ace live whiteboard SQL puzzles and answer complex operational case study questions under pressure.", 100, "Interview")
            )
        )
    )

    val courses = listOf(
        Course(
            id = "c_soft",
            title = "Elite Soft Skills: Presenting to Executives",
            instructor = "Sarah Lin (Ex-Netflix PM)",
            badge = "Soft Skills",
            pointsAwarded = 150,
            modules = listOf(
                CourseModule("cs_1", "Active Listening & Technical Translation", "12 mins"),
                CourseModule("cs_2", "Writing Design RFCs for Organizational Alignment", "18 mins"),
                CourseModule("cs_3", "Navigating Conflict & Alignment in Big Tech", "15 mins")
            )
        ),
        Course(
            id = "c_resume",
            title = "ATS Resume Architecture & Framing",
            instructor = "Marcus Vance (Recruiting Lead)",
            badge = "Resume",
            pointsAwarded = 150,
            modules = listOf(
                CourseModule("cr_1", "How the ATS Parsing Engine Works", "10 mins"),
                CourseModule("cr_2", "Transforming Duties into High-Impact Achievements", "20 mins"),
                CourseModule("cr_3", "Aligning Keywords for Technical Alignment", "15 mins")
            )
        ),
        Course(
            id = "c_sysdesign",
            title = "High-Scale System Design Mastery",
            instructor = "Dr. Alex Chen (Principal Architect)",
            badge = "Engineering",
            pointsAwarded = 200,
            modules = listOf(
                CourseModule("csd_1", "Scaling Databases: Partitioning, Sharding, & Caches", "25 mins"),
                CourseModule("csd_2", "API Gateway Patterns & Rate Limiting", "20 mins"),
                CourseModule("csd_3", "Message Queues for Resilient Async Workflows", "22 mins")
            )
        )
    )

    val jobs = listOf(
        BookmarkedJob("job_stripe", "Frontend Engineer - UI Platforms", "Stripe", "San Francisco / Remote", 85, "$145K - $190K", "React,TypeScript,Design Systems", false),
        BookmarkedJob("job_google", "Associate Product Manager", "Google", "Mountain View, CA", 60, "$135K - $170K", "Product Strategy,Core Engineering,UX", false),
        BookmarkedJob("job_uber", "Backend Software Engineer", "Uber", "Seattle, WA", 40, "$155K - $205K", "Go,Java,Microservices,Scale", false),
        BookmarkedJob("job_coinbase", "Data Analyst - Operations", "Coinbase", "Remote (US)", 90, "$115K - $150K", "SQL,Python,Business Analytics", false)
    )

    val peers = listOf(
        "Algorithms & Caffeine Squad" to "8 active learners • Daily Standup 6:00 PM",
        "ATS Resume Peer Review" to "5 active reviewers • Feedback queue active",
        "Mock Interview Battles" to "12 active peers • Next Live Session Saturday"
    )
}

// --- ViewModel Implementation ---

class CareerViewModel(private val repository: CareerRepository) : ViewModel() {

    // Current Navigation Screen
    private val _currentScreen = MutableStateFlow(Screen.DASHBOARD)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Database UI States
    private val _userStats = MutableStateFlow<UserStats?>(null)
    val userStats: StateFlow<UserStats?> = _userStats.asStateFlow()

    private val _completedStepIds = MutableStateFlow<Set<String>>(emptySet())
    val completedStepIds: StateFlow<Set<String>> = _completedStepIds.asStateFlow()

    private val _bookmarkedJobs = MutableStateFlow<List<BookmarkedJob>>(emptyList())
    val bookmarkedJobs: StateFlow<List<BookmarkedJob>> = _bookmarkedJobs.asStateFlow()

    private val _savedFeedback = MutableStateFlow<List<SavedFeedback>>(emptyList())
    val savedFeedback: StateFlow<List<SavedFeedback>> = _savedFeedback.asStateFlow()

    private val _jobAlertNotifications = MutableStateFlow<List<JobAlertNotification>>(emptyList())
    val jobAlertNotifications: StateFlow<List<JobAlertNotification>> = _jobAlertNotifications.asStateFlow()

    private val _fcmToken = MutableStateFlow<String?>("fcm_token_active_tier1_topic")
    val fcmToken: StateFlow<String?> = _fcmToken.asStateFlow()

    private val _jobAlertsEnabled = MutableStateFlow(true)
    val jobAlertsEnabled: StateFlow<Boolean> = _jobAlertsEnabled.asStateFlow()

    // Career Path State (Selected Path)
    private val _selectedPathId = MutableStateFlow("swe")
    val selectedPathId: StateFlow<String> = _selectedPathId.asStateFlow()

    // Resume Optimizer Screen States
    val resumeInput = MutableStateFlow("")
    val targetRoleInput = MutableStateFlow("Software Engineer")

    private val _geminiResult = MutableStateFlow<String?>(null)
    val geminiResult: StateFlow<String?> = _geminiResult.asStateFlow()

    private val _geminiLoading = MutableStateFlow(false)
    val geminiLoading: StateFlow<Boolean> = _geminiLoading.asStateFlow()

    private val _geminiError = MutableStateFlow<String?>(null)
    val geminiError: StateFlow<String?> = _geminiError.asStateFlow()

    init {
        // Initialize user stats in db if not present, and start collection
        viewModelScope.launch {
            repository.getOrInitializeUserStats()
        }

        viewModelScope.launch {
            repository.userStatsFlow.collectLatest {
                _userStats.value = it
            }
        }

        viewModelScope.launch {
            repository.completedStepsFlow.collectLatest { steps ->
                _completedStepIds.value = steps.map { it.stepId }.toSet()
            }
        }

        viewModelScope.launch {
            repository.bookmarkedJobsFlow.collectLatest {
                _bookmarkedJobs.value = it
            }
        }

        viewModelScope.launch {
            repository.savedFeedbackFlow.collectLatest {
                _savedFeedback.value = it
            }
        }

        viewModelScope.launch {
            repository.jobAlertNotificationsFlow.collectLatest {
                _jobAlertNotifications.value = it
            }
        }

        try {
            com.google.firebase.messaging.FirebaseMessaging.getInstance().subscribeToTopic("jobs_tier1")
            com.google.firebase.messaging.FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _fcmToken.value = task.result
                }
            }
        } catch (e: Exception) {
            // Firebase fallback for offline/emulator builds
        }
    }

    fun setScreen(screen: Screen) {
        _currentScreen.value = screen
    }

    fun selectPath(pathId: String) {
        _selectedPathId.value = pathId
    }

    fun toggleStep(stepId: String) {
        viewModelScope.launch {
            repository.toggleStepCompleted(stepId)
        }
    }

    fun updateUserProfile(fullName: String, targetRole: String) {
        viewModelScope.launch {
            repository.updateUserProfile(fullName, targetRole)
        }
    }

    fun toggleJobAlerts(enabled: Boolean) {
        _jobAlertsEnabled.value = enabled
        try {
            if (enabled) {
                com.google.firebase.messaging.FirebaseMessaging.getInstance().subscribeToTopic("jobs_tier1")
            } else {
                com.google.firebase.messaging.FirebaseMessaging.getInstance().unsubscribeFromTopic("jobs_tier1")
            }
        } catch (e: Exception) {
            // Ignored if offline
        }
    }

    fun triggerTestFcmAlert(context: Context) {
        val sampleAlerts = listOf(
            Triple("Staff Backend Engineer (Distributed Systems)", "Datadog", "$180K - $240K") to ("New York, NY" to 95),
            Triple("Senior Frontend Engineer - Platform UI", "Stripe", "$160K - $210K") to ("San Francisco, CA" to 92),
            Triple("Lead Systems Architect - Edge Infra", "Cloudflare", "$175K - $230K") to ("Austin, TX / Remote" to 88),
            Triple("Senior AI/ML Platform Engineer", "OpenAI", "$200K - $280K") to ("San Francisco, CA" to 98),
            Triple("Product Security Engineer", "Coinbase", "$150K - $195K") to ("Remote (US)" to 90)
        )

        val selected = sampleAlerts.random()
        val title = selected.first.first
        val company = selected.first.second
        val salary = selected.first.third
        val location = selected.second.first
        val atsScore = selected.second.second

        // 1. Post real Android system notification
        com.example.notifications.NotificationHelper.showJobAlertNotification(
            context = context,
            title = title,
            company = company,
            salary = salary,
            location = location,
            atsScore = atsScore
        )

        // 2. Persist in database
        viewModelScope.launch {
            repository.insertJobAlertNotification(
                JobAlertNotification(
                    title = title,
                    company = company,
                    location = location,
                    salary = salary,
                    atsScore = atsScore,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun markNotificationRead(id: Int) {
        viewModelScope.launch {
            repository.markAlertRead(id)
        }
    }

    fun deleteNotification(id: Int) {
        viewModelScope.launch {
            repository.deleteJobAlertNotification(id)
        }
    }

    fun clearAllNotifications() {
        viewModelScope.launch {
            repository.clearAllNotifications()
        }
    }

    fun toggleJobBookmark(job: BookmarkedJob) {
        viewModelScope.launch {
            val alreadyBookmarked = _bookmarkedJobs.value.any { it.jobId == job.jobId }
            if (alreadyBookmarked) {
                repository.removeJobBookmark(job.jobId)
            } else {
                repository.addJobBookmark(job.copy(isBookmarked = true))
            }
        }
    }

    fun awardCoursePoints(courseId: String, points: Int) {
        viewModelScope.launch {
            // Simulate course completion points reward
            repository.incrementPoints(points)
        }
    }

    fun deleteFeedback(id: Int) {
        viewModelScope.launch {
            repository.deleteAiFeedback(id)
        }
    }

    fun clearFeedbackResult() {
        _geminiResult.value = null
        _geminiError.value = null
    }

    // AI Career & Resume framing optimization call using Gemini
    fun optimizeResume() {
        val resumeText = resumeInput.value.trim()
        val role = targetRoleInput.value.trim()

        if (resumeText.isEmpty()) {
            _geminiError.value = "Please enter your experience description or resume draft."
            return
        }

        _geminiLoading.value = true
        _geminiError.value = null
        _geminiResult.value = null

        viewModelScope.launch {
            try {
                val apiKey = BuildConfig.GEMINI_API_KEY
                if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                    _geminiError.value = "Gemini API key is not configured yet. Please insert your API key in the AI Studio Secrets panel."
                    _geminiLoading.value = false
                    return@launch
                }

                val prompt = """
                    You are an Elite Recruiter and Career Mentor at APEX PLACEMENT PARTNERS.
                    Our mission is to train Tier 2/3/4 talent (ordinary/regional standard developers, designers, or PMs) 
                    to meet Tier 1 standards (Google, Stripe, Netflix level excellence).
                    
                    Please review the following experience description or resume summary and optimize it to look Tier 1.
                    
                    Target Role: $role
                    Current Experience Description:
                    "$resumeText"
                    
                    Format your response in a highly structured, readable text block with exact Markdown formatting. Do not use markdown titles higher than ###. Include the following sections clearly:
                    
                    1. **ATS Match Rating**: (Assign an estimated score out of 100 based on the current draft, and 1-2 sentences on what's missing).
                    
                    2. **Tier 3/4 Limitations**: (Identify what makes this current draft sound ordinary. For example, did they say "Worked on a web portal" instead of talking about scaling data systems? Highlight the 'ordinary duties' mindset vs 'elite outcomes' mindset).
                    
                    3. **Tier 1 Reframed Bullets**: (Provide 2 to 3 beautifully written, impact-driven bullet points that the user can copy-paste directly. Use strong action verbs, mention modern software frameworks or architectures, and include quantified metrics e.g., 'achieved 40% latency reduction', 'handled 10k+ concurrent requests').
                    
                    4. **Next Step Learning Actions**: (Based on their background, recommend specific skills, roadmaps, or courses in our curriculum they should complete to truly back up these bullet points).
                """.trimIndent()

                val request = GeminiRequest(
                    contents = listOf(
                        GeminiContent(
                            parts = listOf(GeminiPart(text = prompt))
                        )
                    ),
                    generationConfig = GeminiConfig(
                        temperature = 0.7f
                    )
                )

                val response = GeminiRetrofitClient.service.generateContent(apiKey, request)
                val textResponse = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text

                if (textResponse != null) {
                    _geminiResult.value = textResponse
                    // Persist this helpful feedback locally in Room!
                    repository.saveAiFeedback(resumeText, role, textResponse)
                    // Reward points for using the optimizer tool!
                    repository.incrementPoints(50)
                } else {
                    _geminiError.value = "Failed to receive a valid optimization feedback from Gemini. Please try again."
                }
            } catch (e: Exception) {
                _geminiError.value = "Network or API Error: ${e.localizedMessage ?: e.message ?: "Unknown error"}. Check your API Key configuration."
            } finally {
                _geminiLoading.value = false
            }
        }
    }
}

class CareerViewModelFactory(private val repository: CareerRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CareerViewModel::class.java)) {
            return CareerViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
