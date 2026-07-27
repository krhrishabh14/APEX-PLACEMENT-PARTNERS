package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ApexDatabase
import com.example.data.local.entity.*
import com.example.data.repository.ApexRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AuthState(
    val isAuthenticated: Boolean = true,
    val userEmail: String = "s.jenkins@apexplacement.com",
    val fullName: String = "Sarah Jenkins",
    val title: String = "Vice President of Talent Acquisition",
    val company: String = "Apex Placement Partners",
    val accountType: String = "EXECUTIVE", // CANDIDATE, RECRUITER, EXECUTIVE, ENTERPRISE
    val workEmailVerified: Boolean = true,
    val identityBadgeVerified: Boolean = true,
    val securityPinSet: Boolean = true,
    val biometricEnabled: Boolean = true,
    val selectedAuthRoleFilter: String = "EXECUTIVE"
)

enum class ApexTab {
    FEED, NETWORK, JOBS, MESSAGES, PROFILE_PRIVACY, ENTERPRISE_APIS
}

class ApexViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ApexRepository

    val userProfile: StateFlow<UserProfileEntity?>
    val posts: StateFlow<List<PostEntity>>
    val jobs: StateFlow<List<JobListingEntity>>
    val savedJobs: StateFlow<List<JobListingEntity>>
    val appliedJobs: StateFlow<List<JobListingEntity>>
    val connections: StateFlow<List<ConnectionEntity>>
    val messages: StateFlow<List<MessageEntity>>
    val apiConfigs: StateFlow<List<EnterpriseApiConfigEntity>>

    // Local UI states
    private val _authState = MutableStateFlow(AuthState())
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _currentTab = MutableStateFlow(ApexTab.FEED)
    val currentTab: StateFlow<ApexTab> = _currentTab.asStateFlow()

    private val _jobSearchQuery = MutableStateFlow("")
    val jobSearchQuery: StateFlow<String> = _jobSearchQuery.asStateFlow()

    private val _selectedJobApiFilter = MutableStateFlow("ALL") // ALL, Workday, Greenhouse, Lever, Taleo
    val selectedJobApiFilter: StateFlow<String> = _selectedJobApiFilter.asStateFlow()

    private val _selectedJobDetail = MutableStateFlow<JobListingEntity?>(null)
    val selectedJobDetail: StateFlow<JobListingEntity?> = _selectedJobDetail.asStateFlow()

    private val _showCreatePostModal = MutableStateFlow(false)
    val showCreatePostModal: StateFlow<Boolean> = _showCreatePostModal.asStateFlow()

    private val _showEasyApplyModal = MutableStateFlow<JobListingEntity?>(null)
    val showEasyApplyModal: StateFlow<JobListingEntity?> = _showEasyApplyModal.asStateFlow()

    private val _showPrivacySettingsModal = MutableStateFlow(false)
    val showPrivacySettingsModal: StateFlow<Boolean> = _showPrivacySettingsModal.asStateFlow()

    private val _showAuthFlowModal = MutableStateFlow(false)
    val showAuthFlowModal: StateFlow<Boolean> = _showAuthFlowModal.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        val db = ApexDatabase.getDatabase(application)
        repository = ApexRepository(db)

        viewModelScope.launch {
            repository.seedDatabaseIfEmpty()
        }

        userProfile = repository.userProfile.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), null
        )
        posts = repository.posts.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )
        jobs = repository.jobs.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )
        savedJobs = repository.savedJobs.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )
        appliedJobs = repository.appliedJobs.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )
        connections = repository.connections.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )
        messages = repository.messages.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )
        apiConfigs = repository.apiConfigs.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )
    }

    fun selectTab(tab: ApexTab) {
        _currentTab.value = tab
    }

    fun setJobSearchQuery(query: String) {
        _jobSearchQuery.value = query
    }

    fun setJobApiFilter(filter: String) {
        _selectedJobApiFilter.value = filter
    }

    fun selectJobForDetail(job: JobListingEntity?) {
        _selectedJobDetail.value = job
    }

    fun openCreatePostModal(open: Boolean) {
        _showCreatePostModal.value = open
    }

    fun openEasyApplyModal(job: JobListingEntity?) {
        _showEasyApplyModal.value = job
    }

    fun openPrivacySettingsModal(open: Boolean) {
        _showPrivacySettingsModal.value = open
    }

    fun openAuthFlowModal(open: Boolean) {
        _showAuthFlowModal.value = open
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    // Actions
    fun togglePostLike(postId: Int, currentIsLiked: Boolean) {
        viewModelScope.launch {
            repository.toggleLike(postId, !currentIsLiked)
        }
    }

    fun createPost(content: String, category: String, visibility: String) {
        viewModelScope.launch {
            val user = userProfile.value
            val authorName = user?.fullName ?: "Sarah Jenkins"
            val authorTitle = user?.title ?: "Executive Partner"
            val authorCompany = user?.company ?: "Apex Placement Partners"
            
            val newPost = PostEntity(
                authorName = authorName,
                authorTitle = authorTitle,
                authorCompany = authorCompany,
                authorAvatarInitials = authorName.split(" ").mapNotNull { it.firstOrNull()?.toString() }.joinToString(""),
                isAuthorVerified = true,
                timestampText = "Just now",
                content = content,
                category = category,
                likesCount = 0,
                commentsCount = 0,
                repostsCount = 0,
                isLiked = false,
                visibilityLevel = visibility
            )
            repository.createPost(newPost)
            _showCreatePostModal.value = false
            _toastMessage.value = "Post published to $visibility network."
        }
    }

    fun toggleSaveJob(jobId: String, currentSaved: Boolean) {
        viewModelScope.launch {
            repository.setJobSaved(jobId, !currentSaved)
            _toastMessage.value = if (!currentSaved) "Job saved to your Apex Portfolio" else "Job removed from saved list"
        }
    }

    fun submitEasyApplication(jobId: String, note: String) {
        viewModelScope.launch {
            repository.applyForJob(jobId)
            _showEasyApplyModal.value = null
            _selectedJobDetail.value = null
            _toastMessage.value = "Application successfully submitted via Enterprise API sync!"
        }
    }

    fun respondToConnectionRequest(id: Int, accept: Boolean) {
        viewModelScope.launch {
            val newStatus = if (accept) "CONNECTED" else "DECLINED"
            repository.respondToConnection(id, newStatus)
            _toastMessage.value = if (accept) "Connection request accepted!" else "Connection request declined."
        }
    }

    fun sendDirectMessage(partnerName: String, partnerTitle: String, partnerCompany: String, text: String, isConfidential: Boolean) {
        viewModelScope.launch {
            val initials = partnerName.split(" ").mapNotNull { it.firstOrNull()?.toString() }.joinToString("")
            val newMsg = MessageEntity(
                partnerName = partnerName,
                partnerTitle = partnerTitle,
                partnerCompany = partnerCompany,
                partnerInitials = initials,
                lastMessage = text,
                timestamp = "Just now",
                unread = false,
                isConfidentialInMail = isConfidential,
                senderIsUser = true
            )
            repository.sendMessage(newMsg)
            _toastMessage.value = "Confidential InMail delivered."
        }
    }

    fun updateStealthMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateStealthMode(enabled)
            _toastMessage.value = if (enabled) "Stealth Mode Enabled: Employer hidden from profile visits" else "Stealth Mode Disabled"
        }
    }

    fun updatePlacementStatus(status: String) {
        viewModelScope.launch {
            repository.updatePlacementStatus(status)
            _toastMessage.value = "Placement status updated."
        }
    }

    fun updateProfileVisibility(visibility: String) {
        viewModelScope.launch {
            repository.updateProfileVisibility(visibility)
            _toastMessage.value = "Profile visibility set to $visibility."
        }
    }

    fun updateEnterpriseApiSync(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateEnterpriseApiSync(enabled)
            _toastMessage.value = if (enabled) "Enterprise API Sync Enabled" else "Enterprise API Sync Disabled"
        }
    }

    fun triggerApiSync(apiId: String) {
        viewModelScope.launch {
            _toastMessage.value = "Initiating $apiId Enterprise Handshake..."
            repository.triggerEnterpriseApiSync(apiId)
            _toastMessage.value = "$apiId API Sync Complete! Live placements updated."
        }
    }

    // Custom Professional Authentication Flow
    fun authenticateUser(
        email: String,
        name: String,
        title: String,
        company: String,
        role: String,
        workEmailVerify: Boolean,
        biometrics: Boolean
    ) {
        viewModelScope.launch {
            _authState.value = AuthState(
                isAuthenticated = true,
                userEmail = email,
                fullName = name,
                title = title,
                company = company,
                accountType = role,
                workEmailVerified = workEmailVerify,
                biometricEnabled = biometrics
            )

            val updatedProfile = UserProfileEntity(
                id = "default_user",
                fullName = name,
                title = title,
                company = company,
                email = email,
                accountType = role,
                isVerified = workEmailVerify,
                biometricSecurityEnabled = biometrics
            )
            repository.updateProfile(updatedProfile)
            _showAuthFlowModal.value = false
            _toastMessage.value = "Welcome, $name. Authenticated as $role via Apex Security."
        }
    }

    fun signOut() {
        _authState.value = _authState.value.copy(isAuthenticated = false)
        _showAuthFlowModal.value = true
        _toastMessage.value = "Signed out of Apex Placement Session."
    }
}
