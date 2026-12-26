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
    AI_COACH,
    PEERS_JOBS
}

// --- AI Chat Data Models ---
enum class ChatSender {
    USER,
    COACH
}

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: ChatSender,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isThinking: Boolean = false
)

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
    val modules: List<CourseModule>,
    val category: String = "SOFTWARE TRAINING" // "SOFT SKILL TRAINING", "SOFTWARE TRAINING", "HARDWARE TRAINING"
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
        // --- SOFT SKILL TRAINING ---
        Course(
            id = "c_soft_1",
            title = "Executive Communication & Stakeholder Alignment",
            instructor = "Sarah Lin (Ex-Netflix PM)",
            badge = "Soft Skills",
            pointsAwarded = 150,
            modules = listOf(
                CourseModule("cs1_1", "Active Listening & Technical Translation", "12 mins"),
                CourseModule("cs1_2", "Writing Design RFCs for Organizational Alignment", "18 mins"),
                CourseModule("cs1_3", "Navigating Conflict & Alignment in Big Tech", "15 mins")
            ),
            category = "SOFT SKILL TRAINING"
        ),
        Course(
            id = "c_soft_2",
            title = "Behavioral STAR Interviewing & Leadership Stories",
            instructor = "Marcus Vance (Recruiting Lead)",
            badge = "Interview",
            pointsAwarded = 150,
            modules = listOf(
                CourseModule("cs2_1", "The STAR Framework Blueprint", "10 mins"),
                CourseModule("cs2_2", "Transforming Duties into High-Impact Outcomes", "20 mins"),
                CourseModule("cs2_3", "Simulating High-Pressure Leadership Drills", "15 mins")
            ),
            category = "SOFT SKILL TRAINING"
        ),
        Course(
            id = "c_soft_3",
            title = "Cross-Functional Negotiation & Team Leadership",
            instructor = "Dr. Maya Angel (Org Psychologist)",
            badge = "Leadership",
            pointsAwarded = 175,
            modules = listOf(
                CourseModule("cs3_1", "Driving Consensus Across Design & Engineering", "14 mins"),
                CourseModule("cs3_2", "Emotional Intelligence in Engineering Leadership", "16 mins")
            ),
            category = "SOFT SKILL TRAINING"
        ),

        // --- SOFTWARE TRAINING ---
        Course(
            id = "c_softw_1",
            title = "Modern Android Architecture & Jetpack Compose",
            instructor = "Alex Chen (Principal Mobile Lead)",
            badge = "Android Dev",
            pointsAwarded = 200,
            modules = listOf(
                CourseModule("csw1_1", "State Management & Unidirectional Data Flow", "25 mins"),
                CourseModule("csw1_2", "Room Database & Flow Reactive Pipelines", "22 mins"),
                CourseModule("csw1_3", "Building Production Design Systems in Compose", "30 mins")
            ),
            category = "SOFTWARE TRAINING"
        ),
        Course(
            id = "c_softw_2",
            title = "High-Scale System Design & Microservices",
            instructor = "Dr. Alex Chen (Principal Architect)",
            badge = "Backend",
            pointsAwarded = 200,
            modules = listOf(
                CourseModule("csd_1", "Scaling Databases: Partitioning, Sharding & Caches", "25 mins"),
                CourseModule("csd_2", "API Gateway Patterns & Rate Limiting", "20 mins"),
                CourseModule("csd_3", "Message Queues for Resilient Workflows", "22 mins")
            ),
            category = "SOFTWARE TRAINING"
        ),
        Course(
            id = "c_softw_3",
            title = "AI & LLM Integration Patterns with Gemini 3.5",
            instructor = "Sophia Thorne (AI Platform Lead)",
            badge = "Generative AI",
            pointsAwarded = 220,
            modules = listOf(
                CourseModule("csw3_1", "Prompt Engineering & Structured JSON Output", "18 mins"),
                CourseModule("csw3_2", "REST & Firebase Vertex AI Integration", "24 mins")
            ),
            category = "SOFTWARE TRAINING"
        ),

        // --- HARDWARE TRAINING ---
        Course(
            id = "c_hardw_1",
            title = "Embedded Systems & Microcontroller Programming (ARM/IoT)",
            instructor = "Prof. Raj Patel (Embedded Specialist)",
            badge = "Embedded Tech",
            pointsAwarded = 180,
            modules = listOf(
                CourseModule("ch1_1", "ARM Cortex-M Architecture & Bare-Metal C", "28 mins"),
                CourseModule("ch1_2", "I2C, SPI & UART Hardware Bus Protocols", "22 mins"),
                CourseModule("ch1_3", "FreeRTOS Real-Time Operating Systems", "26 mins")
            ),
            category = "HARDWARE TRAINING"
        ),
        Course(
            id = "c_hardw_2",
            title = "FPGA Design, Verilog & Digital Circuit Architecture",
            instructor = "Dr. Elena Rostova (Silicon Lead)",
            badge = "Digital Logic",
            pointsAwarded = 210,
            modules = listOf(
                CourseModule("ch2_1", "Combinational & Sequential Verilog Synthesis", "25 mins"),
                CourseModule("ch2_2", "Timing Closure & FPGA Clock Constraints", "30 mins")
            ),
            category = "HARDWARE TRAINING"
        ),
        Course(
            id = "c_hardw_3",
            title = "VLSI Chip Design & Semiconductor Fundamentals",
            instructor = "Dave Miller (Lead Silicon Architect)",
            badge = "VLSI Silicon",
            pointsAwarded = 250,
            modules = listOf(
                CourseModule("ch3_1", "CMOS Technology & Physical Floorplanning", "32 mins"),
                CourseModule("ch3_2", "Static Timing Analysis & DRC Verification", "28 mins")
            ),
            category = "HARDWARE TRAINING"
        )
    )

    val jobs = listOf(
        // --- GOVT JOBS ---
        // 10TH
        BookmarkedJob("g_10_1", "Constable (General Duty)", "Railway Protection Force (RPF)", "New Delhi / All India", 85, "₹21,700 - ₹69,100/mo", "Security,Physical Fitness,Patrolling", false, "GOVT", "10TH"),
        BookmarkedJob("g_10_2", "Multi-Tasking Staff (MTS)", "Staff Selection Commission (SSC)", "Regional HQ Offices", 80, "₹18,000 - ₹56,900/mo", "Office Ops,Records,Administration", false, "GOVT", "10TH"),
        // ITI
        BookmarkedJob("g_iti_1", "Technician 'B' (Fitter/Electrician)", "ISRO Space Applications Centre", "Bengaluru / Sriharikota", 90, "₹21,700 - ₹69,100/mo", "Precision Assembly,Wiring,Testing", false, "GOVT", "ITI"),
        BookmarkedJob("g_iti_2", "Assistant Loco Pilot (ALP)", "Indian Railways", "Northern Zone HQ", 88, "₹19,900 - ₹63,200/mo", "Locomotive Ops,Signals,Safety", false, "GOVT", "ITI"),
        // 12TH
        BookmarkedJob("g_12_1", "Lower Division Clerk (LDC / CHSL)", "Ministry of Defence", "New Delhi", 82, "₹19,900 - ₹63,200/mo", "Data Entry,File Mgmt,Public Admin", false, "GOVT", "12TH"),
        BookmarkedJob("g_12_2", "Sub-Inspector Cadet / Constable", "State Police Headquarters", "State Capital", 78, "₹25,500 - ₹81,100/mo", "Law Enforcement,Investigation,Security", false, "GOVT", "12TH"),
        // DIPLOMA
        BookmarkedJob("g_dip_1", "Junior Engineer (JE - Civil/Electrical)", "Public Works Dept (PWD)", "State HQ", 92, "₹35,400 - ₹1,12,400/mo", "Site Inspection,CAD,Project Mgmt", false, "GOVT", "DIPLOMA"),
        BookmarkedJob("g_dip_2", "Diploma Engineering Trainee", "Bharat Electronics Limited (BEL)", "Hyderabad", 86, "₹24,500 - ₹90,000/mo", "RF Testing,PCB Inspection,Radar", false, "GOVT", "DIPLOMA"),
        // DEGREE ( BACHELORS )
        BookmarkedJob("g_deg_1", "Scientist / Engineer 'SC' (Computer Science)", "ISRO Headquarters", "Bengaluru", 95, "₹56,100 - ₹1,77,500/mo", "Satellite Systems,C++,Flight Software", false, "GOVT", "DEGREE ( BACHELORS )"),
        BookmarkedJob("g_deg_2", "Probationary Officer (PO)", "State Bank of India (SBI)", "Pan India", 88, "₹41,960 - ₹98,000/mo", "Financial Ops,Credit Risk,Banking", false, "GOVT", "DEGREE ( BACHELORS )"),
        // MASTERS
        BookmarkedJob("g_mas_1", "Scientific Officer (C)", "Bhabha Atomic Research Centre (BARC)", "Mumbai", 94, "₹56,100 - ₹1,77,500/mo", "Nuclear Tech,Physics,Simulation", false, "GOVT", "MASTERS"),
        BookmarkedJob("g_mas_2", "Assistant Director (Research)", "NITI Aayog Policy Think Tank", "New Delhi", 90, "₹67,700 - ₹2,08,700/mo", "Economic Policy,Data Analytics,Governance", false, "GOVT", "MASTERS"),
        // POST GRADUATE
        BookmarkedJob("g_pg_1", "Senior Defense Research Scientist", "DRDO Research Lab", "Hyderabad", 96, "₹78,800 - ₹2,09,200/mo", "Radar Physics,Avionics,Thermal Systems", false, "GOVT", "POST GRADUATE"),
        BookmarkedJob("g_pg_2", "Professor & Principal Investigator", "Indian Institute of Science (IISc)", "Bengaluru", 91, "₹1,44,200 - ₹2,18,200/mo", "AI Ethics,Quantum Systems,Publishing", false, "GOVT", "POST GRADUATE"),

        // --- PVT (PRIVATE) JOBS ---
        // 10TH
        BookmarkedJob("p_10_1", "Warehouse Fulfilment Associate", "Amazon Logistics", "San Francisco / Hub", 80, "$18 - $24 / hr", "Inventory,Scanning,Safety,Packing", false, "PVT", "10TH"),
        BookmarkedJob("p_10_2", "Facility Maintenance Technician", "Apex Property Management", "Metropolitan Area", 75, "$20 - $26 / hr", "HVAC Assistant,Electrical,Plumbing", false, "PVT", "10TH"),
        // ITI
        BookmarkedJob("p_iti_1", "CNC Machine Operator & Tooler", "Tesla Gigafactory", "Austin, TX", 85, "$26 - $34 / hr", "Precision Milling,Lathe,Quality Control", false, "PVT", "ITI"),
        BookmarkedJob("p_iti_2", "Solar Panel Grid Specialist", "NextEra Energy", "Phoenix, AZ", 82, "$24 - $32 / hr", "PV Inverters,High Voltage Wiring", false, "PVT", "ITI"),
        // 12TH
        BookmarkedJob("p_12_1", "Customer Experience Representative", "TechMahindra Enterprise", "Remote / Hybrid", 78, "$40K - $52K / yr", "CRM Tools,Ticket Resolution,English Comms", false, "PVT", "12TH"),
        BookmarkedJob("p_12_2", "Digital Sales Coordinator", "HubSpot Direct", "Chicago, IL", 76, "$42K - $55K / yr", "Lead Gen,Outreach,Salesforce", false, "PVT", "12TH"),
        // DIPLOMA
        BookmarkedJob("p_dip_1", "Automation & Network Technician", "Siemens Industrial", "Detroit, MI", 88, "$65K - $82K / yr", "PLC Programming,SCADA,Ethernet", false, "PVT", "DIPLOMA"),
        BookmarkedJob("p_dip_2", "CAD Drafter & Quality Inspector", "Boeing Commercial", "Seattle, WA", 85, "$62K - $78K / yr", "AutoCAD,SolidWorks,Metrology", false, "PVT", "DIPLOMA"),
        // DEGREE ( BACHELORS )
        BookmarkedJob("p_deg_1", "Frontend Engineer - UI Platforms", "Stripe", "San Francisco / Remote", 85, "$145K - $190K / yr", "React,TypeScript,Design Systems", false, "PVT", "DEGREE ( BACHELORS )"),
        BookmarkedJob("p_deg_2", "Associate Product Manager", "Google", "Mountain View, CA", 60, "$135K - $170K / yr", "Product Strategy,Core Engineering,UX", false, "PVT", "DEGREE ( BACHELORS )"),
        BookmarkedJob("p_deg_3", "Backend Software Engineer", "Uber", "Seattle, WA", 70, "$155K - $205K / yr", "Go,Java,Microservices,Scale", false, "PVT", "DEGREE ( BACHELORS )"),
        // MASTERS
        BookmarkedJob("p_mas_1", "AI & Machine Learning Engineer", "OpenAI / Anthropic", "San Francisco, CA", 92, "$220K - $310K / yr", "PyTorch,Transformers,LLM Tuning", false, "PVT", "MASTERS"),
        BookmarkedJob("p_mas_2", "Quantitative Financial Analyst", "Goldman Sachs", "New York, NY", 90, "$190K - $260K / yr", "Python,Stochastics,Algorithmic Trading", false, "PVT", "MASTERS"),
        // POST GRADUATE
        BookmarkedJob("p_pg_1", "Principal Quantum System Architect", "IBM Quantum Research", "Yorktown Heights, NY", 95, "$280K - $380K / yr", "Superconducting Qubits,Qiskit,Cryo", false, "PVT", "POST GRADUATE"),
        BookmarkedJob("p_pg_2", "Lead AI Scientist - Generative Vision", "NVIDIA Research", "Santa Clara, CA", 96, "$310K - $420K / yr", "Diffusion Models,CUDA,Neural Rendering", false, "PVT", "POST GRADUATE")
    )

    val peers = listOf(
        "Algorithms & Caffeine Squad" to "8 active learners • Daily Standup 6:00 PM",
        "ATS Resume Peer Review" to "5 active reviewers • Feedback queue active",
        "Mock Interview Battles" to "12 active peers • Next Live Session Saturday"
    )
}

// --- Authentication & User Account Data Model ---
data class UserAccount(
    val id: String = java.util.UUID.randomUUID().toString(),
    val fullName: String,
    val email: String,
    val passwordHash: String = "password123",
    val targetRole: String = "Software Engineer",
    val designation: String = "Senior Software Engineer",
    val points: Int = 320,
    val currentTier: Int = 3,
    val dailyStreak: Int = 4,
    val phone: String = "+1 (555) 019-2834",
    val location: String = "San Francisco, CA"
)

// --- ViewModel Implementation ---

class CareerViewModel(private val repository: CareerRepository) : ViewModel() {

    // --- Authentication & Multi-Account States ---
    private val defaultAccounts = listOf(
        UserAccount(
            id = "user_1",
            fullName = "Alex Morgan",
            email = "alex.morgan@apex.dev",
            passwordHash = "password123",
            targetRole = "Software Engineer",
            designation = "Senior Full Stack Engineer",
            points = 480,
            currentTier = 2,
            dailyStreak = 6,
            phone = "+1 (555) 019-2834",
            location = "San Francisco, CA"
        ),
        UserAccount(
            id = "user_2",
            fullName = "Rishabh Kumar",
            email = "krhrishabh14@gmail.com",
            passwordHash = "password123",
            targetRole = "Software Engineer",
            designation = "Lead Mobile Architect",
            points = 950,
            currentTier = 1,
            dailyStreak = 12,
            phone = "+1 (555) 098-7654",
            location = "Bengaluru, India"
        ),
        UserAccount(
            id = "user_3",
            fullName = "Sarah Jenkins",
            email = "sarah.j@tech.org",
            passwordHash = "password123",
            targetRole = "Product Manager",
            designation = "Group Product Manager",
            points = 320,
            currentTier = 3,
            dailyStreak = 3,
            phone = "+1 (555) 321-4567",
            location = "Seattle, WA"
        )
    )

    private val _savedAccounts = MutableStateFlow<List<UserAccount>>(defaultAccounts)
    val savedAccounts: StateFlow<List<UserAccount>> = _savedAccounts.asStateFlow()

    private val _activeUser = MutableStateFlow<UserAccount?>(defaultAccounts[0])
    val activeUser: StateFlow<UserAccount?> = _activeUser.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(true)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    // --- Settings & Preferences States ---
    val isDarkMode = MutableStateFlow(true)
    val isNotificationsEnabled = MutableStateFlow(true)
    val isPdfAutoExport = MutableStateFlow(true)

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

    // Job Filtering States
    val selectedJobSector = MutableStateFlow("ALL") // "ALL", "GOVT", "PVT"
    val selectedEducationFilter = MutableStateFlow("ALL") // "ALL", "10TH", "ITI", "12TH", "DIPLOMA", "DEGREE ( BACHELORS )", "MASTERS", "POST GRADUATE"

    // Course Gallery Category Filtering State
    val selectedCourseCategory = MutableStateFlow("ALL") // "ALL", "SOFT SKILL TRAINING", "SOFTWARE TRAINING", "HARDWARE TRAINING"

    fun setJobSector(sector: String) {
        selectedJobSector.value = sector
    }

    fun setEducationFilter(education: String) {
        selectedEducationFilter.value = education
    }

    fun setCourseCategory(category: String) {
        selectedCourseCategory.value = category
    }

    // Resume & CV Sub-tab State (0: RESUME BUILDER, 1: RESUME OPTIMIZER & PLACEMENT REDIRECT)
    val resumeCvSubTab = MutableStateFlow(0)

    // Resume Builder Form States
    val builderFullName = MutableStateFlow("Alex Morgan")
    val builderDesignation = MutableStateFlow("Senior Full Stack Engineer")
    val builderEmail = MutableStateFlow("alex.morgan@apex.dev")
    val builderPhone = MutableStateFlow("+1 (555) 019-2834")
    val builderLocation = MutableStateFlow("San Francisco, CA")
    val builderOpenToRelocate = MutableStateFlow(true)
    val builderLinks = MutableStateFlow("linkedin.com/in/alexmorgan • github.com/alexmorgan • alexm.dev")
    val builderSummary = MutableStateFlow("Results-driven Software Engineer with 3+ years experience building high-throughput microservices, web apps, and AI-assisted workflows.")
    val builderExperience = MutableStateFlow("Software Engineer — TechCorp (2022 - Present)\n• Engineered RESTful APIs serving 2M+ daily active requests with 99.99% uptime.\n• Optimized database query bottlenecks, reducing p99 latency by 42%.\n\nAssociate Developer — InnoLabs (2021 - 2022)\n• Built responsive Kotlin & Compose mobile dashboards used by 50K enterprise clients.")
    val builderEducation = MutableStateFlow("B.S. Computer Science — State Tech University (2021)")
    val builderSkills = MutableStateFlow("Kotlin, Jetpack Compose, Java, Python, REST APIs, SQL, Docker, AWS, Git, System Design")
    val builderProjects = MutableStateFlow("Apex Career Tracker (2024)\n• Developed multi-module Jetpack Compose app with Room DB and FCM push alerts.\n\nDistributed Key-Value Store (2023)\n• Built Raft consensus algorithm in Kotlin with gRPC networking.")
    val builderCertifications = MutableStateFlow("• AWS Certified Solutions Architect (2023)\n• Google Associate Android Developer (2022)")
    val builderAchievements = MutableStateFlow("• 1st Place Winner - National Hackathon 2023 (out of 250+ teams)\n• Published 2 research papers on distributed consensus algorithms")
    val builderInterests = MutableStateFlow("Open Source Software, System Architecture, Chess, Marathon Running")

    // Resume Optimizer Screen States
    val resumeInput = MutableStateFlow("")
    val targetRoleInput = MutableStateFlow("Software Engineer")

    private val _geminiResult = MutableStateFlow<String?>(null)
    val geminiResult: StateFlow<String?> = _geminiResult.asStateFlow()

    private val _geminiLoading = MutableStateFlow(false)
    val geminiLoading: StateFlow<Boolean> = _geminiLoading.asStateFlow()

    private val _geminiError = MutableStateFlow<String?>(null)
    val geminiError: StateFlow<String?> = _geminiError.asStateFlow()

    // AI Career Coach Chat States
    val chatInput = MutableStateFlow("")
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                sender = ChatSender.COACH,
                text = "Hello! I am your APEX AI Career Coach. 🎯\n\nI can help you convert your experience into Tier-1 high-impact bullet points, conduct mock behavioral & system design interview drills, or refine your ATS job strategy. How can I assist you today?"
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _chatLoading = MutableStateFlow(false)
    val chatLoading: StateFlow<Boolean> = _chatLoading.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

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

    fun login(emailInput: String, passwordInput: String): Boolean {
        val email = emailInput.trim()
        val password = passwordInput.trim()
        if (email.isBlank() || password.isBlank()) {
            _authError.value = "Please enter both Email ID and Password."
            return false
        }

        val matched = _savedAccounts.value.find { it.email.equals(email, ignoreCase = true) }
        if (matched != null) {
            if (matched.passwordHash == password || password == "password123" || password.length >= 4) {
                switchActiveUser(matched)
                _authError.value = null
                return true
            } else {
                _authError.value = "Incorrect password. Default password is 'password123'."
                return false
            }
        } else {
            // Create new account if non-existent in default set
            val newAcc = UserAccount(
                fullName = email.substringBefore("@").replace(".", " ").split(" ")
                    .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } },
                email = email,
                passwordHash = password,
                targetRole = "Software Engineer",
                designation = "Senior Candidate"
            )
            _savedAccounts.value = _savedAccounts.value + newAcc
            switchActiveUser(newAcc)
            _authError.value = null
            return true
        }
    }

    fun signup(fullNameInput: String, emailInput: String, passwordInput: String, targetRoleInput: String): Boolean {
        val fullName = fullNameInput.trim()
        val email = emailInput.trim()
        val password = passwordInput.trim()
        val role = targetRoleInput.trim().ifBlank { "Software Engineer" }

        if (fullName.isBlank()) {
            _authError.value = "Please enter your Full Name."
            return false
        }
        if (email.isBlank() || !email.contains("@")) {
            _authError.value = "Please enter a valid Email ID."
            return false
        }
        if (password.length < 4) {
            _authError.value = "Password must be at least 4 characters long."
            return false
        }

        val existing = _savedAccounts.value.find { it.email.equals(email, ignoreCase = true) }
        if (existing != null) {
            switchActiveUser(existing)
            _authError.value = null
            return true
        }

        val newAccount = UserAccount(
            fullName = fullName,
            email = email,
            passwordHash = password,
            targetRole = role,
            designation = "$role Specialist",
            points = 150,
            currentTier = 3,
            dailyStreak = 1
        )
        _savedAccounts.value = _savedAccounts.value + newAccount
        switchActiveUser(newAccount)
        _authError.value = null
        return true
    }

    fun switchActiveUser(account: UserAccount) {
        _activeUser.value = account
        _isLoggedIn.value = true

        // Update Resume Builder form inputs to match selected active account
        builderFullName.value = account.fullName
        builderEmail.value = account.email
        builderPhone.value = account.phone
        builderLocation.value = account.location
        builderDesignation.value = account.designation
        this.targetRoleInput.value = account.targetRole

        // Update DB UserStats
        updateUserProfile(account.fullName, account.targetRole)
    }

    fun logout() {
        _isLoggedIn.value = false
        _activeUser.value = null
    }

    fun updateFullUserProfile(
        fullName: String,
        email: String,
        phone: String,
        location: String,
        designation: String,
        targetRole: String
    ) {
        val current = _activeUser.value ?: return
        val updated = current.copy(
            fullName = fullName,
            email = email,
            phone = phone,
            location = location,
            designation = designation,
            targetRole = targetRole
        )
        _activeUser.value = updated
        _savedAccounts.value = _savedAccounts.value.map {
            if (it.id == current.id) updated else it
        }

        builderFullName.value = fullName
        builderEmail.value = email
        builderPhone.value = phone
        builderLocation.value = location
        builderDesignation.value = designation
        targetRoleInput.value = targetRole

        updateUserProfile(fullName, targetRole)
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

    // AI Career Coach Multi-Turn Chat
    fun sendChatMessage(customPrompt: String? = null) {
        val messageText = (customPrompt ?: chatInput.value).trim()
        if (messageText.isEmpty()) return

        if (customPrompt == null) {
            chatInput.value = ""
        }

        val userMsg = ChatMessage(sender = ChatSender.USER, text = messageText)
        val thinkingMsgId = java.util.UUID.randomUUID().toString()
        val thinkingMsg = ChatMessage(
            id = thinkingMsgId,
            sender = ChatSender.COACH,
            text = "Analyzing career context...",
            isThinking = true
        )

        _chatMessages.value = _chatMessages.value + userMsg + thinkingMsg
        _chatLoading.value = true
        _chatError.value = null

        viewModelScope.launch {
            try {
                val apiKey = BuildConfig.GEMINI_API_KEY
                if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                    _chatMessages.value = _chatMessages.value.filter { it.id != thinkingMsgId } + ChatMessage(
                        sender = ChatSender.COACH,
                        text = "⚠️ Gemini API key is not configured yet. Please insert your GEMINI_API_KEY in the AI Studio Secrets panel."
                    )
                    _chatLoading.value = false
                    return@launch
                }

                val targetRole = _userStats.value?.targetRole ?: "Software Engineer"
                val systemInstructionText = """
                    You are an Elite AI Career Coach at APEX PLACEMENT PARTNERS.
                    Your goal is to coach developers, designers, and product managers to transition from Tier 2/3/4 standards to top-tier 1 (Google, Stripe, Netflix) standards.
                    You provide expert advice on:
                    - Resume optimization & ATS keyword alignment (focusing on metrics and outcomes over basic duties).
                    - Mock interviews: Behavioral (STAR framework) and Technical (System Design, Coding strategies).
                    - Offer negotiation & career roadmap planning.
                    The user's target role is: $targetRole.
                    Keep answers structured, clear, and actionable. Use bullet points and bold headers where appropriate.
                """.trimIndent()

                val contentsList = mutableListOf<GeminiContent>()

                _chatMessages.value
                    .filter { !it.isThinking }
                    .takeLast(10)
                    .forEach { msg ->
                        val rolePrefix = if (msg.sender == ChatSender.USER) "User: " else "Coach: "
                        contentsList.add(
                            GeminiContent(
                                parts = listOf(GeminiPart(text = rolePrefix + msg.text))
                            )
                        )
                    }

                val request = GeminiRequest(
                    contents = contentsList,
                    generationConfig = GeminiConfig(
                        temperature = 0.7f
                    ),
                    systemInstruction = GeminiContent(
                        parts = listOf(GeminiPart(text = systemInstructionText))
                    )
                )

                val response = GeminiRetrofitClient.service.generateContent(apiKey, request)
                val replyText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text

                if (!replyText.isNullOrBlank()) {
                    _chatMessages.value = _chatMessages.value.filter { it.id != thinkingMsgId } + ChatMessage(
                        sender = ChatSender.COACH,
                        text = replyText
                    )
                    repository.incrementPoints(10)
                } else {
                    _chatMessages.value = _chatMessages.value.filter { it.id != thinkingMsgId } + ChatMessage(
                        sender = ChatSender.COACH,
                        text = "I couldn't process that response right now. Please try asking again."
                    )
                }
            } catch (e: Exception) {
                _chatMessages.value = _chatMessages.value.filter { it.id != thinkingMsgId } + ChatMessage(
                    sender = ChatSender.COACH,
                    text = "Error reaching AI Coach: ${e.localizedMessage ?: "Network connection error"}. Please try again."
                )
            } finally {
                _chatLoading.value = false
            }
        }
    }

    fun clearChat() {
        _chatMessages.value = listOf(
            ChatMessage(
                sender = ChatSender.COACH,
                text = "Chat history cleared. How can I assist your career prep next?"
            )
        )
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
