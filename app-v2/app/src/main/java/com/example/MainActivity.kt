package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.ApexTheme
import com.example.ui.viewmodel.ApexTab
import com.example.ui.viewmodel.ApexViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ApexTheme {
                ApexAppContent()
            }
        }
    }
}

@Composable
fun ApexAppContent(viewModel: ApexViewModel = viewModel()) {
    val context = LocalContext.current

    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val posts by viewModel.posts.collectAsStateWithLifecycle()
    val jobs by viewModel.jobs.collectAsStateWithLifecycle()
    val savedJobs by viewModel.savedJobs.collectAsStateWithLifecycle()
    val appliedJobs by viewModel.appliedJobs.collectAsStateWithLifecycle()
    val connections by viewModel.connections.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val apiConfigs by viewModel.apiConfigs.collectAsStateWithLifecycle()

    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val searchQuery by viewModel.jobSearchQuery.collectAsStateWithLifecycle()
    val selectedApiFilter by viewModel.selectedJobApiFilter.collectAsStateWithLifecycle()

    val showCreatePostModal by viewModel.showCreatePostModal.collectAsStateWithLifecycle()
    val showEasyApplyModal by viewModel.showEasyApplyModal.collectAsStateWithLifecycle()
    val showAuthFlowModal by viewModel.showAuthFlowModal.collectAsStateWithLifecycle()

    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    // Show toast notifications
    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    val isStealthMode = userProfile?.isStealthModeEnabled ?: true
    val unreadMessagesCount = remember(messages) { messages.count { it.unread } }

    Scaffold(
        topBar = {
            ApexTopAppBar(
                searchQuery = searchQuery,
                onSearchQueryChange = { viewModel.setJobSearchQuery(it) },
                isStealthMode = isStealthMode,
                unreadMessagesCount = unreadMessagesCount,
                onOpenPrivacy = { viewModel.selectTab(ApexTab.PROFILE_PRIVACY) },
                onOpenAuth = { viewModel.openAuthFlowModal(true) }
            )
        },
        bottomBar = {
            ApexBottomNav(
                selectedTab = currentTab,
                onTabSelected = { viewModel.selectTab(it) },
                unreadMessagesCount = unreadMessagesCount
            )
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                ApexTab.FEED -> {
                    HomeScreen(
                        posts = posts,
                        onLikeToggle = { postId, isLiked -> viewModel.togglePostLike(postId, isLiked) },
                        onOpenCreatePost = { viewModel.openCreatePostModal(true) },
                        onOpenPrivacy = { viewModel.selectTab(ApexTab.PROFILE_PRIVACY) }
                    )
                }
                ApexTab.NETWORK -> {
                    NetworkScreen(
                        connections = connections,
                        onRespondToConnection = { id, accept -> viewModel.respondToConnectionRequest(id, accept) }
                    )
                }
                ApexTab.JOBS -> {
                    JobsBoardScreen(
                        jobs = jobs,
                        savedJobs = savedJobs,
                        appliedJobs = appliedJobs,
                        searchQuery = searchQuery,
                        selectedApiFilter = selectedApiFilter,
                        onApiFilterChange = { viewModel.setJobApiFilter(it) },
                        onSaveToggle = { jobId, saved -> viewModel.toggleSaveJob(jobId, saved) },
                        onEasyApply = { job -> viewModel.openEasyApplyModal(job) },
                        onJobClick = { job -> viewModel.openEasyApplyModal(job) }
                    )
                }
                ApexTab.MESSAGES -> {
                    MessagesScreen(
                        messages = messages,
                        onSendMessage = { name, title, company, text, isConf ->
                            viewModel.sendDirectMessage(name, title, company, text, isConf)
                        }
                    )
                }
                ApexTab.PROFILE_PRIVACY -> {
                    ProfilePrivacyScreen(
                        profile = userProfile,
                        onUpdateStealthMode = { viewModel.updateStealthMode(it) },
                        onUpdatePlacementStatus = { viewModel.updatePlacementStatus(it) },
                        onUpdateProfileVisibility = { viewModel.updateProfileVisibility(it) },
                        onUpdateEnterpriseApiSync = { viewModel.updateEnterpriseApiSync(it) },
                        onOpenAuthFlowModal = { viewModel.openAuthFlowModal(true) },
                        onSignOut = { viewModel.signOut() }
                    )
                }
                ApexTab.ENTERPRISE_APIS -> {
                    EnterpriseApisScreen(
                        configs = apiConfigs,
                        onTriggerSync = { apiId -> viewModel.triggerApiSync(apiId) }
                    )
                }
            }
        }
    }

    // Modal Dialogs
    if (showCreatePostModal) {
        CreatePostDialog(
            onDismiss = { viewModel.openCreatePostModal(false) },
            onSubmit = { content, cat, vis -> viewModel.createPost(content, cat, vis) }
        )
    }

    showEasyApplyModal?.let { job ->
        EasyApplyDialog(
            job = job,
            onDismiss = { viewModel.openEasyApplyModal(null) },
            onSubmitApplication = { jobId, note -> viewModel.submitEasyApplication(jobId, note) }
        )
    }

    if (showAuthFlowModal) {
        AuthDialog(
            currentName = userProfile?.fullName ?: "Sarah Jenkins",
            currentTitle = userProfile?.title ?: "Vice President of Talent Acquisition",
            currentCompany = userProfile?.company ?: "Apex Placement Partners",
            currentEmail = userProfile?.email ?: "s.jenkins@apexplacement.com",
            onDismiss = { viewModel.openAuthFlowModal(false) },
            onAuthenticate = { email, name, title, company, role, workVerify, bio ->
                viewModel.authenticateUser(email, name, title, company, role, workVerify, bio)
            }
        )
    }
}
