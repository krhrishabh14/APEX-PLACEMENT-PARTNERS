package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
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
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import com.example.data.*
import com.example.ui.*
import com.example.utils.ResumePdfExporter
import com.example.ui.theme.MyApplicationTheme

// --- Color Palette Constants (Clean Light Theme with Pure Gold Accents) ---
val DarkBackground = Color(0xFFFFFFFF)        // Pure White Background
val SurfaceCard = Color(0xFFF8F9FA)           // Clean off-white surface card
val SurfaceCardPressed = Color(0xFFF1F3F5)    // Card pressed state
val SurfaceBorder = Color(0xFFE5E7EB)         // Light border

val NeonCyan = Color(0xFFD89A20)              // Gold Highlight
val NeonTeal = Color(0xFF10B981)              // Green Success Accent
val NeonPurple = Color(0xFF8B5CF6)            // Purple Accent
val WarningCoral = Color(0xFFEF4444)          // Alert Red
val TextPrimary = Color(0xFF111827)           // Black / Charcoal Text
val TextSecondary = Color(0xFF4B5563)         // Secondary Gray Text
val AccentGold = Color(0xFFD89A20)            // Pure Gold Accent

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
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    val activeUser by viewModel.activeUser.collectAsStateWithLifecycle()
    val savedAccounts by viewModel.savedAccounts.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val context = LocalContext.current
    
    var showProfileDialog by remember { mutableStateOf(false) }
    var showSplashScreen by remember { mutableStateOf(true) }

    Box(modifier = Modifier.fillMaxSize()) {
        if (!isLoggedIn) {
            // Full Screen Signup & Login Page
            AuthScreen(
                viewModel = viewModel,
                authError = authError,
                onLogin = { email, pass ->
                    val success = viewModel.login(email, pass)
                    if (success) {
                        Toast.makeText(context, "Welcome back to Apex Placement!", Toast.LENGTH_SHORT).show()
                    }
                },
                onSignup = { name, email, pass, role ->
                    val success = viewModel.signup(name, email, pass, role)
                    if (success) {
                        Toast.makeText(context, "Account created successfully!", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        } else {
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
                    // App Bar / Top Header - Only on Homepage
                    if (currentScreen == Screen.DASHBOARD) {
                        ApexHeader(
                            stats = userStats,
                            activeUser = activeUser,
                            onProfileClick = { showProfileDialog = true },
                            onLogoClick = { showSplashScreen = true }
                        )

                        Divider(color = SurfaceBorder, thickness = 1.dp)
                    }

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
                                Screen.AI_COACH -> AiCoachScreen(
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

            // Profile, Settings, and Switch User Dialog
            if (showProfileDialog) {
                ProfileAndSettingsDialog(
                    activeUser = activeUser,
                    userStats = userStats,
                    savedAccounts = savedAccounts,
                    viewModel = viewModel,
                    onDismiss = { showProfileDialog = false },
                    onSaveProfile = { name, email, phone, location, desig, role ->
                        viewModel.updateFullUserProfile(name, email, phone, location, desig, role)
                        showProfileDialog = false
                        Toast.makeText(context, "Profile updated!", Toast.LENGTH_SHORT).show()
                    },
                    onSwitchUser = { account ->
                        viewModel.switchActiveUser(account)
                        showProfileDialog = false
                        Toast.makeText(context, "Switched to account: ${account.fullName}", Toast.LENGTH_SHORT).show()
                    },
                    onLogoutAndAddAccount = {
                        viewModel.logout()
                        showProfileDialog = false
                        Toast.makeText(context, "Logged out", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }

        // App Opening Animated Splash Screen Overlay
        AnimatedVisibility(
            visible = showSplashScreen,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ) + fadeIn(animationSpec = tween(400)),
            exit = slideOutVertically(
                targetOffsetY = { -it },
                animationSpec = tween(400, easing = FastOutLinearInEasing)
            ) + fadeOut(animationSpec = tween(400))
        ) {
            SplashScreenOverlay(
                onDismiss = { showSplashScreen = false }
            )
        }
    }
}

// --- Header Component ---
@Composable
fun ApexHeader(
    stats: UserStats?,
    activeUser: UserAccount?,
    onProfileClick: () -> Unit,
    onLogoClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clickable(enabled = onLogoClick != null) { onLogoClick?.invoke() },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White)
                    .border(1.dp, Color(0xFFD89A20).copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_apex_logo),
                    contentDescription = "Apex Placement Partners Gold Logo",
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Text(
                    text = "APEX PLACEMENT PARTNERS",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.2.sp,
                        fontFamily = FontFamily.SansSerif
                    ),
                    color = TextPrimary
                )
                Text(
                    text = "TIER 2/3/4 TO TIER 1 ACCELERATOR",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    ),
                    color = Color(0xFFD89A20)
                )
            }
        }

        // Profile Button / User Switcher Button on Homepage
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(SurfaceCard)
                .border(1.dp, Color(0xFFD89A20).copy(alpha = 0.6f), RoundedCornerShape(24.dp))
                .clickable { onProfileClick() }
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .testTag("homepage_profile_button"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFD89A20)),
                contentAlignment = Alignment.Center
            ) {
                val initials = activeUser?.fullName?.split(" ")
                    ?.mapNotNull { it.firstOrNull()?.toString() }
                    ?.take(2)?.joinToString("") ?: "P"
                Text(
                    text = initials,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
                    color = Color.Black
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = activeUser?.fullName?.substringBefore(" ") ?: "Profile",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Tier ${stats?.currentTier ?: 3}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = Color(0xFFD89A20)
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Default.SwitchAccount,
                contentDescription = "Switch User / Settings",
                tint = Color(0xFFD89A20),
                modifier = Modifier.size(16.dp)
            )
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
            NavigationItem(Screen.PEERS_JOBS, "Job", icon = Icons.Default.Work),
            NavigationItem(Screen.COURSES, "Courses", icon = Icons.Default.School),
            NavigationItem(Screen.DASHBOARD, "Home", drawableRes = R.drawable.ic_apex_logo),
            NavigationItem(Screen.RESUME_OPTIMIZER, "Resume & CV", icon = Icons.Default.Description),
            NavigationItem(Screen.AI_COACH, "AI Coach", icon = Icons.Default.SmartToy)
        )

        items.forEach { item ->
            val selected = currentScreen == item.screen
            NavigationBarItem(
                selected = selected,
                onClick = { onScreenSelected(item.screen) },
                icon = {
                    if (item.drawableRes != null) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(if (selected) Color(0xFFD89A20).copy(alpha = 0.25f) else Color.Transparent)
                                .border(
                                    1.dp,
                                    if (selected) Color(0xFFD89A20) else Color.Transparent,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = item.drawableRes),
                                contentDescription = item.label,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    } else if (item.icon != null) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = if (selected) NeonCyan else TextSecondary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                label = {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                        ),
                        color = if (selected) (if (item.drawableRes != null) Color(0xFFD89A20) else NeonCyan) else TextSecondary,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = SurfaceCardPressed
                ),
                modifier = Modifier.testTag("nav_btn_${item.screen.name.lowercase()}")
            )
        }
    }
}

data class NavigationItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector? = null,
    val drawableRes: Int? = null
)

// --- Full Screen Auth (Signup & Login Page) ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    viewModel: CareerViewModel,
    authError: String?,
    onLogin: (String, String) -> Unit,
    onSignup: (String, String, String, String) -> Unit
) {
    var isSignUpTab by remember { mutableStateOf(false) }

    // Login Form State
    var loginEmail by remember { mutableStateOf("alex.morgan@apex.dev") }
    var loginPassword by remember { mutableStateOf("password123") }
    var passwordVisible by remember { mutableStateOf(false) }

    // Signup Form State
    var signupName by remember { mutableStateOf("") }
    var signupEmail by remember { mutableStateOf("") }
    var signupPassword by remember { mutableStateOf("") }
    var signupConfirmPassword by remember { mutableStateOf("") }
    var signupTargetRole by remember { mutableStateOf("Software Engineer") }
    var roleDropdownExpanded by remember { mutableStateOf(false) }

    val roles = listOf("Software Engineer", "Product Manager", "Data Analyst", "Hardware Engineer", "Cybersecurity Lead")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(vertical = 16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.5.dp, Color(0xFFD89A20).copy(alpha = 0.5f))
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Logo
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White)
                                .border(2.dp, Color(0xFFD89A20), RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_apex_logo),
                                contentDescription = "Apex Gold Logo",
                                modifier = Modifier.size(56.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "APEX PLACEMENT PARTNERS",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.2.sp
                            ),
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "TIER 2/3/4 TO TIER 1 ACCELERATOR",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            ),
                            color = Color(0xFFD89A20),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Tab Selector
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFEBF0F5))
                            .padding(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (!isSignUpTab) Color(0xFFD89A20) else Color.Transparent)
                                .clickable { isSignUpTab = false }
                                .padding(vertical = 10.dp)
                                .testTag("tab_login"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "LOG IN",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                ),
                                color = if (!isSignUpTab) Color.Black else TextSecondary
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSignUpTab) Color(0xFFD89A20) else Color.Transparent)
                                .clickable { isSignUpTab = true }
                                .padding(vertical = 10.dp)
                                .testTag("tab_signup"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "SIGN UP",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                ),
                                color = if (isSignUpTab) Color.Black else TextSecondary
                            )
                        }
                    }
                }

                // Error Message if any
                if (authError != null) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = WarningCoral.copy(alpha = 0.12f)),
                            border = BorderStroke(1.dp, WarningCoral),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ErrorOutline,
                                    contentDescription = "Error",
                                    tint = WarningCoral,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = authError,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = WarningCoral
                                )
                            }
                        }
                    }
                }

                if (!isSignUpTab) {
                    // --- LOGIN FORM ---
                    item {
                        OutlinedTextField(
                            value = loginEmail,
                            onValueChange = { loginEmail = it },
                            label = { Text("Email Address ID", color = TextSecondary) },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = Color(0xFFD89A20)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = Color(0xFFD89A20),
                                unfocusedBorderColor = SurfaceBorder
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("login_email_input")
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = loginPassword,
                            onValueChange = { loginPassword = it },
                            label = { Text("Password", color = TextSecondary) },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password", tint = Color(0xFFD89A20)) },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = "Toggle Password Visibility",
                                        tint = TextSecondary
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = Color(0xFFD89A20),
                                unfocusedBorderColor = SurfaceBorder
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("login_password_input")
                        )
                    }

                    item {
                        Button(
                            onClick = { onLogin(loginEmail, loginPassword) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD89A20)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("login_submit_btn")
                        ) {
                            Icon(Icons.Default.Login, contentDescription = null, tint = Color.Black)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("LOG IN TO ACCELERATOR", color = Color.Black, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Quick 1-Tap Demo Test Accounts:",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = {
                                        loginEmail = "alex.morgan@apex.dev"
                                        loginPassword = "password123"
                                        onLogin("alex.morgan@apex.dev", "password123")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE2E8F0)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f).testTag("demo_acc_alex")
                                ) {
                                    Text("Alex (SWE)", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = {
                                        loginEmail = "krhrishabh14@gmail.com"
                                        loginPassword = "password123"
                                        onLogin("krhrishabh14@gmail.com", "password123")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE2E8F0)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f).testTag("demo_acc_rishabh")
                                ) {
                                    Text("Rishabh (Lead)", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = {
                                        loginEmail = "sarah.j@tech.org"
                                        loginPassword = "password123"
                                        onLogin("sarah.j@tech.org", "password123")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE2E8F0)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f).testTag("demo_acc_sarah")
                                ) {
                                    Text("Sarah (PM)", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    // --- SIGNUP FORM ---
                    item {
                        OutlinedTextField(
                            value = signupName,
                            onValueChange = { signupName = it },
                            label = { Text("Full Name", color = TextSecondary) },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Name", tint = Color(0xFFD89A20)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = Color(0xFFD89A20),
                                unfocusedBorderColor = SurfaceBorder
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("signup_fullname_input")
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = signupEmail,
                            onValueChange = { signupEmail = it },
                            label = { Text("Email Address ID", color = TextSecondary) },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = Color(0xFFD89A20)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = Color(0xFFD89A20),
                                unfocusedBorderColor = SurfaceBorder
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("signup_email_input")
                        )
                    }

                    item {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = signupTargetRole,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Target Role", color = TextSecondary) },
                                leadingIcon = { Icon(Icons.Default.Work, contentDescription = "Role", tint = Color(0xFFD89A20)) },
                                trailingIcon = {
                                    IconButton(onClick = { roleDropdownExpanded = !roleDropdownExpanded }) {
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Expand", tint = Color(0xFFD89A20))
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedBorderColor = Color(0xFFD89A20),
                                    unfocusedBorderColor = SurfaceBorder
                                ),
                                modifier = Modifier.fillMaxWidth().clickable { roleDropdownExpanded = true }
                            )

                            DropdownMenu(
                                expanded = roleDropdownExpanded,
                                onDismissRequest = { roleDropdownExpanded = false },
                                modifier = Modifier.background(SurfaceCard)
                            ) {
                                roles.forEach { r ->
                                    DropdownMenuItem(
                                        text = { Text(r, color = TextPrimary) },
                                        onClick = {
                                            signupTargetRole = r
                                            roleDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = signupPassword,
                            onValueChange = { signupPassword = it },
                            label = { Text("Password", color = TextSecondary) },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password", tint = Color(0xFFD89A20)) },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = Color(0xFFD89A20),
                                unfocusedBorderColor = SurfaceBorder
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("signup_password_input")
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = signupConfirmPassword,
                            onValueChange = { signupConfirmPassword = it },
                            label = { Text("Confirm Password", color = TextSecondary) },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.LockReset, contentDescription = "Confirm", tint = Color(0xFFD89A20)) },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = Color(0xFFD89A20),
                                unfocusedBorderColor = SurfaceBorder
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("signup_confirm_password_input")
                        )
                    }

                    item {
                        Button(
                            onClick = {
                                onSignup(signupName, signupEmail, signupPassword, signupTargetRole)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD89A20)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("signup_submit_btn")
                        ) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null, tint = Color.Black)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("CREATE ACCOUNT & SIGN UP", color = Color.Black, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                // Guest option
                item {
                    TextButton(
                        onClick = { viewModel.login("guest@apex.dev", "password123") },
                        modifier = Modifier.testTag("continue_as_guest_btn")
                    ) {
                        Text("Continue as Guest User", color = TextSecondary, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

// --- Enhanced Profile & Settings Dialog ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileAndSettingsDialog(
    activeUser: UserAccount?,
    userStats: UserStats?,
    savedAccounts: List<UserAccount>,
    viewModel: CareerViewModel,
    onDismiss: () -> Unit,
    onSaveProfile: (String, String, String, String, String, String) -> Unit,
    onSwitchUser: (UserAccount) -> Unit,
    onLogoutAndAddAccount: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: PROFILE, 1: SETTINGS, 2: SWITCH USER

    var name by remember { mutableStateOf(activeUser?.fullName ?: userStats?.fullName ?: "") }
    var email by remember { mutableStateOf(activeUser?.email ?: "candidate@apex.dev") }
    var phone by remember { mutableStateOf(activeUser?.phone ?: "+1 (555) 019-2834") }
    var location by remember { mutableStateOf(activeUser?.location ?: "San Francisco, CA") }
    var designation by remember { mutableStateOf(activeUser?.designation ?: "Senior Engineer") }
    var targetRole by remember { mutableStateOf(activeUser?.targetRole ?: userStats?.targetRole ?: "Software Engineer") }
    var roleDropdownExpanded by remember { mutableStateOf(false) }

    val notificationsEnabled by viewModel.isNotificationsEnabled.collectAsStateWithLifecycle()
    val darkModeEnabled by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val pdfAutoExport by viewModel.isPdfAutoExport.collectAsStateWithLifecycle()

    val roles = listOf("Software Engineer", "Product Manager", "Data Analyst", "Hardware Engineer")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.5.dp, Color(0xFFD89A20).copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // Top Header Card with User Avatar & Info
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFF1F5F9))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFD89A20))
                            .border(2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        val initials = name.split(" ")
                            .mapNotNull { it.firstOrNull()?.toString() }
                            .take(2).joinToString("")
                        Text(
                            text = initials.ifBlank { "U" },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = Color.Black
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = email,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFD89A20).copy(alpha = 0.15f),
                            border = BorderStroke(0.5.dp, Color(0xFFD89A20))
                        ) {
                            Text(
                                text = "Tier ${userStats?.currentTier ?: 3} • ${userStats?.points ?: 320} XP",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFD89A20),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 3 Tab Buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFE2E8F0))
                        .padding(3.dp)
                ) {
                    listOf("PROFILE", "SETTINGS", "SWITCH USER").forEachIndexed { idx, label ->
                        val isSelected = selectedTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) Color(0xFFD89A20) else Color.Transparent)
                                .clickable { selectedTab = idx }
                                .padding(vertical = 8.dp)
                                .testTag("profile_tab_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                color = if (isSelected) Color.Black else TextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                when (selectedTab) {
                    0 -> { // --- TAB 1: PROFILE EDIT ---
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth().heightIn(max = 380.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = { Text("Full Name", color = TextSecondary) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                                        focusedBorderColor = Color(0xFFD89A20), unfocusedBorderColor = SurfaceBorder
                                    ),
                                    modifier = Modifier.fillMaxWidth().testTag("profile_fullname_input")
                                )
                            }
                            item {
                                OutlinedTextField(
                                    value = email,
                                    onValueChange = { email = it },
                                    label = { Text("Email ID", color = TextSecondary) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                                        focusedBorderColor = Color(0xFFD89A20), unfocusedBorderColor = SurfaceBorder
                                    ),
                                    modifier = Modifier.fillMaxWidth().testTag("profile_email_input")
                                )
                            }
                            item {
                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = { phone = it },
                                    label = { Text("Phone Number", color = TextSecondary) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                                        focusedBorderColor = Color(0xFFD89A20), unfocusedBorderColor = SurfaceBorder
                                    ),
                                    modifier = Modifier.fillMaxWidth().testTag("profile_phone_input")
                                )
                            }
                            item {
                                OutlinedTextField(
                                    value = location,
                                    onValueChange = { location = it },
                                    label = { Text("Location", color = TextSecondary) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                                        focusedBorderColor = Color(0xFFD89A20), unfocusedBorderColor = SurfaceBorder
                                    ),
                                    modifier = Modifier.fillMaxWidth().testTag("profile_location_input")
                                )
                            }
                            item {
                                OutlinedTextField(
                                    value = designation,
                                    onValueChange = { designation = it },
                                    label = { Text("Current Designation", color = TextSecondary) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                                        focusedBorderColor = Color(0xFFD89A20), unfocusedBorderColor = SurfaceBorder
                                    ),
                                    modifier = Modifier.fillMaxWidth().testTag("profile_designation_input")
                                )
                            }
                            item {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    OutlinedTextField(
                                        value = targetRole,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Target Placement Role", color = TextSecondary) },
                                        trailingIcon = {
                                            IconButton(onClick = { roleDropdownExpanded = !roleDropdownExpanded }) {
                                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color(0xFFD89A20))
                                            }
                                        },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                                            focusedBorderColor = Color(0xFFD89A20), unfocusedBorderColor = SurfaceBorder
                                        ),
                                        modifier = Modifier.fillMaxWidth().clickable { roleDropdownExpanded = true }
                                    )

                                    DropdownMenu(
                                        expanded = roleDropdownExpanded,
                                        onDismissRequest = { roleDropdownExpanded = false },
                                        modifier = Modifier.background(SurfaceCard)
                                    ) {
                                        roles.forEach { r ->
                                            DropdownMenuItem(
                                                text = { Text(r, color = TextPrimary) },
                                                onClick = {
                                                    targetRole = r
                                                    roleDropdownExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                            item {
                                Spacer(modifier = Modifier.height(6.dp))
                                Button(
                                    onClick = { onSaveProfile(name, email, phone, location, designation, targetRole) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD89A20)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("save_profile_btn")
                                ) {
                                    Icon(Icons.Default.Save, contentDescription = null, tint = Color.Black)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("SAVE PROFILE CHANGES", color = Color.Black, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    1 -> { // --- TAB 2: SETTINGS ---
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                                border = BorderStroke(1.dp, SurfaceBorder)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Notifications, contentDescription = null, tint = Color(0xFFD89A20))
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text("Real-Time FCM Job Push Alerts", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                                Text("Receive instant alerts for Tier-1 placements", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                            }
                                        }
                                        Switch(
                                            checked = notificationsEnabled,
                                            onCheckedChange = { viewModel.toggleJobAlerts(it) },
                                            modifier = Modifier.testTag("setting_notifications_switch")
                                        )
                                    }

                                    Divider(modifier = Modifier.padding(vertical = 10.dp), color = SurfaceBorder)

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = Color(0xFFD89A20))
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text("Auto PDF Resume Formatting", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                                Text("FAANG standard layout rendering", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                            }
                                        }
                                        Switch(
                                            checked = pdfAutoExport,
                                            onCheckedChange = { viewModel.isPdfAutoExport.value = it },
                                            modifier = Modifier.testTag("setting_pdf_export_switch")
                                        )
                                    }

                                    Divider(modifier = Modifier.padding(vertical = 10.dp), color = SurfaceBorder)

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.DarkMode, contentDescription = null, tint = Color(0xFFD89A20))
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text("High Contrast Canvas Theme", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                                Text("Light/Dark eye comfort palette", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                            }
                                        }
                                        Switch(
                                            checked = darkModeEnabled,
                                            onCheckedChange = { viewModel.isDarkMode.value = it },
                                            modifier = Modifier.testTag("setting_theme_switch")
                                        )
                                    }
                                }
                            }

                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                                border = BorderStroke(1.dp, SurfaceBorder)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Account Security & Authorization", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFFD89A20))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Logged in ID: ${email}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                                    Text("Status: Tier-1 Verified Candidate", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                            }
                        }
                    }
                    2 -> { // --- TAB 3: SWITCH USER ---
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Saved Device User Accounts:",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextSecondary
                            )

                            LazyColumn(
                                modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                itemsIndexed(savedAccounts) { idx, acc ->
                                    val isActive = activeUser?.id == acc.id
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isActive) Color(0xFFFFFBEB) else Color(0xFFF8FAFC)
                                        ),
                                        border = BorderStroke(
                                            if (isActive) 1.5.dp else 1.dp,
                                            if (isActive) Color(0xFFD89A20) else SurfaceBorder
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isActive) Color(0xFFD89A20) else Color(0xFFCBD5E1)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                val ini = acc.fullName.split(" ")
                                                    .mapNotNull { it.firstOrNull()?.toString() }
                                                    .take(2).joinToString("")
                                                Text(
                                                    text = ini,
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = Color.Black
                                                )
                                            }

                                            Spacer(modifier = Modifier.width(10.dp))

                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = acc.fullName,
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = TextPrimary
                                                )
                                                Text(
                                                    text = "${acc.email} • ${acc.targetRole}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextSecondary
                                                )
                                            }

                                            if (isActive) {
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = Color(0xFFD89A20)
                                                ) {
                                                    Text(
                                                        text = "Active",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = Color.Black,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    )
                                                }
                                            } else {
                                                OutlinedButton(
                                                    onClick = { onSwitchUser(acc) },
                                                    border = BorderStroke(1.dp, Color(0xFFD89A20)),
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                    modifier = Modifier.testTag("switch_account_btn_$idx")
                                                ) {
                                                    Text("Switch", color = Color(0xFFD89A20), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            OutlinedButton(
                                onClick = onLogoutAndAddAccount,
                                border = BorderStroke(1.dp, WarningCoral),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().testTag("logout_and_sign_in_new_btn")
                            ) {
                                Icon(Icons.Default.Logout, contentDescription = null, tint = WarningCoral)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Log Out & Sign In / Add Account", color = WarningCoral, fontWeight = FontWeight.Bold)
                            }
                        }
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
                    color = Color.White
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
                Icon(Icons.Default.AutoAwesome, "AI", tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Open AI Resume Scan", color = Color.White, fontWeight = FontWeight.Bold)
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
                        color = if (active) Color.White else TextPrimary,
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
                Text(careerPath.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                Spacer(modifier = Modifier.height(4.dp))
                Text(careerPath.description, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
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
    val selectedCategory by viewModel.selectedCourseCategory.collectAsStateWithLifecycle()
    var selectedCourseIdForQuiz by remember { mutableStateOf<String?>(null) }
    val selectedCourse = CareerDataProvider.courses.find { it.id == selectedCourseIdForQuiz }
    val context = LocalContext.current

    val categories = listOf("ALL", "SOFT SKILL TRAINING", "SOFTWARE TRAINING", "HARDWARE TRAINING")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Course Gallery & Curriculums",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = NeonCyan
        )
        Text(
            text = "Explore specialized training across Soft Skills, Software, and Hardware Engineering. Complete quizzes to claim XP bonuses.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Category Filter Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            items(categories) { category ->
                val isSelected = selectedCategory == category
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.setCourseCategory(category) },
                    label = {
                        Text(
                            text = category,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) Color.White else TextPrimary
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonCyan,
                        containerColor = SurfaceCard
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = SurfaceBorder,
                        selectedBorderColor = NeonCyan
                    )
                )
            }
        }

        val displayedCategories = if (selectedCategory == "ALL") {
            listOf("SOFT SKILL TRAINING", "SOFTWARE TRAINING", "HARDWARE TRAINING")
        } else {
            listOf(selectedCategory)
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.weight(1f)
        ) {
            displayedCategories.forEach { categoryName ->
                val categoryCourses = CareerDataProvider.courses.filter { it.category == categoryName }
                if (categoryCourses.isNotEmpty()) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            val icon = when (categoryName) {
                                "SOFT SKILL TRAINING" -> Icons.Default.ChatBubble
                                "SOFTWARE TRAINING" -> Icons.Default.Code
                                else -> Icons.Default.Memory
                            }
                            val color = when (categoryName) {
                                "SOFT SKILL TRAINING" -> NeonPurple
                                "SOFTWARE TRAINING" -> NeonCyan
                                else -> NeonTeal
                            }
                            Icon(imageVector = icon, contentDescription = categoryName, tint = color, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = categoryName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                                color = color
                            )
                        }
                    }

                    items(categoryCourses) { course ->
                        CourseCard(
                            course = course,
                            onQuizLaunch = { selectedCourseIdForQuiz = course.id }
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
                Text("Syllabus Resources & Tooling Guides", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                Spacer(modifier = Modifier.height(6.dp))
            }

            item {
                ResourceGuideItem("1. Big-Tech ATS Optimization Rules (.PDF)", "Verified checklist used by recruiters to clear resumes in 6 seconds.")
            }
            item {
                ResourceGuideItem("2. Elite System Design & Hardware Architecture Diagram", "Reference template for distributed systems & embedded MCU setups.")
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
                    Text("Take Quiz (+${course.pointsAwarded} XP)", color = Color.White, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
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
    // Generate an interactive question based on the course category
    val question = when (course.category) {
        "SOFT SKILL TRAINING" -> "When writing a technical Design RFC or answering behavioral STAR prompts, which strategy ensures Tier 1 alignment?"
        "HARDWARE TRAINING" -> "In embedded systems or FPGA digital design, what is critical when managing clock domain boundaries and bus protocols?"
        else -> "What is the primary architectural goal of high-scale reactive software design and clean component decoupling?"
    }

    val answers = when (course.category) {
        "SOFT SKILL TRAINING" -> listOf(
            "Draft code immediately without documenting trade-offs",
            "Present a structured RFC/STAR story highlighting clear problem metrics, architectural trade-offs, and stakeholder alignment",
            "Leave decisions entirely up to ad-hoc manager instructions"
        )
        "HARDWARE TRAINING" -> listOf(
            "Bypass timing closure checks and deploy directly to hardware",
            "Maintain strict setup/hold timing limits, register outputs, and use hardware bus protocols (SPI/I2C/UART) properly",
            "Rely on software delay loops to fix hardware race conditions"
        )
        else -> listOf(
            "Causes unnecessary compile-time errors in local debug builds",
            "Decouples data flow, isolates scaling bottlenecks, and improves testability & system throughput",
            "Requires backing up files manually to external secondary drives"
        )
    }

    val correctAnswerIndex = 1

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
                                color = Color.White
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
                            Text("Submit Answer", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        val correct = selectedAnswerIndex == correctAnswerIndex
                        if (correct) {
                            Button(
                                onClick = onQuizPassed,
                                colors = ButtonDefaults.buttonColors(containerColor = NeonTeal),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Claim +${course.pointsAwarded} XP", color = Color.White, fontWeight = FontWeight.Bold)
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
                                Text("Retry Quiz", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Tab 4: RESUME & CV Screen ---
@Composable
fun ResumeOptimizerScreen(
    viewModel: CareerViewModel
) {
    val selectedSubTab by viewModel.resumeCvSubTab.collectAsStateWithLifecycle()

    val fullName by viewModel.builderFullName.collectAsStateWithLifecycle()
    val designation by viewModel.builderDesignation.collectAsStateWithLifecycle()
    val email by viewModel.builderEmail.collectAsStateWithLifecycle()
    val phone by viewModel.builderPhone.collectAsStateWithLifecycle()
    val location by viewModel.builderLocation.collectAsStateWithLifecycle()
    val openToRelocate by viewModel.builderOpenToRelocate.collectAsStateWithLifecycle()
    val links by viewModel.builderLinks.collectAsStateWithLifecycle()
    val summary by viewModel.builderSummary.collectAsStateWithLifecycle()
    val experience by viewModel.builderExperience.collectAsStateWithLifecycle()
    val education by viewModel.builderEducation.collectAsStateWithLifecycle()
    val skills by viewModel.builderSkills.collectAsStateWithLifecycle()
    val projects by viewModel.builderProjects.collectAsStateWithLifecycle()
    val certifications by viewModel.builderCertifications.collectAsStateWithLifecycle()
    val achievements by viewModel.builderAchievements.collectAsStateWithLifecycle()
    val interests by viewModel.builderInterests.collectAsStateWithLifecycle()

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
            text = "RESUME & CV",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = NeonCyan
        )
        Text(
            text = "Build professional CVs and run AI ATS optimizations with direct placement redirects.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Sub-Tab Segmented Selector
        val tabs = listOf("RESUME BUILDER", "RESUME OPTIMIZER & JOBS")
        TabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = SurfaceCard,
            contentColor = NeonCyan,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, SurfaceBorder, RoundedCornerShape(12.dp))
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedSubTab == index,
                    onClick = { viewModel.resumeCvSubTab.value = index },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selectedSubTab == index) NeonCyan else TextSecondary
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = if (index == 0) Icons.Default.EditNote else Icons.Default.AutoAwesome,
                            contentDescription = title,
                            tint = if (selectedSubTab == index) NeonCyan else TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier.testTag(if (index == 0) "tab_resume_builder" else "tab_resume_optimizer")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (selectedSubTab == 0) {
                // --- CATEGORY 1: RESUME BUILDER ---
                
                // 1. NAME & DESIGNATION
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        border = BorderStroke(1.dp, SurfaceBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "1. Name & Designation",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { viewModel.builderFullName.value = it },
                                label = { Text("Full Name", color = TextSecondary) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("cv_full_name"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedBorderColor = NeonCyan,
                                    unfocusedBorderColor = SurfaceBorder
                                )
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = designation,
                                onValueChange = { viewModel.builderDesignation.value = it },
                                label = { Text("Designation / Current Role Title", color = TextSecondary) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("cv_designation"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedBorderColor = NeonCyan,
                                    unfocusedBorderColor = SurfaceBorder
                                )
                            )
                        }
                    }
                }

                // 2. CONTACT DETAILS & LOCATION
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        border = BorderStroke(1.dp, SurfaceBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "2. Contact Details & Location",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = email,
                                    onValueChange = { viewModel.builderEmail.value = it },
                                    label = { Text("Email ID", color = TextSecondary) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("cv_email"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary,
                                        focusedBorderColor = NeonCyan,
                                        unfocusedBorderColor = SurfaceBorder
                                    )
                                )
                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = { viewModel.builderPhone.value = it },
                                    label = { Text("Mobile No", color = TextSecondary) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("cv_phone"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary,
                                        focusedBorderColor = NeonCyan,
                                        unfocusedBorderColor = SurfaceBorder
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = location,
                                onValueChange = { viewModel.builderLocation.value = it },
                                label = { Text("Location (e.g. San Francisco, CA)", color = TextSecondary) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("cv_location"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedBorderColor = NeonCyan,
                                    unfocusedBorderColor = SurfaceBorder
                                )
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // OPEN TO RELOCATE BUTTON TOGGLE
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF131B2D))
                                    .border(1.dp, if (openToRelocate) NeonTeal else SurfaceBorder, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.FlightTakeoff,
                                        contentDescription = "Relocate",
                                        tint = if (openToRelocate) NeonTeal else TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "Open to Relocate",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White
                                        )
                                        Text(
                                            text = if (openToRelocate) "Badge will be shown on generated CV & PDF" else "Hidden from CV",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = TextSecondary
                                        )
                                    }
                                }

                                FilterChip(
                                    selected = openToRelocate,
                                    onClick = { viewModel.builderOpenToRelocate.value = !openToRelocate },
                                    label = {
                                        Text(
                                            text = if (openToRelocate) "YES (ACTIVE)" else "NO",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (openToRelocate) Color.Black else TextSecondary
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NeonTeal,
                                        containerColor = SurfaceCard
                                    ),
                                    modifier = Modifier.testTag("toggle_open_to_relocate_btn")
                                )
                            }
                        }
                    }
                }

                // 3. LINKS
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        border = BorderStroke(1.dp, SurfaceBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "3. Links (LinkedIn, GitHub, Portfolio)",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = links,
                                onValueChange = { viewModel.builderLinks.value = it },
                                label = { Text("Links (LinkedIn, GitHub, Portfolio URL)", color = TextSecondary) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("cv_links"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedBorderColor = NeonCyan,
                                    unfocusedBorderColor = SurfaceBorder
                                )
                            )
                        }
                    }
                }

                // 4. SUMMARY
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        border = BorderStroke(1.dp, SurfaceBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "4. Summary",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = summary,
                                onValueChange = { viewModel.builderSummary.value = it },
                                label = { Text("Career Executive Summary", color = TextSecondary) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(90.dp)
                                    .testTag("cv_summary"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedBorderColor = NeonCyan,
                                    unfocusedBorderColor = SurfaceBorder
                                )
                            )
                        }
                    }
                }

                // 5. EXPERIENCE AND IMPACT BULLET POINTS
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        border = BorderStroke(1.dp, SurfaceBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "5. Experience & Impact Bullet Points",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = experience,
                                onValueChange = { viewModel.builderExperience.value = it },
                                label = { Text("Work Experience entries & metrics", color = TextSecondary) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp)
                                    .testTag("cv_experience"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedBorderColor = NeonCyan,
                                    unfocusedBorderColor = SurfaceBorder
                                )
                            )
                        }
                    }
                }

                // 6. PROJECTS AND BULLET POINTS
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        border = BorderStroke(1.dp, SurfaceBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "6. Projects & Impact Bullet Points",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = projects,
                                onValueChange = { viewModel.builderProjects.value = it },
                                label = { Text("Key Projects & Technical Bullets", color = TextSecondary) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp)
                                    .testTag("cv_projects"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedBorderColor = NeonCyan,
                                    unfocusedBorderColor = SurfaceBorder
                                )
                            )
                        }
                    }
                }

                // 7. EDUCATION & SKILLS
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        border = BorderStroke(1.dp, SurfaceBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "7. Education & Core Skills",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = education,
                                onValueChange = { viewModel.builderEducation.value = it },
                                label = { Text("Education / Degree", color = TextSecondary) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("cv_education"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedBorderColor = NeonCyan,
                                    unfocusedBorderColor = SurfaceBorder
                                )
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = skills,
                                onValueChange = { viewModel.builderSkills.value = it },
                                label = { Text("Core Skills (comma separated)", color = TextSecondary) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("cv_skills"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedBorderColor = NeonCyan,
                                    unfocusedBorderColor = SurfaceBorder
                                )
                            )
                        }
                    }
                }

                // 8. CERTIFICATIONS & ACHIEVEMENTS
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        border = BorderStroke(1.dp, SurfaceBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "8. Certifications & Achievements",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = certifications,
                                onValueChange = { viewModel.builderCertifications.value = it },
                                label = { Text("Certifications (e.g. AWS, Google Cloud)", color = TextSecondary) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(80.dp)
                                    .testTag("cv_certifications"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedBorderColor = NeonCyan,
                                    unfocusedBorderColor = SurfaceBorder
                                )
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = achievements,
                                onValueChange = { viewModel.builderAchievements.value = it },
                                label = { Text("Achievements & Honors", color = TextSecondary) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(80.dp)
                                    .testTag("cv_achievements"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedBorderColor = NeonCyan,
                                    unfocusedBorderColor = SurfaceBorder
                                )
                            )
                        }
                    }
                }

                // 9. INTERESTS
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        border = BorderStroke(1.dp, SurfaceBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "9. Interests",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = interests,
                                onValueChange = { viewModel.builderInterests.value = it },
                                label = { Text("Interests & Extra-Curricular Activities", color = TextSecondary) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("cv_interests"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedBorderColor = NeonCyan,
                                    unfocusedBorderColor = SurfaceBorder
                                )
                            )
                        }
                    }
                }

                // Live CV Card Preview
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF131B2D)),
                        border = BorderStroke(1.dp, AccentGold)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "LIVE CV PREVIEW (12 SECTIONS)",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                                    color = AccentGold
                                )
                                Text(
                                    "Tier-1 Template",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = fullName.ifBlank { "Your Name" },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            if (designation.isNotBlank()) {
                                Text(
                                    text = designation,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = AccentGold
                                )
                            }
                            Text(
                                text = "$email • $phone • $location" + if (openToRelocate) " • [Open to Relocate]" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyan
                            )
                            if (links.isNotBlank()) {
                                Text(
                                    text = links,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                    color = TextSecondary
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = SurfaceBorder)
                            Spacer(modifier = Modifier.height(10.dp))

                            if (summary.isNotBlank()) {
                                Text("SUMMARY", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = AccentGold)
                                Text(summary, style = MaterialTheme.typography.bodySmall, color = Color.White)
                                Spacer(modifier = Modifier.height(10.dp))
                            }

                            if (experience.isNotBlank()) {
                                Text("EXPERIENCE", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = AccentGold)
                                Text(experience, style = MaterialTheme.typography.bodySmall, color = Color.White)
                                Spacer(modifier = Modifier.height(10.dp))
                            }

                            if (projects.isNotBlank()) {
                                Text("PROJECTS", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = AccentGold)
                                Text(projects, style = MaterialTheme.typography.bodySmall, color = Color.White)
                                Spacer(modifier = Modifier.height(10.dp))
                            }

                            if (education.isNotBlank()) {
                                Text("EDUCATION", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = AccentGold)
                                Text(education, style = MaterialTheme.typography.bodySmall, color = Color.White)
                                Spacer(modifier = Modifier.height(10.dp))
                            }

                            if (skills.isNotBlank()) {
                                Text("SKILLS", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = AccentGold)
                                Text(skills, style = MaterialTheme.typography.bodySmall, color = Color.White)
                                Spacer(modifier = Modifier.height(10.dp))
                            }

                            if (certifications.isNotBlank()) {
                                Text("CERTIFICATIONS", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = AccentGold)
                                Text(certifications, style = MaterialTheme.typography.bodySmall, color = Color.White)
                                Spacer(modifier = Modifier.height(10.dp))
                            }

                            if (achievements.isNotBlank()) {
                                Text("ACHIEVEMENTS", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = AccentGold)
                                Text(achievements, style = MaterialTheme.typography.bodySmall, color = Color.White)
                                Spacer(modifier = Modifier.height(10.dp))
                            }

                            if (interests.isNotBlank()) {
                                Text("INTERESTS", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = AccentGold)
                                Text(interests, style = MaterialTheme.typography.bodySmall, color = Color.White)
                                Spacer(modifier = Modifier.height(10.dp))
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val fullCvText = "$fullName\n$designation\n$email | $phone | $location ${if (openToRelocate) "(Open to Relocate)" else ""}\n$links\n\nSUMMARY\n$summary\n\nEXPERIENCE\n$experience\n\nPROJECTS\n$projects\n\nEDUCATION\n$education\n\nSKILLS\n$skills\n\nCERTIFICATIONS\n$certifications\n\nACHIEVEMENTS\n$achievements\n\nINTERESTS\n$interests"
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        val clip = ClipData.newPlainText("Formatted CV", fullCvText)
                                        clipboard.setPrimaryClip(clip)
                                        Toast.makeText(context, "Full CV text copied to clipboard!", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = AccentGold),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f).testTag("copy_cv_btn")
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Copy CV Text", color = Color.Black, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        viewModel.resumeInput.value = experience
                                        viewModel.resumeCvSubTab.value = 1
                                        Toast.makeText(context, "Experience loaded into AI Optimizer!", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f).testTag("send_to_optimizer_btn")
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Send to AI Optimizer", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

            } else {
                // --- CATEGORY 2: RESUME OPTIMIZER & REDIRECT TO JOBS AND PLACEMENT SECTION ---

                // PROMINENT DIRECT REDIRECT BANNER TO JOBS & PLACEMENT SECTION
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF131B2D)),
                        border = BorderStroke(1.dp, NeonTeal)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(NeonTeal.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Work,
                                        contentDescription = "Jobs Redirect",
                                        tint = NeonTeal,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Ready to Apply for Tier-1 Roles?",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Jump directly to open roles, check your ATS compatibility match score, and request peer reviews.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = { viewModel.setScreen(Screen.PEERS_JOBS) },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonTeal),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("redirect_to_jobs_placement_btn")
                            ) {
                                Icon(Icons.Default.ArrowForward, contentDescription = "Redirect", tint = Color.Black)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Redirect to Jobs & Placement Section", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // RESUME TEMPLATE PREVIEW CARD (Pre-AI Optimization Step)
                item {
                    ResumeTemplatePreviewComponent(
                        fullName = fullName,
                        designation = designation,
                        email = email,
                        phone = phone,
                        location = location,
                        openToRelocate = openToRelocate,
                        links = links,
                        targetRole = targetRole,
                        summary = summary,
                        experience = experience,
                        projects = projects,
                        skills = skills,
                        education = education,
                        certifications = certifications,
                        achievements = achievements,
                        interests = interests,
                        onProceedToOptimizer = {
                            if (resume.isBlank() && experience.isNotBlank()) {
                                viewModel.resumeInput.value = experience
                            }
                            Toast.makeText(context, "Layout confirmed! Fill target role below and click Optimize.", Toast.LENGTH_SHORT).show()
                        }
                    )
                }

                // AI ATS OPTIMIZER CARD
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        border = BorderStroke(1.dp, SurfaceBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "AI ATS Resume & Experience Reframer",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                "Powered by Gemini 3.5 Flash. Paste your draft experience and transform raw duties into quantifiable high-impact bullet points.",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = targetRole,
                                onValueChange = { viewModel.targetRoleInput.value = it },
                                label = { Text("Target Placement Role (e.g. Stripe Software Engineer)", color = TextSecondary) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedBorderColor = NeonCyan,
                                    unfocusedBorderColor = SurfaceBorder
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
                                    unfocusedBorderColor = SurfaceBorder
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
                                    Icon(Icons.Default.AutoAwesome, "Optimize", tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Optimize Experience Draft", color = Color.White, fontWeight = FontWeight.Bold)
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

                // Gemini Results Card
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
                                            Icon(Icons.Default.Close, "Clear", tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text(
                                        text = res,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Button(
                                        onClick = {
                                            ResumePdfExporter.exportResumeToPdf(
                                                context = context,
                                                fullName = fullName,
                                                designation = designation,
                                                email = email,
                                                phone = phone,
                                                location = location,
                                                openToRelocate = openToRelocate,
                                                links = links,
                                                targetRole = targetRole,
                                                summary = summary,
                                                experience = experience,
                                                projects = projects,
                                                skills = skills,
                                                education = education,
                                                certifications = certifications,
                                                achievements = achievements,
                                                interests = interests,
                                                templateStyle = "FAANG Standard",
                                                optimizedResult = res
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("export_optimized_pdf_btn")
                                    ) {
                                        Icon(Icons.Default.PictureAsPdf, contentDescription = "Export PDF", tint = Color.White, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Export Optimized Resume PDF", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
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
                            border = BorderStroke(1.dp, SurfaceBorder)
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
                                    HorizontalDivider(color = SurfaceBorder.copy(alpha = 0.5f))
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
}

// --- Tab 5: Peers, FCM Job Alerts and Job Board Screen ---
@Composable
fun PeersAndJobsScreen(
    viewModel: CareerViewModel
) {
    val bookmarkedJobs by viewModel.bookmarkedJobs.collectAsStateWithLifecycle()
    val jobAlertsEnabled by viewModel.jobAlertsEnabled.collectAsStateWithLifecycle()
    val jobAlertNotifications by viewModel.jobAlertNotifications.collectAsStateWithLifecycle()
    val selectedSector by viewModel.selectedJobSector.collectAsStateWithLifecycle()
    val selectedEducation by viewModel.selectedEducationFilter.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val unreadCount = jobAlertNotifications.count { !it.isRead }
    
    val educationLevels = listOf(
        "ALL", "10TH", "ITI", "12TH", "DIPLOMA", "DEGREE ( BACHELORS )", "MASTERS", "POST GRADUATE"
    )

    // Filter jobs based on sector and education
    val filteredJobs = CareerDataProvider.jobs.filter { job ->
        val matchesSector = (selectedSector == "ALL" || job.sector == selectedSector)
        val matchesEducation = (selectedEducation == "ALL" || job.education == selectedEducation)
        matchesSector && matchesEducation
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Jobs & Placements Portal",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = NeonCyan
        )
        Text(
            text = "Browse GOVT and PVT placements, bookmark saved positions, and receive real-time FCM alerts.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        var activeJobsTab by remember { mutableStateOf(0) } // 0: ALL PLACEMENTS, 1: SAVED JOBS

        // Top Navigation Tabs (ALL PLACEMENTS / SAVED JOBS COLLECTION)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(SurfaceCard)
                .border(1.dp, SurfaceBorder, RoundedCornerShape(10.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val tabs = listOf("ALL PLACEMENTS", "SAVED JOBS (${bookmarkedJobs.size})")
            tabs.forEachIndexed { index, title ->
                val isSelected = activeJobsTab == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) NeonCyan else Color.Transparent)
                        .clickable { activeJobsTab = index }
                        .padding(vertical = 8.dp)
                        .testTag(if (index == 0) "all_jobs_tab" else "saved_jobs_tab"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (index == 1) {
                            Icon(
                                imageVector = Icons.Default.Bookmark,
                                contentDescription = "Saved Jobs",
                                tint = if (isSelected) Color.White else AccentGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) Color.White else TextPrimary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (activeJobsTab == 1) {
            // SAVED JOBS COLLECTION VIEW
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        border = BorderStroke(1.dp, AccentGold.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.BookmarkBorder, contentDescription = null, tint = AccentGold, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Saved Positions Collection (${bookmarkedJobs.size})", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                Text("Positions bookmarked for quick referral, offline tracking, and direct application.", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                        }
                    }
                }

                if (bookmarkedJobs.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("empty_saved_jobs_card"),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                            border = BorderStroke(1.dp, SurfaceBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.StarBorder, "No saved jobs", tint = AccentGold, modifier = Modifier.size(40.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("No Saved Positions Yet", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "Tap the star icon on any placement listing in the All Placements tab to save positions here for fast access.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = { activeJobsTab = 0 },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.Search, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Explore All Placements", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    items(bookmarkedJobs) { job ->
                        JobPlacementCard(
                            job = job,
                            isBookmarked = true,
                            onBookmarkToggle = { viewModel.toggleJobBookmark(job) }
                        )
                    }
                }
            }
        } else {
            // ALL PLACEMENTS VIEW
            // 1. Sector Switcher (ALL / GOVT JOBS / PVT JOBS)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceCard)
                    .border(1.dp, SurfaceBorder, RoundedCornerShape(10.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val sectors = listOf("ALL" to "All Sectors", "GOVT" to "GOVT Jobs", "PVT" to "PVT Jobs")
                sectors.forEach { (secKey, secLabel) ->
                    val isSelected = selectedSector == secKey
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) NeonCyan else Color.Transparent)
                            .clickable { viewModel.setJobSector(secKey) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (secKey == "GOVT") {
                                Icon(
                                    imageVector = Icons.Default.AccountBalance,
                                    contentDescription = "GOVT",
                                    tint = if (isSelected) Color.White else TextSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            } else if (secKey == "PVT") {
                                Icon(
                                    imageVector = Icons.Default.Business,
                                    contentDescription = "PVT",
                                    tint = if (isSelected) Color.White else TextSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = secLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isSelected) Color.White else TextPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 2. Education Filter Bar
            Text(
                text = "Filter by Minimum Education:",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                items(educationLevels) { edu ->
                    val isSelected = selectedEducation == edu
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.setEducationFilter(edu) },
                        label = {
                            Text(
                                text = edu,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 11.sp
                                ),
                                color = if (isSelected) Color.White else TextPrimary
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonTeal,
                            containerColor = SurfaceCard
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = SurfaceBorder,
                            selectedBorderColor = NeonTeal
                        )
                    )
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                // FCM Job Alert Config Item
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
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
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "Firebase Real-Time Placement Push Alerts",
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = if (jobAlertsEnabled) "Push Topic: 'placements_all' Active" else "Alerts Off",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (jobAlertsEnabled) NeonTeal else WarningCoral
                                        )
                                    }
                                }

                                Switch(
                                    checked = jobAlertsEnabled,
                                    onCheckedChange = { viewModel.toggleJobAlerts(it) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = NeonCyan
                                    ),
                                    modifier = Modifier.testTag("fcm_alert_toggle")
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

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
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Simulate FCM Push Alert Notification",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }

                // Job Alert Notifications Feed
                if (jobAlertNotifications.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Recent Real-Time Alerts Feed",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            TextButton(onClick = { viewModel.clearAllNotifications() }) {
                                Text("Clear Feed", color = WarningCoral, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    items(jobAlertNotifications) { alert ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(alert.title, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                    IconButton(onClick = { viewModel.deleteNotification(alert.id) }, modifier = Modifier.size(20.dp)) {
                                        Icon(Icons.Default.Delete, "Delete", tint = TextSecondary, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Text("${alert.company} • ${alert.salary}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                        }
                    }
                }

                // Target Job Openings list
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Matching Placements (${filteredJobs.size})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        if (selectedSector != "ALL" || selectedEducation != "ALL") {
                            TextButton(onClick = {
                                viewModel.setJobSector("ALL")
                                viewModel.setEducationFilter("ALL")
                            }) {
                                Text("Reset Filters", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                            }
                        }
                    }
                }

                if (filteredJobs.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                            border = BorderStroke(1.dp, SurfaceBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.SearchOff, "No jobs", tint = TextSecondary, modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("No placements found matching selected criteria.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        viewModel.setJobSector("ALL")
                                        viewModel.setEducationFilter("ALL")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                                ) {
                                    Text("Clear Filters", color = Color.White)
                                }
                            }
                        }
                    }
                } else {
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
        border = BorderStroke(1.dp, SurfaceBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Title & Bookmark Star
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Sector Badge (GOVT vs PVT)
                        val isGovt = job.sector == "GOVT"
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isGovt) Color(0xFF10B981).copy(alpha = 0.15f) else NeonCyan.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (isGovt) "GOVT SECTOR" else "PVT SECTOR",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                color = if (isGovt) Color(0xFF10B981) else NeonCyan
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        // Education Tag Badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(NeonPurple.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = job.education,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                color = NeonPurple
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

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

            // Salary & ATS Score Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(text = "Salary Package:", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Text(text = job.salary, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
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
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Tags row & Apply button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    job.tags.split(",").take(2).forEach { tag ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(SurfaceCard)
                                .border(1.dp, SurfaceBorder, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = tag.trim(),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = TextSecondary
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        Toast.makeText(context, "Redirecting to ${job.company} Placement Application Portal...", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("apply_job_${job.jobId}")
                ) {
                    Text(
                        text = "Apply Position",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

// --- App Opening Animated Splash Screen Overlay ---
@Composable
fun SplashScreenOverlay(
    onDismiss: () -> Unit
) {
    val offsetY = remember { Animatable(800f) }
    val alpha = remember { Animatable(0f) }
    val scale = remember { Animatable(0.75f) }

    LaunchedEffect(Unit) {
        coroutineScope {
            launch {
                offsetY.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )
            }
            launch {
                alpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(600, easing = LinearOutSlowInEasing)
                )
            }
            launch {
                scale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
        }
        kotlinx.coroutines.delay(2200)
        coroutineScope {
            launch {
                offsetY.animateTo(
                    targetValue = -500f,
                    animationSpec = tween(400, easing = FastOutLinearInEasing)
                )
            }
            launch {
                alpha.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(400)
                )
            }
        }
        onDismiss()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .offset(y = offsetY.value.dp)
                .graphicsLayer(
                    alpha = alpha.value,
                    scaleX = scale.value,
                    scaleY = scale.value
                )
                .padding(32.dp)
        ) {
            // Gold Mountain Peak Logo Container
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color.White)
                    .border(
                        BorderStroke(
                            2.dp,
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFFFCDA6B),
                                    Color(0xFFD89A20),
                                    Color(0xFFC88512)
                                )
                            )
                        ),
                        RoundedCornerShape(32.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_apex_logo),
                    contentDescription = "Apex Placement Partners Gold Logo",
                    modifier = Modifier.size(118.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "APEX PLACEMENT PARTNERS",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.5.sp,
                    fontFamily = FontFamily.SansSerif
                ),
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "TIER 2/3/4 TO TIER 1 ACCELERATOR",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                ),
                color = Color(0xFFD89A20),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(36.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFFF3F4F6))
                    .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(20.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = AccentGold,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Launching Career Accelerator...",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
    }
}

// --- AI Career Coach Chat Interface Screen ---
@Composable
fun AiCoachScreen(viewModel: CareerViewModel) {
    val messages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val inputText by viewModel.chatInput.collectAsStateWithLifecycle()
    val isLoading by viewModel.chatLoading.collectAsStateWithLifecycle()
    val userStats by viewModel.userStats.collectAsStateWithLifecycle()

    val listState = rememberLazyListState()

    // Scroll to latest message when new messages arrive
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Top Header Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, SurfaceBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(AccentGold.copy(alpha = 0.15f))
                            .border(1.dp, AccentGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SmartToy,
                            contentDescription = "AI Coach Avatar",
                            tint = AccentGold,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "AI Career Coach",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(NeonTeal)
                            )
                        }
                        Text(
                            text = "Target Role: ${userStats?.targetRole ?: "Software Engineer"} • Gemini 3.5 Flash",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }

                IconButton(
                    onClick = { viewModel.clearChat() },
                    modifier = Modifier.testTag("clear_chat_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Clear Chat",
                        tint = TextSecondary
                    )
                }
            }
        }

        // Quick Suggestion Prompt Chips
        val quickPrompts = listOf(
            "🎤 Practice STAR Interview Question",
            "📄 How to quantify resume achievements?",
            "🛠️ System Design: Scalable Cache",
            "💼 Salary Negotiation Strategy"
        )

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickPrompts) { prompt ->
                Surface(
                    onClick = { viewModel.sendChatMessage(prompt) },
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, AccentGold.copy(alpha = 0.5f)),
                    modifier = Modifier.testTag("quick_prompt_${prompt.take(10).lowercase().replace(" ", "_")}")
                ) {
                    Text(
                        text = prompt,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Chat Message List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages, key = { it.id }) { message ->
                ChatMessageItem(message = message)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Input Field and Send Button Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(SurfaceCard)
                .border(1.dp, SurfaceBorder, RoundedCornerShape(24.dp))
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { viewModel.chatInput.value = it },
                placeholder = {
                    Text(
                        "Ask your coach about resume advice or interview prep...",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_field"),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = Color.Transparent,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                maxLines = 4
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = { viewModel.sendChatMessage() },
                enabled = inputText.isNotBlank() && !isLoading,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (inputText.isNotBlank() && !isLoading) AccentGold else SurfaceBorder)
                    .testTag("send_chat_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send Message",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun ChatMessageItem(message: ChatMessage) {
    val isUser = message.sender == ChatSender.USER

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("chat_message_${message.sender.name.lowercase()}"),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(AccentGold.copy(alpha = 0.2f))
                    .border(1.dp, AccentGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.SmartToy,
                    contentDescription = "Coach Avatar",
                    tint = AccentGold,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Card(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 16.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (isUser) Color(0xFF1E293B) else SurfaceCard
            ),
            border = BorderStroke(
                1.dp,
                if (isUser) AccentGold.copy(alpha = 0.6f) else SurfaceBorder
            ),
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                if (message.isThinking) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            color = AccentGold,
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = message.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = AccentGold
                        )
                    }
                } else {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isUser) Color.White else TextPrimary
                    )
                }
            }
        }

        if (isUser) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1E293B))
                    .border(1.dp, AccentGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "User Avatar",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun ResumeTemplatePreviewComponent(
    fullName: String,
    designation: String = "",
    email: String,
    phone: String,
    location: String,
    openToRelocate: Boolean = false,
    links: String = "",
    targetRole: String,
    summary: String,
    experience: String,
    projects: String = "",
    skills: String,
    education: String,
    certifications: String = "",
    achievements: String = "",
    interests: String = "",
    onProceedToOptimizer: () -> Unit
) {
    var selectedTemplateStyle by remember { mutableStateOf("FAANG Standard") }
    val context = LocalContext.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("resume_template_preview_card"),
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
                        imageVector = Icons.Default.Visibility,
                        contentDescription = "Preview",
                        tint = NeonCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Resume Layout Preview",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(NeonCyan.copy(alpha = 0.15f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "PRE-OPTIMIZATION",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                        color = NeonCyan
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Rendered preview of your draft resume before proceeding to AI ATS optimization.",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Template Style Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val templates = listOf("FAANG Standard", "Executive Minimal", "Modern Tech")
                items(templates) { template ->
                    val isSelected = selectedTemplateStyle == template
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedTemplateStyle = template },
                        label = {
                            Text(
                                text = template,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isSelected) Color.White else TextPrimary
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonCyan,
                            containerColor = Color(0xFF1E2235)
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = SurfaceBorder,
                            selectedBorderColor = NeonCyan
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Formatted Paper Sheet Card Container
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111726)),
                border = BorderStroke(1.dp, SurfaceBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    val nameDisplay = fullName.ifBlank { "Candidate Name" }
                    val desigDisplay = designation.ifBlank { targetRole.ifBlank { "Senior Software Engineer" } }
                    val emailDisplay = email.ifBlank { "candidate@example.com" }
                    val phoneDisplay = phone.ifBlank { "+1 (555) 019-2834" }
                    val locationDisplay = location.ifBlank { "San Francisco, CA" }
                    val relocateTag = if (openToRelocate) " • [Open to Relocate]" else ""

                    if (selectedTemplateStyle == "Executive Minimal") {
                        Text(
                            text = nameDisplay.uppercase(),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 2.sp),
                            color = Color.White
                        )
                        Text(
                            text = desigDisplay,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                            color = NeonTeal
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$emailDisplay | $phoneDisplay | $locationDisplay$relocateTag",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = TextSecondary
                        )
                        if (links.isNotBlank()) {
                            Text(
                                text = links,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = NeonCyan
                            )
                        }
                    } else if (selectedTemplateStyle == "Modern Tech") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(
                                    text = nameDisplay,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = NeonCyan
                                )
                                Text(
                                    text = desigDisplay,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = Color.White
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(NeonPurple.copy(alpha = 0.2f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "VERIFIED ATS FORMAT",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                    color = NeonPurple
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$emailDisplay • $phoneDisplay • $locationDisplay$relocateTag",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = TextSecondary
                        )
                        if (links.isNotBlank()) {
                            Text(
                                text = links,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = NeonTeal
                            )
                        }
                    } else { // FAANG Standard
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = nameDisplay,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = desigDisplay,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = AccentGold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$emailDisplay | $phoneDisplay | $locationDisplay$relocateTag",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = TextSecondary
                            )
                            if (links.isNotBlank()) {
                                Text(
                                    text = links,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = NeonCyan
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = SurfaceBorder)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Summary Block
                    Text(
                        text = "EXECUTIVE SUMMARY",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                        color = if (selectedTemplateStyle == "Modern Tech") NeonCyan else AccentGold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = summary.ifBlank { "Results-driven engineer with expertise in scalable systems, clean architecture, and reactive mobile UI pipelines." },
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = Color.White.copy(alpha = 0.9f)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Experience Block
                    Text(
                        text = "WORK EXPERIENCE & IMPACT METRICS",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                        color = if (selectedTemplateStyle == "Modern Tech") NeonCyan else AccentGold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    val expText = experience.ifBlank { "• Engineered microservices handling 100K+ concurrent requests with 99.99% uptime.\n• Implemented automated CI/CD and refactored core database caching layer." }
                    Text(
                        text = expText,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = Color.White.copy(alpha = 0.9f)
                    )

                    // Projects Block
                    if (projects.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "PROJECTS",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                            color = if (selectedTemplateStyle == "Modern Tech") NeonCyan else AccentGold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = projects,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Skills Block
                    Text(
                        text = "CORE SKILLS",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                        color = if (selectedTemplateStyle == "Modern Tech") NeonCyan else AccentGold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val skillList = (if (skills.isNotBlank()) skills else "Kotlin, Android Compose, Room DB, System Architecture, Firebase").split(",")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(skillList) { skill ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF1E2235))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = skill.trim(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = NeonTeal
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Education Block
                    Text(
                        text = "EDUCATION",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                        color = if (selectedTemplateStyle == "Modern Tech") NeonCyan else AccentGold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = education.ifBlank { "B.S. Computer Science & Engineering" },
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = Color.White.copy(alpha = 0.9f)
                    )

                    // Certifications Block
                    if (certifications.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "CERTIFICATIONS",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                            color = if (selectedTemplateStyle == "Modern Tech") NeonCyan else AccentGold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = certifications,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }

                    // Achievements Block
                    if (achievements.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "ACHIEVEMENTS",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                            color = if (selectedTemplateStyle == "Modern Tech") NeonCyan else AccentGold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = achievements,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }

                    // Interests Block
                    if (interests.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "INTERESTS",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                            color = if (selectedTemplateStyle == "Modern Tech") NeonCyan else AccentGold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = interests,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        ResumePdfExporter.exportResumeToPdf(
                            context = context,
                            fullName = fullName,
                            designation = designation,
                            email = email,
                            phone = phone,
                            location = location,
                            openToRelocate = openToRelocate,
                            links = links,
                            targetRole = targetRole,
                            summary = summary,
                            experience = experience,
                            projects = projects,
                            skills = skills,
                            education = education,
                            certifications = certifications,
                            achievements = achievements,
                            interests = interests,
                            templateStyle = selectedTemplateStyle
                        )
                    },
                    border = BorderStroke(1.dp, NeonCyan),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("export_resume_pdf_btn")
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF Export", tint = NeonCyan, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Export PDF", color = NeonCyan, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                }

                Button(
                    onClick = onProceedToOptimizer,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("proceed_to_ai_optimizer_btn")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Proceed to AI", color = Color.Black, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}


