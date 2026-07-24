package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme

// --- Color Palette Constants for Premium Dark Tech Aesthetic ---
val DarkBackground = Color(0xFF0F111A)
val SurfaceCard = Color(0xFF161925)
val SurfaceCardPressed = Color(0xFF222638)
val NeonCyan = Color(0xFF00F0FF)
val NeonTeal = Color(0xFF00E676)
val NeonPurple = Color(0xFFB388FF)
val WarningCoral = Color(0xFFFF5252)
val TextPrimary = Color(0xFFECEFF1)
val TextSecondary = Color(0xFF90A4AE)
val AccentGold = Color(0xFFFFD700)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Initialize Notification Channel for FCM job alerts
        com.example.notifications.NotificationHelper.createNotificationChannel(this)

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }
        
        // Initialize Room Database and Repository
        val database = AppDatabase.getDatabase(this)
        val repository = CareerRepository(database.careerDao())
        
        setContent {
            MyApplicationTheme(darkTheme = true, dynamicColor = false) {
                val viewModel: CareerViewModel = viewModel(
                    factory = CareerViewModelFactory(repository)
                )
                ApexPlacementApp(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ApexPlacementApp(viewModel: CareerViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val userStats by viewModel.userStats.collectAsStateWithLifecycle()
    val completedSteps by viewModel.completedStepIds.collectAsStateWithLifecycle()
    val context = LocalContext.current
    
    var showProfileDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            ApexBottomNavigation(
                currentScreen = currentScreen,
                onScreenSelected = { viewModel.setScreen(it) }
            )
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // App Bar / Top Header
            ApexHeader(
                stats = userStats,
                onProfileClick = { showProfileDialog = true }
            )

            Divider(color = Color(0xFF1E2235), thickness = 1.dp)

            // Screen Content Area with animated transitions
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
                    },
                    label = "ScreenTransition"
                ) { targetScreen ->
                    when (targetScreen) {
                        Screen.DASHBOARD -> DashboardScreen(
                            viewModel = viewModel,
                            stats = userStats,
                            completedStepsCount = completedSteps.size
                        )
                        Screen.ROADMAPS -> RoadmapsScreen(
                            viewModel = viewModel,
                            completedSteps = completedSteps
                        )
                        Screen.COURSES -> CoursesScreen(
                            viewModel = viewModel
                        )
                        Screen.RESUME_OPTIMIZER -> ResumeOptimizerScreen(
                            viewModel = viewModel
                        )
                        Screen.PEERS_JOBS -> PeersAndJobsScreen(
                            viewModel = viewModel
                        )
                    }
                }
            }
        }
    }

    // Profile Edit Dialog
    if (showProfileDialog && userStats != null) {
        ProfileEditDialog(
            currentStats = userStats!!,
            onDismiss = { showProfileDialog = false },
            onSave = { name, role ->
                viewModel.updateUserProfile(name, role)
                showProfileDialog = false
                Toast.makeText(context, "Profile updated!", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

// --- Header Component ---
@Composable
fun ApexHeader(
    stats: UserStats?,
    onProfileClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "APEX PLACEMENT PARTNERS",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp,
                    fontFamily = FontFamily.SansSerif
                ),
                color = NeonCyan
            )
            Text(
                text = "TIER 2/3/4 TO TIER 1 ACCELERATOR",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                ),
                color = TextSecondary
            )
        }

        // Profile Button / Tier Indicator
        stats?.let {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF1E2235))
                    .clickable { onProfileClick() }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(
                            when (it.currentTier) {
                                1 -> NeonTeal
                                2 -> NeonPurple
                                else -> WarningCoral
                            }
                        )
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Tier ${it.currentTier}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    ),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit profile",
                    tint = TextSecondary,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

// --- Bottom Navigation Component ---
@Composable
fun ApexBottomNavigation(
    currentScreen: Screen,
    onScreenSelected: (Screen) -> Unit
) {
    NavigationBar(
        containerColor = SurfaceCard,
        contentColor = TextPrimary,
        tonalElevation = 8.dp,
        modifier = Modifier.navigationBarsPadding()
    ) {
        val items = listOf(
            NavigationItem(Screen.DASHBOARD, "Hub", Icons.Default.Home),
            NavigationItem(Screen.ROADMAPS, "Paths", Icons.Default.TrendingUp),
            NavigationItem(Screen.COURSES, "Academy", Icons.Default.School),
            NavigationItem(Screen.RESUME_OPTIMIZER, "AI Resume", Icons.Default.AutoAwesome),
            NavigationItem(Screen.PEERS_JOBS, "Jobs & Peers", Icons.Default.Group)
        )

        items.forEach { item ->
            val selected = currentScreen == item.screen
            NavigationBarItem(
                selected = selected,
                onClick = { onScreenSelected(item.screen) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = if (selected) NeonCyan else TextSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                        ),
                        color = if (selected) NeonCyan else TextSecondary,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = Color(0xFF1E2235)
                ),
                modifier = Modifier.testTag("nav_btn_${item.screen.name.lowercase()}")
            )
        }
    }
}

data class NavigationItem(val screen: Screen, val label: String, val icon: ImageVector)

// --- Dialog for Profile Edit ---
@Composable
fun ProfileEditDialog(
    currentStats: UserStats,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(currentStats.fullName) }
    var role by remember { mutableStateOf(currentStats.targetRole) }
    val roles = listOf("Software Engineer", "Product Manager", "Data Analyst")
    var dropdownExpanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, Color(0xFF1E2235)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Edit Accelerator Profile",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = NeonCyan
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name", color = TextSecondary) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = Color(0xFF1E2235)
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
                )

                Spacer(modifier = Modifier.height(16.dp))

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = role,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Target Role", color = TextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = Color(0xFF1E2235)
                        ),
                        trailingIcon = {
                            IconButton(onClick = { dropdownExpanded = !dropdownExpanded }) {
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Expand role list",
                                    tint = NeonCyan
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth().clickable { dropdownExpanded = true }
                    )

                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false },
                        modifier = Modifier.background(SurfaceCard)
                    ) {
                        roles.forEach { r ->
                            DropdownMenuItem(
                                text = { Text(r, color = TextPrimary) },
                                onClick = {
                                    role = r
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = TextSecondary)
                    }
                    Button(
                        onClick = { onSave(name, role) },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("save_profile_button")
                    ) {
                        Text("Save Changes", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// --- Tab 1: Dashboard Hub ---
@Composable
fun DashboardScreen(
    viewModel: CareerViewModel,
    stats: UserStats?,
    completedStepsCount: Int
) {
    val scrollState = rememberScrollState()
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
    ) {
        // Welcome and Streak Header Card
        item {
            stats?.let { s ->
                DashboardWelcomeCard(s)
            }
        }

        // Circular Acceleration Meter
        item {
            stats?.let { s ->
                CircularProgressMeter(s, completedStepsCount)
            }
        }

        // Quick Stats row
        item {
            stats?.let { s ->
                QuickStatsRow(s, completedStepsCount, viewModel)
            }
        }

        // Elite Recruiting Mission Alert
        item {
            ExecutiveMissionAlert()
        }

        // Quick Training Action Card
        item {
            QuickLaunchCard(viewModel)
        }
    }
}

@Composable
fun DashboardWelcomeCard(stats: UserStats) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = BorderStroke(1.dp, Color(0xFF1E2235))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Welcome Back,",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Text(
                    text = stats.fullName,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Text(
                    text = "Targeting: ${stats.targetRole}",
                    style = MaterialTheme.typography.bodySmall,
                    color = NeonCyan,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Streak Fire badge
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF261D1A))
                    .border(1.dp, WarningCoral.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = "Streak count",
                    tint = WarningCoral,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = "${stats.dailyStreak} Days",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = WarningCoral
                )
            }
        }
    }
}

@Composable
fun CircularProgressMeter(stats: UserStats, completedSteps: Int) {
    // Determine tier threshold and percentage
    // Tier 3 starts at 0, Tier 2 unlocked at 500, Tier 1 unlocked at 1000. Maximum target 1200.
    val maxPoints = 1200f
    val progressFraction = (stats.points / maxPoints).coerceIn(0f, 1f)
    
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction,
        animationSpec = tween(1200, easing = FastOutSlowInEasing),
        label = "ProgressAnimation"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = BorderStroke(1.dp, Color(0xFF1E2235))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Career Acceleration Meter",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(16.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(160.dp)
            ) {
                // Background Track
                CircularProgressIndicator(
                    progress = 1f,
                    color = Color(0xFF1E2235),
                    strokeWidth = 14.dp,
                    modifier = Modifier.fillMaxSize()
                )
                // Glowing Progress Fill
                CircularProgressIndicator(
                    progress = animatedProgress,
                    color = if (stats.currentTier == 1) NeonTeal else if (stats.currentTier == 2) NeonPurple else NeonCyan,
                    strokeWidth = 14.dp,
                    modifier = Modifier.fillMaxSize()
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${stats.points} XP",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                        color = TextPrimary
                    )
                    Text(
                        text = "Tier ${stats.currentTier} Ready",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (stats.currentTier == 1) NeonTeal else if (stats.currentTier == 2) NeonPurple else NeonCyan
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Progress Milestones Subtitle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("TIER 3", style = MaterialTheme.typography.labelSmall, color = WarningCoral)
                    Text("Core Prep", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
                Icon(Icons.Default.ArrowForward, "to", tint = TextSecondary, modifier = Modifier.size(14.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("TIER 2", style = MaterialTheme.typography.labelSmall, color = NeonPurple)
                    Text("Mid-Market (500)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
                Icon(Icons.Default.ArrowForward, "to", tint = TextSecondary, modifier = Modifier.size(14.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text("TIER 1", style = MaterialTheme.typography.labelSmall, color = NeonTeal)
                    Text("Elite (1000+)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }
        }
    }
}

@Composable
fun QuickStatsRow(
    stats: UserStats,
    completedCount: Int,
    viewModel: CareerViewModel
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Completed milestones card
        Card(
            modifier = Modifier
                .weight(1f)
                .clickable { viewModel.setScreen(Screen.ROADMAPS) },
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, Color(0xFF1E2235))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Icon(Icons.Default.TaskAlt, "Milestones", tint = NeonTeal, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text("${completedCount} Finished", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                Text("Roadmap Steps", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
        }

        // Active path card
        Card(
            modifier = Modifier
                .weight(1f)
                .clickable { viewModel.setScreen(Screen.ROADMAPS) },
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, Color(0xFF1E2235))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Icon(Icons.Default.Map, "Path", tint = NeonCyan, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.height(8.dp))
                val pathId by viewModel.selectedPathId.collectAsStateWithLifecycle()
                Text(
                    text = pathId.uppercase(),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Text("Active Pathway", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
        }
    }
}

@Composable
fun ExecutiveMissionAlert() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131B2D)),
        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Mission Alert",
                tint = NeonCyan,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "THE APEX FORMULA",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                    color = NeonCyan
                )
                Text(
                    text = "We train Tier 2/3/4 talent to execute at the same standard as top 1% Tier 1 engineering graduates. Master communication storytelling, ATS framing, and scalability, and level up today.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary
                )
            }
        }
    }
}

@Composable
fun QuickLaunchCard(viewModel: CareerViewModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = BorderStroke(1.dp, Color(0xFF1E2235))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Next Recommended Action",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Scan your professional profile with our automated recruiter algorithm in AI Resume to discover what ATS barriers are keeping you from Tier 1 interviews.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { viewModel.setScreen(Screen.RESUME_OPTIMIZER) },
                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth().testTag("dash_quick_action_btn")
            ) {
                Icon(Icons.Default.AutoAwesome, "AI", tint = Color.Black, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Open AI Resume Scan", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// --- Tab 2: Roadmaps Screen ---
@Composable
fun RoadmapsScreen(
    viewModel: CareerViewModel,
    completedSteps: Set<String>
) {
    val selectedPathId by viewModel.selectedPathId.collectAsStateWithLifecycle()
    val careerPath = CareerDataProvider.paths.find { it.id == selectedPathId } ?: CareerDataProvider.paths.first()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Accelerator Roadmaps",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = NeonCyan
        )
        Text(
            text = "Select your target specialty. Check off steps to increase your Placement Score and unlock Tier levels.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Path Switcher Rows
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CareerDataProvider.paths.forEach { path ->
                val active = path.id == selectedPathId
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) NeonCyan else Color(0xFF1E2235))
                        .clickable { viewModel.selectPath(path.id) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = path.id.uppercase(),
                        color = if (active) Color.Black else TextPrimary,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        // Active Path Header details
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131B2D)),
            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(careerPath.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(careerPath.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }

        // List of steps
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(careerPath.steps) { step ->
                val isDone = completedSteps.contains(step.id)
                RoadmapStepCard(step = step, isDone = isDone, onToggle = { viewModel.toggleStep(step.id) })
            }
        }
    }
}

@Composable
fun RoadmapStepCard(
    step: RoadmapStep,
    isDone: Boolean,
    onToggle: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDone) Color(0xFF101C1A) else SurfaceCard
        ),
        border = BorderStroke(
            1.dp,
            if (isDone) NeonTeal.copy(alpha = 0.5f) else Color(0xFF1E2235)
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Checkbox(
                        checked = isDone,
                        onCheckedChange = { onToggle() },
                        colors = CheckboxDefaults.colors(
                            checkedColor = NeonTeal,
                            uncheckedColor = TextSecondary
                        ),
                        modifier = Modifier.testTag("step_check_${step.id}")
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = step.title,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                textDecoration = if (isDone) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                            ),
                            color = if (isDone) TextSecondary else TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF1E2235))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    step.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonCyan
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "+${step.points} XP",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isDone) NeonTeal else NeonPurple
                            )
                        }
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand description",
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                Divider(color = Color(0xFF1E2235).copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = step.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Placement Impact: Understanding this step transitions you from standard Tier 3 execution to professional Tier 1 design. It directly affects ATS screening accuracy and live interviewer evaluations.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
    }
}

// --- Tab 3: Academy Courses Screen ---
@Composable
fun CoursesScreen(
    viewModel: CareerViewModel
) {
    var selectedCourseIdForQuiz by remember { mutableStateOf<String?>(null) }
    val selectedCourse = CareerDataProvider.courses.find { it.id == selectedCourseIdForQuiz }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "In-House Curriculums",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = NeonCyan
        )
        Text(
            text = "Curated syllabus created by Tier 1 leaders from Netflix, Google, and Stripe. Complete course quizzes to claim XP bonuses.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(CareerDataProvider.courses) { course ->
                CourseCard(
                    course = course,
                    onQuizLaunch = { selectedCourseIdForQuiz = course.id }
                )
            }
            
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Syllabus Resources & Tooling Guides", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
            }

            item {
                ResourceGuideItem("1. Big-Tech ATS Optimization Rules (.PDF)", "Verified checklist used by recruiters to clear resumes in 6 seconds.")
            }
            item {
                ResourceGuideItem("2. Elite System Design Blueprint Diagram", "Reference template for scalable distributed architectures.")
            }
            item {
                ResourceGuideItem("3. Career Storyboard Framework STAR Guide", "Blank template to wireframe behavioral mock interview answers.")
            }
        }
    }

    if (selectedCourse != null) {
        AcademyQuizDialog(
            course = selectedCourse,
            onDismiss = { selectedCourseIdForQuiz = null },
            onQuizPassed = {
                viewModel.awardCoursePoints(selectedCourse.id, selectedCourse.pointsAwarded)
                selectedCourseIdForQuiz = null
                Toast.makeText(context, "Congratulations! Earned +${selectedCourse.pointsAwarded} XP", Toast.LENGTH_LONG).show()
            }
        )
    }
}

@Composable
fun CourseCard(
    course: Course,
    onQuizLaunch: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = BorderStroke(1.dp, Color(0xFF1E2235))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = course.title,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = "Instructor: ${course.instructor}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(NeonPurple.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(course.badge, style = MaterialTheme.typography.labelSmall, color = NeonPurple)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { expanded = !expanded },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = if (expanded) "Hide Modules" else "View Modules (${course.modules.size})",
                        color = NeonCyan,
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                Button(
                    onClick = onQuizLaunch,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonTeal),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("launch_quiz_${course.id}")
                ) {
                    Text("Take Quiz (+${course.pointsAwarded} XP)", color = Color.Black, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                }
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(10.dp))
                Divider(color = Color(0xFF1E2235).copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(8.dp))
                course.modules.forEach { mod ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(mod.title, style = MaterialTheme.typography.bodySmall, color = TextPrimary, modifier = Modifier.weight(1f))
                        Text(mod.duration, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
fun ResourceGuideItem(title: String, subtitle: String) {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                Toast.makeText(context, "Downloading guide: $title to your files", Toast.LENGTH_SHORT).show()
            },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = BorderStroke(1.dp, Color(0xFF1E2235).copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Download, "Download", tint = NeonCyan, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
        }
    }
}

@Composable
fun AcademyQuizDialog(
    course: Course,
    onDismiss: () -> Unit,
    onQuizPassed: () -> Unit
) {
    // Generate an interactive question based on the course
    val question = when (course.id) {
        "c_soft" -> "When writing a technical Design RFC for alignment, which approach is preferred to satisfy stakeholders?"
        "c_resume" -> "Which phrase demonstrates professional 'Tier 1' metrics-driven project framing?"
        else -> "What is the primary benefit of system database sharding at scale?"
    }

    val answers = when (course.id) {
        "c_soft" -> listOf(
            "Drafting a code file immediately and asking developers to read it without explanations",
            "Presenting an RFC highlighting problem definition, architectural trade-offs, and clear scaling metrics to build consensus",
            "Leaving decisions entirely up to manager feedback during live developer meetings"
        )
        "c_resume" -> listOf(
            "Created a simple React application and added CSS stylings",
            "Maintained and updated a portal module, which had various files",
            "Refactored state layer on legacy dashboard, lowering API request overhead by 40% for 10k+ daily concurrent users"
        )
        else -> listOf(
            "Reduces database compile-time errors in local debuggers",
            "Horizontal partitioning of data across multiple database instances to isolate bottlenecks and scale load limiters",
            "Automatically backups all files to local secondary external hard drives"
        )
    }

    val correctAnswerIndex = when (course.id) {
        "c_soft" -> 1
        "c_resume" -> 2
        else -> 1
    }

    var selectedAnswerIndex by remember { mutableStateOf<Int?>(null) }
    var quizSubmitted by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, Color(0xFF1E2235)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = "Placement Academy Evaluation",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                    color = NeonCyan
                )
                Text(
                    text = course.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = question,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))

                answers.forEachIndexed { idx, answer ->
                    val isSelected = selectedAnswerIndex == idx
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isSelected) Color(0xFF1E2235) else Color.Transparent
                            )
                            .border(
                                1.dp,
                                if (isSelected) NeonCyan else Color(0xFF1E2235).copy(alpha = 0.5f),
                                RoundedCornerShape(8.dp)
                            )
                            .clickable {
                                if (!quizSubmitted) {
                                    selectedAnswerIndex = idx
                                }
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = {
                                if (!quizSubmitted) {
                                    selectedAnswerIndex = idx
                                }
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = NeonCyan,
                                unselectedColor = TextSecondary
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(answer, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (quizSubmitted) {
                    val correct = selectedAnswerIndex == correctAnswerIndex
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (correct) Color(0xFF102A1A) else Color(0xFF2E1A1A)
                            )
                            .border(
                                1.dp,
                                if (correct) NeonTeal else WarningCoral,
                                RoundedCornerShape(8.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(
                                text = if (correct) "EVALUATION PASSED!" else "EVALUATION FAILED",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (correct) NeonTeal else WarningCoral
                            )
                            Text(
                                text = if (correct) "Excellent alignment! Your conceptual response meets Tier 1 elite recruiting criteria."
                                else "Incorrect. Review the course syllabus to understand outcome-based technical storytelling.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Close", color = TextSecondary)
                    }

                    if (!quizSubmitted) {
                        Button(
                            onClick = {
                                if (selectedAnswerIndex != null) {
                                    quizSubmitted = true
                                } else {
                                    Toast.makeText(context, "Select an answer!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("submit_quiz_button")
                        ) {
                            Text("Submit Answer", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        val correct = selectedAnswerIndex == correctAnswerIndex
                        if (correct) {
                            Button(
                                onClick = onQuizPassed,
                                colors = ButtonDefaults.buttonColors(containerColor = NeonTeal),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Claim +${course.pointsAwarded} XP", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = {
                                    quizSubmitted = false
                                    selectedAnswerIndex = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = WarningCoral),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Retry Quiz", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Tab 4: AI Resume Optimizer Screen (Gemini Powered!) ---
@Composable
fun ResumeOptimizerScreen(
    viewModel: CareerViewModel
) {
    val resume by viewModel.resumeInput.collectAsStateWithLifecycle()
    val targetRole by viewModel.targetRoleInput.collectAsStateWithLifecycle()
    val geminiResult by viewModel.geminiResult.collectAsStateWithLifecycle()
    val loading by viewModel.geminiLoading.collectAsStateWithLifecycle()
    val error by viewModel.geminiError.collectAsStateWithLifecycle()
    val savedFeedback by viewModel.savedFeedback.collectAsStateWithLifecycle()

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "AI Recruiter & Resume Optimizer",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = NeonCyan
        )
        Text(
            text = "Powered by Gemini 3.5 Flash. Paste your raw experience summary, and get immediate high-tier framing reframes that pass ATS and wow recruiters.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Text Input Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    border = BorderStroke(1.dp, Color(0xFF1E2235))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Enter Role & Experience Details",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = targetRole,
                            onValueChange = { viewModel.targetRoleInput.value = it },
                            label = { Text("Target Placement Role (e.g. Stripe Software Engineer)", color = TextSecondary) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = Color(0xFF1E2235)
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("target_role_field")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = resume,
                            onValueChange = { viewModel.resumeInput.value = it },
                            label = { Text("Paste project draft or current bullet points", color = TextSecondary) },
                            placeholder = { Text("e.g., 'I was a developer at a local firm. I made a website and added databases.'", color = TextSecondary.copy(alpha = 0.5f)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = Color(0xFF1E2235)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .testTag("resume_input_field")
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        if (loading) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = NeonPurple)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Gemini AI Reviewing and Reframing...", style = MaterialTheme.typography.labelSmall, color = NeonPurple)
                                }
                            }
                        } else {
                            Button(
                                onClick = { viewModel.optimizeResume() },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().testTag("run_optimization_btn")
                            ) {
                                Icon(Icons.Default.AutoAwesome, "Optimize")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Optimize Experience Draft", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }

                        error?.let { err ->
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = err,
                                color = WarningCoral,
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Results Card (Animated presence)
            item {
                AnimatedVisibility(
                    visible = geminiResult != null,
                    enter = slideInVertically() + fadeIn(),
                    exit = slideOutVertically() + fadeOut()
                ) {
                    geminiResult?.let { res ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF131B2D)),
                            border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        "RECRUITER AUDIT REPORT",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                                        color = NeonPurple
                                    )
                                    IconButton(onClick = { viewModel.clearFeedbackResult() }) {
                                        Icon(Icons.Default.Close, "Clear", tint = TextSecondary, modifier = Modifier.size(16.dp))
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                
                                Text(
                                    text = res,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            // Historical saved feedback from Room database
            if (savedFeedback.isNotEmpty()) {
                item {
                    Text(
                        "Saved Recruiter Scans",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }

                items(savedFeedback) { audit ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        border = BorderStroke(1.dp, Color(0xFF1E2235))
                    ) {
                        var isExpanded by remember { mutableStateOf(false) }
                        
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "Role: ${audit.targetRole}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = NeonCyan,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "Original: \"${audit.resumeSummary}\"",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Row {
                                    IconButton(onClick = { isExpanded = !isExpanded }) {
                                        Icon(
                                            imageVector = if (isExpanded) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                            contentDescription = "Toggle view",
                                            tint = TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(onClick = { viewModel.deleteFeedback(audit.id) }) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete from history",
                                            tint = WarningCoral.copy(alpha = 0.7f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            if (isExpanded) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Divider(color = Color(0xFF1E2235).copy(alpha = 0.5f))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = audit.feedbackText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Tab 5: Peers, FCM Job Alerts and Job Board Screen ---
@Composable
fun PeersAndJobsScreen(
    viewModel: CareerViewModel
) {
    val bookmarkedJobs by viewModel.bookmarkedJobs.collectAsStateWithLifecycle()
    val activePathId by viewModel.selectedPathId.collectAsStateWithLifecycle()
    val jobAlertsEnabled by viewModel.jobAlertsEnabled.collectAsStateWithLifecycle()
    val jobAlertNotifications by viewModel.jobAlertNotifications.collectAsStateWithLifecycle()
    val fcmToken by viewModel.fcmToken.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val unreadCount = jobAlertNotifications.count { !it.isRead }
    
    // Filter jobs based on selected specialty path
    val filteredJobs = CareerDataProvider.jobs.filter { job ->
        if (activePathId == "swe") {
            job.jobId == "job_stripe" || job.jobId == "job_uber"
        } else if (activePathId == "pm") {
            job.jobId == "job_google"
        } else {
            job.jobId == "job_coinbase"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Ecosystem & Placements",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = NeonCyan
        )
        Text(
            text = "Real-time FCM job alert engine, peer cohorts, and matched placement openings.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.weight(1f)
        ) {
            // 1. Firebase Cloud Messaging Real-Time Job Alert Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = "FCM Job Alerts",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Firebase Real-Time Job Alerts",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = if (jobAlertsEnabled) "Topic: 'jobs_tier1' • Push Active" else "Job Alerts Disabled",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (jobAlertsEnabled) NeonTeal else WarningCoral
                                    )
                                }
                            }

                            Switch(
                                checked = jobAlertsEnabled,
                                onCheckedChange = { viewModel.toggleJobAlerts(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.Black,
                                    checkedTrackColor = NeonCyan
                                ),
                                modifier = Modifier.testTag("fcm_alert_toggle")
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        
                        Text(
                            text = "Receive instant system push notifications when Tier 1 companies post openings matching your ATS criteria.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { viewModel.triggerTestFcmAlert(context) },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("trigger_fcm_alert_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.FlashOn,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Simulate Incoming FCM Real-Time Push Alert",
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            // 2. Real-Time Job Alert Feed / Notification History
            if (jobAlertNotifications.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Real-Time Job Notification Feed",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            if (unreadCount > 0) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(WarningCoral)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "$unreadCount NEW",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        TextButton(onClick = { viewModel.clearAllNotifications() }) {
                            Text("Clear Feed", color = WarningCoral.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                items(jobAlertNotifications) { alert ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (alert.isRead) SurfaceCard else Color(0xFF1E2438)
                        ),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (!alert.isRead) NeonCyan.copy(alpha = 0.6f) else Color(0xFF1E2235)
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = alert.title,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = TextPrimary
                                        )
                                    }
                                    Text(
                                        text = "${alert.company} • ${alert.location} • ${alert.salary}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (!alert.isRead) {
                                        IconButton(onClick = { viewModel.markNotificationRead(alert.id) }) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = "Mark Read",
                                                tint = NeonTeal,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    IconButton(onClick = { viewModel.deleteNotification(alert.id) }) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete Alert",
                                            tint = TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(NeonCyan.copy(alpha = 0.15f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "ATS Match: ${alert.atsScore}%",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = NeonCyan
                                    )
                                }

                                val timeStr = java.text.SimpleDateFormat("hh:mm a, MMM dd", java.util.Locale.getDefault()).format(java.util.Date(alert.timestamp))
                                Text(
                                    text = "Received $timeStr",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = TextSecondary.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }

            // 3. Peer Group Cohorts
            item {
                Text("Your Accelerator Peer Cohort", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    border = BorderStroke(1.dp, Color(0xFF1E2235))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        CareerDataProvider.peers.forEachIndexed { idx, peer ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.GroupWork, "Squad", tint = NeonCyan, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(peer.first, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                        Text(peer.second, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFF1E2235))
                                        .clickable { }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("JOIN", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = NeonCyan)
                                }
                            }
                            if (idx < CareerDataProvider.peers.size - 1) {
                                Divider(color = Color(0xFF1E2235).copy(alpha = 0.5f))
                            }
                        }
                    }
                }
            }

            // 4. Target Job Openings list
            item {
                Text("Matched Tier 1 Placements (${filteredJobs.size})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
            }

            items(filteredJobs) { job ->
                val isBookmarked = bookmarkedJobs.any { it.jobId == job.jobId }
                JobPlacementCard(
                    job = job,
                    isBookmarked = isBookmarked,
                    onBookmarkToggle = { viewModel.toggleJobBookmark(job) }
                )
            }
        }
    }
}

@Composable
fun JobPlacementCard(
    job: BookmarkedJob,
    isBookmarked: Boolean,
    onBookmarkToggle: () -> Unit
) {
    val context = LocalContext.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = BorderStroke(1.dp, Color(0xFF1E2235))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(job.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                    Text("${job.company} • ${job.location}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
                IconButton(onClick = onBookmarkToggle) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = "Bookmark",
                        tint = if (isBookmarked) AccentGold else TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ATS Score indicator
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                when {
                                    job.atsScore >= 80 -> NeonTeal.copy(alpha = 0.15f)
                                    job.atsScore >= 60 -> AccentGold.copy(alpha = 0.15f)
                                    else -> WarningCoral.copy(alpha = 0.15f)
                                }
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "ATS Match: ${job.atsScore}%",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = when {
                                job.atsScore >= 80 -> NeonTeal
                                job.atsScore >= 60 -> AccentGold
                                else -> WarningCoral
                            }
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(job.salary, style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                }

                Button(
                    onClick = {
                        if (job.atsScore < 75) {
                            Toast.makeText(context, "Placement Alert: Your ATS match is under 75%. Reframe your resume summary in AI Resume to secure this placement!", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(context, "Directing to Stripe Placement Portal... Good luck!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (job.atsScore >= 75) NeonCyan else Color(0xFF1E2235)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("apply_job_${job.jobId}")
                ) {
                    Text(
                        text = if (job.atsScore >= 75) "Apply Now" else "Audit Resume",
                        color = if (job.atsScore >= 75) Color.Black else TextPrimary,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            // Tags row
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                job.tags.split(",").forEach { tag ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF1E2235))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(tag, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
            }
        }
    }
}
