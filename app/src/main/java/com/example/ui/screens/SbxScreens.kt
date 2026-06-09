package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.database.TaskEntity
import com.example.data.database.ApplicationEntity
import com.example.data.database.MessageEntity
import com.example.ui.Screen
import com.example.ui.SbxViewModel
import com.example.ui.components.*
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// --- ROOT APP WRAPPER WITH NAVIGATION SWAPPER ---
@Composable
fun SbxAppContainer(viewModel: SbxViewModel) {
    val activeScreen by viewModel.activeScreen.collectAsStateWithLifecycle()
    val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()

    var activeNotification by remember { mutableStateOf<TaskEntity?>(null) }

    LaunchedEffect(Unit) {
        viewModel.liveNotification.collect { notification ->
            val user = viewModel.currentUser.value
            if (user != null && user.userType == "STUDENT") {
                activeNotification = notification
                delay(6000)
                if (activeNotification?.id == notification.id) {
                    activeNotification = null
                }
            }
        }
    }

    MyApplicationTheme(darkTheme = isDarkTheme) {
        Box(modifier = Modifier.fillMaxSize()) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                AnimatedContent(
                    targetState = activeScreen,
                    transitionSpec = {
                        slideInHorizontally(animationSpec = tween(300)) { it } + fadeIn(animationSpec = tween(250)) togetherWith
                                slideOutHorizontally(animationSpec = tween(300)) { -it } + fadeOut(animationSpec = tween(150))
                    },
                    label = "ScreenTransition"
                ) { screen ->
                    when (screen) {
                        is Screen.Login -> LoginScreen(viewModel)
                        is Screen.Register -> RegisterScreen(viewModel)
                        is Screen.StudentDashboard -> StudentDashboardScreen(viewModel)
                        is Screen.TasksList -> TasksListScreen(viewModel)
                        is Screen.TaskDetails -> TaskDetailsScreen(viewModel, screen.taskId)
                        is Screen.CompanyDashboard -> CompanyDashboardScreen(viewModel)
                        is Screen.CreateTask -> CreateTaskScreen(viewModel)
                        is Screen.Messaging -> MessagingScreen(viewModel)
                        is Screen.StudentProfile -> ProfileScreen(viewModel, isStudent = true)
                        is Screen.CompanyProfile -> ProfileScreen(viewModel, isStudent = false)
                        is Screen.LearningHub -> LearningHubScreen(viewModel)
                        is Screen.ResumeBuilder -> ResumeBuilderScreen(viewModel)
                        is Screen.PublicPortfolio -> PublicPortfolioScreen(viewModel, screen.studentEmail)
                    }
                }
            }

            // Real-Time Push Notification Alert Banner
            AnimatedVisibility(
                visible = activeNotification != null,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                activeNotification?.let { task ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.selectTask(task.id)
                                activeNotification = null
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Campaign,
                                    contentDescription = "Notification Bell",
                                    tint = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "⚡ REAL-TIME MATCH DETECTED",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.primary,
                                        letterSpacing = 0.5.sp
                                    )
                                    IconButton(
                                        onClick = { activeNotification = null },
                                        modifier = Modifier.size(20.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Dismiss",
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = task.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Posted by ${task.companyName} • ${task.budget} • Match rating: 96%",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- GLOBAL TOP BAR ACTION ---
@Composable
fun SbxTopBar(
    title: String,
    viewModel: SbxViewModel,
    showBackButton: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val isDark by viewModel.isDarkTheme.collectAsStateWithLifecycle()
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(MaterialTheme.colorScheme.surface)
            .border(width = (0.5).dp, color = MaterialTheme.colorScheme.outline)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (showBackButton) {
                IconButton(
                    onClick = { viewModel.navigateBack() },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            } else {
                // Large styled logo mark
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "S",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
            }

            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                fontFamily = FontFamily.SansSerif
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            actions()
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = { viewModel.toggleTheme() },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                    contentDescription = "Toggle Theme",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

// --- GLOBAL STUDENT BOTTOM BAR NAVIGATION ---
@Composable
fun SbxStudentBottomNav(
    activeTab: String, // "home", "tasks", "chat", "profile"
    viewModel: SbxViewModel
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .height(64.dp)
            .background(MaterialTheme.colorScheme.surface)
            .border(width = (0.5).dp, color = MaterialTheme.colorScheme.outline)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = { viewModel.clearTo(Screen.StudentDashboard) },
            modifier = Modifier.size(48.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = if (activeTab == "home") Icons.Filled.GridView else Icons.Outlined.GridView,
                    contentDescription = "Dashboard",
                    tint = if (activeTab == "home") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Home",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (activeTab == "home") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        IconButton(
            onClick = { viewModel.navigateTo(Screen.TasksList) },
            modifier = Modifier.size(48.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = if (activeTab == "tasks") Icons.Filled.Work else Icons.Outlined.Work,
                    contentDescription = "Tasks",
                    tint = if (activeTab == "tasks") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Tasks",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (activeTab == "tasks") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        IconButton(
            onClick = {
                viewModel.selectChannel("general")
                viewModel.navigateTo(Screen.Messaging)
            },
            modifier = Modifier.size(48.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = if (activeTab == "chat") Icons.Filled.ChatBubble else Icons.Outlined.ChatBubbleOutline,
                    contentDescription = "Messages",
                    tint = if (activeTab == "chat") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "DM",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (activeTab == "chat") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        IconButton(
            onClick = { viewModel.navigateTo(Screen.StudentProfile) },
            modifier = Modifier.size(48.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = if (activeTab == "profile") Icons.Filled.Person else Icons.Outlined.Person,
                    contentDescription = "Profile",
                    tint = if (activeTab == "profile") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Profile",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (activeTab == "profile") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// --- LOGIN SCREEN ---
@Composable
fun LoginScreen(viewModel: SbxViewModel) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var userType by remember { mutableStateOf("STUDENT") } // STUDENT, COMPANY
    var isSubmitting by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf("") }

    Scaffold { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Elegant Background Accent Dot Ring (SaaS Vercel/Stripe Vibe)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val accentColor = if (userType == "STUDENT") Color(0xFF2563EB) else Color(0xFF3B82F6)
                drawCircle(
                    color = accentColor.copy(alpha = 0.03f),
                    radius = 350.dp.toPx(),
                    center = center.copy(y = -100f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Central App Branding Name & Logo
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "S",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "SBX",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface,
                        letterSpacing = (-1).sp
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "SkillsBridgeExchange",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Bridging university talent with paid technical opportunities.",
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Account Type Switcher Options (Linear select-pills)
                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (userType == "STUDENT") MaterialTheme.colorScheme.surface else Color.Transparent)
                            .clickable { userType = "STUDENT" }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Student",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = if (userType == "STUDENT") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (userType == "COMPANY") MaterialTheme.colorScheme.surface else Color.Transparent)
                            .clickable { userType = "COMPANY" }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Technology Co.",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = if (userType == "COMPANY") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Clean Login Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Sign In",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    if (errorText.isNotEmpty()) {
                        Text(
                            text = errorText,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    SbxTextField(
                        value = email,
                        onValueChange = { email = it; errorText = "" },
                        label = "Institutional Email",
                        placeholder = "you@university.edu",
                        leadingIcon = { Icon(Icons.Default.Email, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                        testTag = "email_input"
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    SbxTextField(
                        value = password,
                        onValueChange = { password = it; errorText = "" },
                        label = "Security Password",
                        placeholder = "Enter your password",
                        leadingIcon = { Icon(Icons.Default.Lock, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                        visualTransformation = PasswordVisualTransformation(),
                        testTag = "password_input"
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    SbxButton(
                        text = "Sign In",
                        onClick = {
                            if (email.trim().isEmpty()) {
                                errorText = "Email address is required."
                                return@SbxButton
                            }
                            isSubmitting = true
                            viewModel.login(email, userType) { success ->
                                isSubmitting = false
                                if (!success) {
                                    errorText = "Unable to login. Try standard registration."
                                }
                            }
                        },
                        isLoading = isSubmitting,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "login_button"
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Continue with Google secondary option
                    OutlinedButton(
                        onClick = {
                            isSubmitting = true
                            viewModel.login("sample.student@aistudio.edu", userType) { success ->
                                isSubmitting = false
                            }
                        },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Adjust, // Simulating clean Google circular icon
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Continue with Google Integration",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Footer link to switch to Register Pages
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "New to SBX?",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Create an Account",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier
                            .clickable { viewModel.navigateTo(Screen.Register) }
                            .testTag("create_account_link")
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                // Clean Toggle Theme in Login
                IconButton(
                    onClick = { viewModel.toggleTheme() },
                    modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                ) {
                    val isDark = isSystemInDarkTheme()
                    Icon(
                        imageVector = Icons.Default.SyncAlt,
                        contentDescription = "Theme switch",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

// Helper shorthand inside Compose to get it parameter
private inline fun <T> T.letSelf(block: (T) -> Unit) = block(this)

// --- REGISTER SCREEN ---
@Composable
fun RegisterScreen(viewModel: SbxViewModel) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var userType by remember { mutableStateOf("STUDENT") } // STUDENT vs COMPANY
    var skillsOrIndustry by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf("") }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Join SBX Platform",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Connecting top-tier talent with high growth companies.",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp),
                textAlign = TextAlign.Center
            )

            // Split Selection Cards: Student vs Company
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Student Card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (userType == "STUDENT") MaterialTheme.colorScheme.primary.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface)
                        .border(
                            width = if (userType == "STUDENT") 2.dp else 1.dp,
                            color = if (userType == "STUDENT") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable {
                            userType = "STUDENT"
                            if (skillsOrIndustry == "Developer Tools") skillsOrIndustry = ""
                        }
                        .padding(16.dp)
                ) {
                    Column {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = null,
                            tint = if (userType == "STUDENT") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Student Profile",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Apply to tasks, earn budget, connect directly.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 15.sp
                        )
                    }
                }

                // Company Card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (userType == "COMPANY") MaterialTheme.colorScheme.primary.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface)
                        .border(
                            width = if (userType == "COMPANY") 2.dp else 1.dp,
                            color = if (userType == "COMPANY") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable {
                            userType = "COMPANY"
                            if (skillsOrIndustry.isEmpty()) skillsOrIndustry = "Developer Tools"
                        }
                        .padding(16.dp)
                ) {
                    Column {
                        Icon(
                            imageVector = Icons.Default.Business,
                            contentDescription = null,
                            tint = if (userType == "COMPANY") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Company Profile",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Publish paid milestone tasks and hire talent.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 15.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Registration Form Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                    .padding(20.dp)
            ) {
                if (errorText.isNotEmpty()) {
                    Text(
                        text = errorText,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                SbxTextField(
                    value = fullName,
                    onValueChange = { fullName = it; errorText = "" },
                    label = if (userType == "STUDENT") "Your Full Name" else "Company / Org Name",
                    placeholder = if (userType == "STUDENT") "Jane Done" else "Stripe Inc.",
                    testTag = "reg_fullname"
                )

                Spacer(modifier = Modifier.height(16.dp))

                SbxTextField(
                    value = email,
                    onValueChange = { email = it; errorText = "" },
                    label = "Account Email ID",
                    placeholder = if (userType == "STUDENT") "jane@stanford.edu" else "recruiting@stripe.com",
                    testTag = "reg_email"
                )

                Spacer(modifier = Modifier.height(16.dp))

                SbxTextField(
                    value = skillsOrIndustry,
                    onValueChange = { skillsOrIndustry = it },
                    label = if (userType == "STUDENT") "Technical Skills Inventory" else "Business Industry Profile",
                    placeholder = if (userType == "STUDENT") "e.g., React, Kotlin, TypeScript" else "e.g., Fintech / DevTools",
                    testTag = "reg_skills"
                )

                Spacer(modifier = Modifier.height(16.dp))

                SbxTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = if (userType == "STUDENT") "Short Narrative Biography" else "Company Tagline / Core Bio",
                    placeholder = if (userType == "STUDENT") "Describe your active research, field, or project experience..." else "Accelerating global commerce transactions through modern APIs...",
                    singleLine = false,
                    testTag = "reg_bio"
                )

                Spacer(modifier = Modifier.height(24.dp))

                SbxButton(
                    text = "Complete Integration",
                    onClick = {
                        if (email.trim().isEmpty() || fullName.trim().isEmpty()) {
                            errorText = "Name and Email are mandatory fields."
                            return@SbxButton
                        }
                        isSubmitting = true
                        viewModel.register(
                            email = email,
                            fullName = fullName,
                            userType = userType,
                            description = description,
                            skillsOrIndustry = skillsOrIndustry
                        ) { success ->
                            isSubmitting = false
                        }
                    },
                    isLoading = isSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "register_submit_button"
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Already have an account?",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "Sign In",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable { viewModel.navigateTo(Screen.Login) }
                )
            }
        }
    }
}

// --- STUDENT DASHBOARD SCREEN ---
@Composable
fun StudentDashboardScreen(viewModel: SbxViewModel) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val filteredTasks by viewModel.filteredTasks.collectAsStateWithLifecycle()
    val activeAppsCount by viewModel.activeApplicationsCount.collectAsStateWithLifecycle()
    val allApplications by viewModel.allApplications.collectAsStateWithLifecycle()

    // Screen-specific state
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedSkillFilter by viewModel.selectedSkillFilter.collectAsStateWithLifecycle()
    val selectedDifficulty by viewModel.selectedDifficulty.collectAsStateWithLifecycle()
    val selectedOpportunityType by viewModel.selectedOpportunityType.collectAsStateWithLifecycle()
    val selectedPaymentFilter by viewModel.selectedPaymentFilter.collectAsStateWithLifecycle()

    var filtersExpanded by remember { mutableStateOf(false) }
    var feedViewMode by remember { mutableStateOf("list") } // "list", "swipe"

    // Swipe Opportunity Feed state
    val swipeIndex by viewModel.swipeIndex.collectAsStateWithLifecycle()

    // Modal declarations
    var showApplyModal by remember { mutableStateOf(false) }
    var activeTaskForApply by remember { mutableStateOf<TaskEntity?>(null) }
    var coverLetterText by remember { mutableStateOf("") }
    var isSubmittingApp by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Scaffold(
        bottomBar = { SbxStudentBottomNav(activeTab = "home", viewModel = viewModel) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            SbxTopBar(
                title = "Sbx Cadet Terminal",
                viewModel = viewModel,
                showBackButton = false
            )

            // Dynamic Progress Dashboard Bar (Linear styling)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .border(width = (0.5).dp, color = MaterialTheme.colorScheme.outline)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SbxAvatar(name = currentUser?.name ?: "Student", size = 32.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = currentUser?.name ?: "Student Cadet",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Level ${currentUser?.level ?: 1} ${when(currentUser?.level ?: 1){ 5->"Expert"; 4->"Innovator"; 3->"Builder"; 2->"Contributor"; else->"Explorer" }} • ${currentUser?.xp ?: 0} XP",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Active Gigs", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                        Text(activeAppsCount.toString().padStart(2, '0'), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Score Weight", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                        Text("${currentUser?.employabilityScore ?: 450}/1000", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                    }
                }
            }

            // Feed View Mode Picker (Stripe Tab Style)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .border(width = (0.5).dp, color = MaterialTheme.colorScheme.outline)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf(
                    Pair("list", "Gigs List Feed"),
                    Pair("swipe", "Swipe Match Feed")
                ).forEach { (mode, label) ->
                    val isSelected = feedViewMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .border(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { feedViewMode = mode }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Interactive Search and Filters Section (Highly filterable!)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .border(width = (0.5).dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    .padding(vertical = 8.dp, horizontal = 12.dp)
            ) {
                // Search field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    placeholder = { Text("Search gigs, technologies or companies...", fontSize = 12.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    leadingIcon = { Icon(Icons.Default.Search, null, modifier = Modifier.size(16.dp)) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                Icon(Icons.Default.Close, null, modifier = Modifier.size(16.dp))
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedContainerColor = MaterialTheme.colorScheme.background,
                        unfocusedContainerColor = MaterialTheme.colorScheme.background
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Clickable Filters Expand/Collapse Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { filtersExpanded = !filtersExpanded }
                        .padding(vertical = 8.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Filters",
                            tint = if (filtersExpanded || selectedCategory != "All" || selectedSkillFilter != "All" || selectedDifficulty != "All" || selectedOpportunityType != "All" || selectedPaymentFilter != "All") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Filter Opportunities",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (filtersExpanded || selectedCategory != "All" || selectedSkillFilter != "All" || selectedDifficulty != "All" || selectedOpportunityType != "All" || selectedPaymentFilter != "All") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (selectedCategory != "All" || selectedSkillFilter != "All" || selectedDifficulty != "All" || selectedOpportunityType != "All" || selectedPaymentFilter != "All") {
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                var count = 0
                                if (selectedCategory != "All") count++
                                if (selectedSkillFilter != "All") count++
                                if (selectedDifficulty != "All") count++
                                if (selectedOpportunityType != "All") count++
                                if (selectedPaymentFilter != "All") count++
                                Text(
                                    text = "$count active",
                                    fontSize = 9.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Icon(
                        imageVector = if (filtersExpanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                        contentDescription = if (filtersExpanded) "Collapse" else "Expand",
                        tint = if (filtersExpanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }

                AnimatedVisibility(
                    visible = filtersExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column {
                        Spacer(modifier = Modifier.height(4.dp))

                        // Track / Category Filters
                        Text("TRACK / CATEGORY", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 4.dp))
                        LazyRow(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(listOf("All", "AI", "Cybersecurity", "Mobile Development", "Web Development", "Data Science", "Cloud Computing")) { cat ->
                                val isSel = selectedCategory == cat
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (isSel) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent)
                                        .border(1.dp, if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                        .clickable { viewModel.selectCategory(cat) }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(cat, fontSize = 10.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium, color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Core Skill Filters
                        Text("SKILL / LANGUAGE", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 4.dp))
                        LazyRow(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(listOf("All", "Flutter", "React", "TypeScript", "Python", "Cybersecurity")) { skill ->
                                val isSel = selectedSkillFilter == skill
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (isSel) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent)
                                        .border(1.dp, if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                        .clickable { viewModel.selectSkillFilter(skill) }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(skill, fontSize = 10.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium, color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Difficulty Filters
                        Text("DIFFICULTY", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 4.dp))
                        LazyRow(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(listOf("All", "Beginner", "Intermediate", "Advanced")) { diff ->
                                val isSel = selectedDifficulty == diff
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (isSel) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent)
                                        .border(1.dp, if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                        .clickable { viewModel.selectDifficulty(diff) }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(diff, fontSize = 10.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium, color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Opportunity Type (Job Formats) Filters
                        Text("FORMAT / JOB TYPE", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 4.dp))
                        LazyRow(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(listOf("All", "Internship", "Project", "Part Time Job", "Freelance", "Volunteer")) { type ->
                                val isSel = selectedOpportunityType == type
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (isSel) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent)
                                        .border(1.dp, if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                        .clickable { viewModel.selectOpportunityType(type) }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(type, fontSize = 10.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium, color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Payment Status Filters
                        Text("COMPENSATION / PAY", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 4.dp))
                        LazyRow(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(listOf("All", "Paid Only", "Unpaid / Volunteer")) { payFilter ->
                                val isSel = selectedPaymentFilter == payFilter
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (isSel) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent)
                                        .border(1.dp, if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                        .clickable { viewModel.selectPaymentFilter(payFilter) }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(payFilter, fontSize = 10.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium, color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            // GIGS MAIN CONTAINER
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                if (feedViewMode == "list") {
                    // --- GIGS LIST VIEW (DEFAULT) ---
                    if (filteredTasks.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            SbxEmptyState(
                                title = "No Gigs Match Your Filter",
                                description = "Try selecting different tracks or skills combinations to unlock matching corporate gigs."
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item { Spacer(modifier = Modifier.height(10.dp)) }

                            items(filteredTasks) { task ->
                                val finalMatchPercent = when {
                                    task.skills.split(",").any { currentUser?.verifiedBadges?.contains(it.trim()) == true } -> 96
                                    currentUser?.cvFilename?.isNotEmpty() == true -> 91
                                    else -> 48
                                }

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(MaterialTheme.colorScheme.surface)
                                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                        .clickable { viewModel.selectTask(task.id) }
                                        .padding(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(task.companyName.take(1), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(task.companyName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Icon(Icons.Filled.CheckCircle, "Verified Sponsor", tint = Color(0xFF2563EB), modifier = Modifier.size(11.dp))
                                                }
                                                Text(task.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                            }
                                        }

                                        SbxBadge(
                                            text = task.budget,
                                            status = "success"
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(task.description, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Spacer(modifier = Modifier.height(12.dp))

                                    // MATCH SCORE SPARKLER PANEL (LITERAL SaaS)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                            .padding(8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.AutoAwesome,
                                                contentDescription = "Match Score Sparkle",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Sbx Match Rating:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("$finalMatchPercent% Match", fontSize = 11.sp, fontWeight = FontWeight.Black, color = if (finalMatchPercent>=80) Color(0xFF16A34A) else MaterialTheme.colorScheme.primary)
                                        }
                                        Text(
                                            text = "⭐ 4.9 Trust",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFEA580C)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            SbxBadge(text = task.category)
                                            SbxBadge(text = task.difficulty, status = "default")
                                        }

                                        val hasApplied = allApplications.any { it.taskId == task.id && it.studentEmail == currentUser?.email }
                                        if (hasApplied) {
                                            SbxBadge(text = "✓ APPLIED CLIENT", status = "success")
                                        } else {
                                            SbxButton(
                                                text = "Apply Quick",
                                                onClick = {
                                                    activeTaskForApply = task
                                                    coverLetterText = "I fits all company criteria. Looking forward to completing this successfully!"
                                                    showApplyModal = true
                                                },
                                                modifier = Modifier.height(32.dp),
                                                testTag = "apply_quick_btn_${task.id}"
                                            )
                                        }
                                    }
                                }
                            }
                            item { Spacer(modifier = Modifier.height(20.dp)) }
                        }
                    }
                } else {
                    // --- SWIPE WAVE FEED (SORTED BY SKILL COMPATIBILITY) ---
                    val skillsString = currentUser?.skills ?: ""
                    val swipableTasks = remember(filteredTasks, skillsString) {
                        filteredTasks.sortedByDescending { task ->
                            val userSkillsList = skillsString.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
                            val taskSkillsList = task.skills.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
                            if (userSkillsList.isEmpty() || taskSkillsList.isEmpty()) {
                                0
                            } else {
                                taskSkillsList.count { userSkillsList.contains(it) }
                            }
                        }
                    }

                    if (swipableTasks.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            SbxEmptyState(
                                title = "Wave Feed Dry",
                                description = "No opportunities align with the selected filters."
                            )
                        }
                    } else {
                        val activeIdx = swipeIndex % swipableTasks.size
                        val swTask = swipableTasks[activeIdx]

                        // Compatibility percentage for display card
                        val compatibilityPercentage = if (skillsString.isEmpty()) {
                            50
                        } else {
                            val userSkillsList = skillsString.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
                            val taskSkillsList = swTask.skills.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
                            val matchedCount = taskSkillsList.count { userSkillsList.contains(it) }
                            if (taskSkillsList.isEmpty()) 100 else ((matchedCount.toFloat() / taskSkillsList.size.toFloat()) * 100).toInt().coerceIn(40, 100)
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "SBX WAVE FEED • SORTED BY SKILLS MATCH",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                            Text(
                                text = "Highly compatible jobs are automatically sorted to the top.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                                    .padding(24.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Header Info
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(swTask.companyName.take(1), fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(swTask.companyName, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Filled.CheckCircle,
                                                    contentDescription = "Verified Sponsor",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Verified Corporate Partner", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                                            }
                                        }
                                    }

                                    SbxBadge(text = swTask.budget, status = "success")
                                }

                                // Content Center
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    // Compatibility Banner
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Top Compatibility: $compatibilityPercentage% Skills Match",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Text(
                                        text = swTask.title,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        lineHeight = 24.sp
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = swTask.description,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 18.sp
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    HorizontalDivider()
                                    Spacer(modifier = Modifier.height(12.dp))

                                    // TRUST ANALYSIS INDICATORS
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("PAYOUT TRUST", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Filled.Star,
                                                    contentDescription = "Star",
                                                    tint = Color(0xFFEAB308),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("4.9 out of 5", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("SPEED / TURNAROUND", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Filled.FlashOn,
                                                    contentDescription = "Bolt",
                                                    tint = Color(0xFFEAB308),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("98% (Avg 2 days)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }

                                // Actions Bottom Swiper
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Left button Skip
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f))
                                            .border(1.5.dp, MaterialTheme.colorScheme.error, CircleShape)
                                            .clickable { viewModel.nextSwipe() },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Skip Card",
                                            tint = MaterialTheme.colorScheme.onErrorContainer,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }

                                    // Apply/Interest Right button
                                    val hasApplied = allApplications.any { it.taskId == swTask.id && it.studentEmail == currentUser?.email }
                                    if (hasApplied) {
                                        Box(
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFDCFCE7))
                                                .border(1.5.dp, Color(0xFF16A34A), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = "Applied",
                                                tint = Color(0xFF16A34A),
                                                modifier = Modifier.size(32.dp)
                                            )
                                        }
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary)
                                                .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                                .clickable {
                                                    activeTaskForApply = swTask
                                                    coverLetterText = "I saw this card on the Wave Swipe feed! I would love to solve this task immediately."
                                                    showApplyModal = true
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = "Fast Signup Interest",
                                                tint = Color.White,
                                                modifier = Modifier.size(32.dp)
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
    }

    // Interactive Fast Sign-Up Application Modal (With cover letter form)
    if (showApplyModal && activeTaskForApply != null) {
        val activeTask = activeTaskForApply!!
        AlertDialog(
            onDismissRequest = { showApplyModal = false },
            confirmButton = {
                SbxButton(
                    text = "Submit Application",
                    onClick = {
                        isSubmittingApp = true
                        viewModel.applyToTask(activeTask.id, coverLetterText) {
                            isSubmittingApp = false
                            showApplyModal = false
                        }
                    },
                    isLoading = isSubmittingApp,
                    testTag = "submit_application_button"
                )
            },
            dismissButton = {
                SbxSecondaryButton(
                    text = "Cancel",
                    onClick = { showApplyModal = false }
                )
            },
            title = {
                Text(
                    text = "Apply for ${activeTask.title}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Introduce yourself with a brief narrative cover letter highlighting alignment with the company criteria.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    SbxTextField(
                        value = coverLetterText,
                        onValueChange = { coverLetterText = it },
                        label = "Focus Statement & Intent",
                        placeholder = "Hi, I am Jane. I built checkout flows with React Native before...",
                        singleLine = false,
                        testTag = "cover_letter_input"
                    )
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

// --- OLD STUDENT DASHBOARD SCREEN ---
@Composable
fun OldStudentDashboardScreen(viewModel: SbxViewModel) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val filteredTasks by viewModel.filteredTasks.collectAsStateWithLifecycle()
    val activeAppsCount by viewModel.activeApplicationsCount.collectAsStateWithLifecycle()
    val completedCount by viewModel.completedTasksCount.collectAsStateWithLifecycle()
    val allApplications by viewModel.allApplications.collectAsStateWithLifecycle()

    // Screen-specific state
    var searchInput by remember { mutableStateOf("") }
    var activeSubTab by remember { mutableStateOf("center") } // "center", "mentor", "swipe", "leaderboard"

    // Quiz states gathered from SbxViewModel
    val activeQuizType by viewModel.activeAssessment.collectAsStateWithLifecycle()
    val quizAnswers by viewModel.quizAnswers.collectAsStateWithLifecycle()
    val quizResultState by viewModel.quizResultState.collectAsStateWithLifecycle()

    // AI Mentor state
    val mentorMessages by viewModel.aiMentorMessages.collectAsStateWithLifecycle()
    var mentorInputText by remember { mutableStateOf("") }

    // Swipe Opportunity Feed state
    val swipeIndex by viewModel.swipeIndex.collectAsStateWithLifecycle()

    // University Ranks state
    val universityRanks by viewModel.universityRanks.collectAsStateWithLifecycle()

    // Modal declarations
    var showApplyModal by remember { mutableStateOf(false) }
    var activeTaskForApply by remember { mutableStateOf<TaskEntity?>(null) }
    var coverLetterText by remember { mutableStateOf("") }
    var isSubmittingApp by remember { mutableStateOf(false) }

    // Challenge registration state
    var challengeDocUrl by remember { mutableStateOf("") }
    var enteredChallengeTitle by remember { mutableStateOf("") }
    var challengeSuccessState by remember { mutableStateOf(false) }

    // Simulated local upload states
    var isUploadingCv by remember { mutableStateOf(false) }
    var selectedCvFile by remember { mutableStateOf("") }
    var githubInput by remember { mutableStateOf("") }
    var linkedinInput by remember { mutableStateOf("") }

    // Joint Team state
    var newTeamNameInput by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    Scaffold(
        bottomBar = { SbxStudentBottomNav(activeTab = "home", viewModel = viewModel) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            SbxTopBar(
                title = "Sbx Cadet Terminal",
                viewModel = viewModel,
                showBackButton = false
            )

            // Dynamic Progress Dashboard Bar (Linear styling)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .border(width = (0.5).dp, color = MaterialTheme.colorScheme.outline)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SbxAvatar(name = currentUser?.name ?: "Student", size = 32.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = currentUser?.name ?: "Student Cadet",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Level ${currentUser?.level ?: 1} ${when(currentUser?.level ?: 1){ 5->"Expert"; 4->"Innovator"; 3->"Builder"; 2->"Contributor"; else->"Explorer" }} • ${currentUser?.xp ?: 0} XP",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Active Gigs", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                        Text(activeAppsCount.toString().padStart(2, '0'), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Score Weight", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                        Text("${currentUser?.employabilityScore ?: 450}/1000", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                    }
                }
            }

            // Sub-navigation interior tab menu (Stripe Dashboard Style)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .border(width = (0.5).dp, color = MaterialTheme.colorScheme.outline)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    Triple("center", "🛠️ Command Center", "Dashboard controls"),
                    Triple("mentor", "🤖 AI Career Mentor", "AI Counseling"),
                    Triple("swipe", "🔥 Swipe Feed", "Quick Gigs"),
                    Triple("leaderboard", "🏆 Campus & Contests", "Regional rankings")
                ).forEach { (tabId, label, desc) ->
                    val isSelected = activeSubTab == tabId
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else Color.Transparent)
                            .border(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f) else Color.Transparent,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { activeSubTab = tabId }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = label.substringBefore(" ").ifEmpty { label },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = label.substringAfter(" "),
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // MAIN INTERIOR BODY DESIGNS
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                when (activeSubTab) {
                    "center" -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp)
                        ) {
                            // --- EMPLOYABILITY SCORE PANEL ---
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                    .padding(20.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "EMPLOYABILITY ALIGNMENT RATING",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            letterSpacing = 1.sp
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "Corporate Trust Index",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.size(54.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            progress = (currentUser?.employabilityScore ?: 450) / 1000f,
                                            color = Color(0xFF16A34A),
                                            strokeWidth = 5.dp,
                                            trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Text(
                                            text = "${currentUser?.employabilityScore ?: 450}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFF16A34A)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                Divider()
                                Spacer(modifier = Modifier.height(10.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.TrendingUp,
                                        contentDescription = "Trend Icon",
                                        tint = Color(0xFF16A34A),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if ((currentUser?.employabilityScore ?: 450) >= 800) {
                                            "Excellent Score. Highly targeted by Stripe and FIGMA recruiters!"
                                        } else {
                                            "Target suggestion: Upload CV and take mini assessments to reach the 800+ tier."
                                        },
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // EARN WHILE LEARNING MODE TOGGLER
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Earn While Learning Mode",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Prioritizes junior, mentor-supported, error-tolerant gigs with step-by-step guidance.",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            lineHeight = 14.sp
                                        )
                                    }
                                    Switch(
                                        checked = currentUser?.earnWhileLearningMode == true,
                                        onCheckedChange = { viewModel.toggleEarnWhileLearning() }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // --- REAL-TIME SPONSOR SIMULATOR ---
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.03f)
                                )
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Campaign,
                                            contentDescription = "Simulate",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "REAL-TIME MVP SANDBOX DEMO",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.primary,
                                            letterSpacing = 0.5.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "To test instant synchronization, simulate a real-time sponsor task post. A live notification panel will drop down in real-time and list the task immediately across your feed!",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 15.sp
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    SbxButton(
                                        text = "Simulate Sponsor Live Upload ⚡",
                                        onClick = {
                                            viewModel.simulateLiveCompanyUpload()
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        testTag = "simulate_live_post_button"
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // --- CV / LINKEDIN AI SCANNING UPLOAD ---
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                    .padding(20.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.DocumentScanner,
                                        contentDescription = "Scanner",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "AI CV & PROFILE PARSER ORACLE",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 12.sp,
                                        letterSpacing = 0.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Instantly link your CV, GitHub repository, and LinkedIn. Sbx AI automatically parses professional coordinates to unlock custom 92%+ corporate match recommenders.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 16.sp
                                )

                                Spacer(modifier = Modifier.height(14.dp))
                                Divider()
                                Spacer(modifier = Modifier.height(14.dp))

                                if (currentUser?.cvFilename?.isNotEmpty() == true) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF22C55E).copy(alpha = 0.08f))
                                            .border(1.dp, Color(0xFF22C55E).copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.VerifiedUser, null, tint = Color(0xFF16A34A))
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "AI Matcher Active: ${currentUser?.cvFilename}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF16A34A)
                                            )
                                            Text(
                                                text = "Matched Skills: Flutter SDK, Firebase Sync, TypeScript API.",
                                                fontSize = 11.sp,
                                                color = Color(0xFF15803D)
                                            )
                                        }
                                    }
                                } else {
                                    // Simulation forms
                                    Text("SELECT CV/RESUME FILE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        listOf("Resume_Stanford_CS.pdf", "CV_NileUniv_Mobile_Dev.pdf", "Portfolio_Flutter_Final.pdf").forEach { file ->
                                            val isSelected = selectedCvFile == file
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                                    .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                                                    .clickable { selectedCvFile = file }
                                                    .padding(10.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(file, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))
                                    SbxTextField(
                                        value = githubInput,
                                        onValueChange = { githubInput = it },
                                        label = "GitHub Handle URL",
                                        placeholder = "github.com/yourhandle"
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    SbxTextField(
                                        value = linkedinInput,
                                        onValueChange = { linkedinInput = it },
                                        label = "LinkedIn Profile URL",
                                        placeholder = "linkedin.com/in/yourhandle"
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))
                                    SbxButton(
                                        text = if (isUploadingCv) "AI Oracle Parsing..." else "Register AI Coordinates (+120 Score Rating)",
                                        onClick = {
                                            if (selectedCvFile.isEmpty()) {
                                                selectedCvFile = "Resume_Stanford_CS.pdf"
                                            }
                                            isUploadingCv = true
                                            scope.launch {
                                                delay(1200)
                                                viewModel.simulateCvUpload(selectedCvFile, githubInput, linkedinInput)
                                                isUploadingCv = false
                                            }
                                        },
                                        isLoading = isUploadingCv,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // --- DIRECT QUIZ MINI-ASSESSMENT CERTIFICATION ---
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                    .padding(20.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = "Verified Icon",
                                        tint = Color(0xFF16A34A),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "VERIFIED SKILLS ASSESSMENT CENTER",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 12.sp,
                                        letterSpacing = 0.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Pass swift technical mini assessments verified directly by partner companies to pin 'Verified Badges' on your profile. Verified candidates hold massive priority in recruitment matching.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 16.sp
                                )

                                Spacer(modifier = Modifier.height(14.dp))
                                Divider()
                                Spacer(modifier = Modifier.height(14.dp))

                                if (activeQuizType == null) {
                                    // List available quizzes
                                    Text(
                                        text = "TAUGHT MILITARY ASSESSMENTS UNLOCKED",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(bottom = 10.dp)
                                    )

                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf(
                                            Pair("Flutter", "Darts async loops & state machines"),
                                            Pair("React", "Next.js UI reconciliation & server states"),
                                            Pair("AI", "Transformers, weights configurations, LLM parameters"),
                                            Pair("Cybersecurity", "OWASP, session token injections, JWT scopes")
                                        ).forEach { (quiz, desc) ->
                                            val hasBadge = currentUser?.verifiedBadges?.contains(quiz) == true
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(if (hasBadge) Color(0xFF22C55E).copy(alpha = 0.05f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                                                    .border(1.dp, if (hasBadge) Color(0xFF22C55E).copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                                    .clickable { viewModel.startAssessment(quiz) }
                                                    .padding(12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text(quiz, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                        if (hasBadge) {
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Text("✓ COMPLETED", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                                                        }
                                                    }
                                                    Text(desc, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                Icon(
                                                    imageVector = if (hasBadge) Icons.Filled.CheckCircle else Icons.Filled.ChevronRight,
                                                    contentDescription = "Arrow",
                                                    tint = if (hasBadge) Color(0xFF16A34A) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    // RENDER CURRENT QUIZ
                                    val quizName = activeQuizType ?: "Selected Assessment"
                                    val questionsList = viewModel.assessmentsMap[quizName] ?: emptyList()

                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "ACTIVE ASSESSMENT: $quizName",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )

                                            IconButton(onClick = { viewModel.closeAssessment() }, modifier = Modifier.size(24.dp)) {
                                                Icon(Icons.Filled.Close, null, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(12.dp))

                                        questionsList.forEachIndexed { qIdx, question ->
                                            Text(
                                                text = "${qIdx + 1}. ${question.text}",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))

                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                question.options.forEachIndexed { optIdx, option ->
                                                    val isSelected = quizAnswers[qIdx] == optIdx
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f))
                                                            .border(
                                                                1.dp,
                                                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                                                RoundedCornerShape(8.dp)
                                                            )
                                                            .clickable { viewModel.selectQuizAnswer(qIdx, optIdx) }
                                                            .padding(10.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        RadioButton(
                                                            selected = isSelected,
                                                            onClick = { viewModel.selectQuizAnswer(qIdx, optIdx) },
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text(option, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(14.dp))
                                        }

                                        Divider()
                                        Spacer(modifier = Modifier.height(12.dp))

                                        if (quizResultState == "PASSED") {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFF22C55E).copy(alpha = 0.1f))
                                                    .padding(12.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "✓ Congratulations! Gained Skill Badge for $quizName and +150 XP!",
                                                    color = Color(0xFF16A34A),
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(10.dp))
                                            SbxButton(
                                                text = "Completed: Close Test",
                                                onClick = { viewModel.closeAssessment() },
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        } else if (quizResultState == "FAILED") {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFFEF4444).copy(alpha = 0.1f))
                                                    .padding(12.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "❌ Failed. Some answers were incorrect. Please review the material and try again!",
                                                    color = Color(0xFFDC2626),
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(10.dp))
                                            SbxSecondaryButton(
                                                text = "Reset & Try Again",
                                                onClick = { viewModel.startAssessment(quizName) },
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        } else {
                                            val answeredAll = quizAnswers.size == questionsList.size
                                            SbxButton(
                                                text = "Verify Answers & Claim Badge",
                                                onClick = { viewModel.submitAssessmentQuiz() },
                                                enabled = answeredAll,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // --- JOINT TEAM FORMATION (Killer Feature #9) ---
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                    .padding(20.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Groups,
                                        contentDescription = "Groups",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "REGIONAL TEAM PROJECT MATCH",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 12.sp,
                                        letterSpacing = 0.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Form a syndicate with developers, designers, and marketers. Apply for grand multi-role company problems jointly.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 16.sp
                                )

                                Spacer(modifier = Modifier.height(12.dp))
                                Divider()
                                Spacer(modifier = Modifier.height(12.dp))

                                if (currentUser?.teamName?.isNotEmpty() == true) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Groups, null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "Your Linked Syndicate: '${currentUser?.teamName}'",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "Sbx multi-role matching algorithm is active for team requests.",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = newTeamNameInput,
                                            onValueChange = { newTeamNameInput = it },
                                            placeholder = { Text("Syndicate project name (e.g. ECU Hackers)", fontSize = 12.sp) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                            )
                                        )
                                        SbxButton(
                                            text = "Form Team",
                                            onClick = {
                                                viewModel.registerTeam(newTeamNameInput)
                                                newTeamNameInput = ""
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // --- RECOMMENDED OPPORTUNITIES SECTIONS ---
                            Text(
                                text = "RECOMMENDED CORPORATE GIGS",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            if (filteredTasks.isEmpty()) {
                                SbxEmptyState(
                                    title = "No Matching Gigs Found",
                                    description = "Try toggling off 'Earn while learning' mode or searching a different keyword."
                                )
                            } else {
                                filteredTasks.forEach { task ->
                                    // Match Score formula display helper
                                    val isVerifiedTask = task.skills.split(",").any { widget ->
                                        currentUser?.verifiedBadges?.contains(widget.trim()) == true
                                    }
                                    val hasCV = currentUser?.cvFilename?.isNotEmpty() == true
                                    
                                    val finalMatchPercent = when {
                                        isVerifiedTask -> 96
                                        hasCV -> 91
                                        else -> 48
                                    }

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(MaterialTheme.colorScheme.surface)
                                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                            .clickable { viewModel.selectTask(task.id) }
                                            .padding(16.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(task.companyName.take(1), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                                }
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text(task.companyName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Icon(Icons.Filled.CheckCircle, "Verified Sponsor", tint = Color(0xFF2563EB), modifier = Modifier.size(11.dp))
                                                    }
                                                    Text(task.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                                }
                                            }

                                            SbxBadge(
                                                text = task.budget,
                                                status = "success"
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(task.description, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        Spacer(modifier = Modifier.height(12.dp))

                                        // MATCH SCORE SPARKLER PANEL (LITERAL SaaS)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                                .padding(8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.AutoAwesome,
                                                    contentDescription = "Match Score Sparkle",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("AI Match Score Rating:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("$finalMatchPercent% Match", fontSize = 11.sp, fontWeight = FontWeight.Black, color = if (finalMatchPercent>=80) Color(0xFF16A34A) else MaterialTheme.colorScheme.primary)
                                            }
                                            Text(
                                                text = "⭐ 4.9 Trust Rating",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFEA580C)
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                SbxBadge(text = task.category)
                                                if (task.difficulty == "Beginner" || task.difficulty == "Intermediate") {
                                                    SbxBadge(text = "Low Friction", status = "success")
                                                }
                                            }

                                            // Quick interactive apply check
                                            val hasApplied = allApplications.any { it.taskId == task.id && it.studentEmail == currentUser?.email }
                                            if (hasApplied) {
                                                SbxBadge(text = "✓ APPLIED CLIENT", status = "success")
                                            } else {
                                                SbxSecondaryButton(
                                                    text = "Fast Sign-Up",
                                                    onClick = {
                                                        activeTaskForApply = task
                                                        coverLetterText = ""
                                                        showApplyModal = true
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "mentor" -> {
                        // --- INTERACTIVE AI CAREER MENTOR (Killer Feature #5) ---
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                        ) {
                            // AI Header
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "AI Sparkle Header",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("SBX CO-PILOT CAREER COUNSELOR", fontSize = 13.sp, fontWeight = FontWeight.Black)
                                    Text("Generative model custom aligned to Stanford & Nile CS syllabi.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }

                            Divider()

                            // Chat scroll
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                reverseLayout = false
                            ) {
                                items(mentorMessages) { message ->
                                    val isAi = message.sender == "AI"
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = if (isAi) Alignment.Start else Alignment.End
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(
                                                    RoundedCornerShape(
                                                        topStart = 12.dp,
                                                        topEnd = 12.dp,
                                                        bottomStart = if (isAi) 0.dp else 12.dp,
                                                        bottomEnd = if (isAi) 12.dp else 0.dp
                                                    )
                                                )
                                                .background(
                                                    if (isAi) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                                    else MaterialTheme.colorScheme.primary
                                                )
                                                .padding(12.dp)
                                                .widthIn(max = 280.dp)
                                        ) {
                                            Text(
                                                text = message.content,
                                                fontSize = 13.sp,
                                                lineHeight = 17.sp,
                                                color = if (isAi) MaterialTheme.colorScheme.onSurface else Color.White
                                            )
                                        }
                                        Text(
                                            text = if (isAi) "Sbx Mentor Aligned" else "You",
                                            fontSize = 9.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            // Preset Suggestion Chips
                            Text(
                                text = "QUICK ASSISTANT INQUIRIES",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            LazyRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(
                                    listOf(
                                        "Optimize my CV credentials",
                                        "Recommend next skills to study",
                                        "Explain my current XP level",
                                        "How to pass assessment badges"
                                    )
                                ) { phrase ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                                            .clickable { viewModel.askAiMentor(phrase) }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(phrase, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))

                            // Custom Input Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, MaterialTheme.colorScheme.outline)
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = mentorInputText,
                                    onValueChange = { mentorInputText = it },
                                    placeholder = { Text("Ask career path or certification advice...", fontSize = 13.sp) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                        focusedBorderColor = MaterialTheme.colorScheme.primary
                                    )
                                )

                                IconButton(
                                    onClick = {
                                        if (mentorInputText.trim().isNotEmpty()) {
                                            viewModel.askAiMentor(mentorInputText)
                                            mentorInputText = ""
                                        }
                                    },
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                ) {
                                    Icon(Icons.Filled.ArrowUpward, null, tint = Color.White)
                                }
                            }
                        }
                    }

                    "swipe" -> {
                        // --- SWIPE OPPORTUNITY FEED (TikTok Style, Killer Feature #15) ---
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "SBX GIG WAVE FEED",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 2.sp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            Text(
                                text = "Quick Swipe or tap card to apply directly.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            if (filteredTasks.isEmpty()) {
                                SbxEmptyState(title = "Wave alignment dry", description = "No active swipable opportunities at this hour.")
                            } else {
                                val activeIdx = swipeIndex % filteredTasks.size
                                val swTask = filteredTasks[activeIdx]

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(MaterialTheme.colorScheme.surface)
                                        .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                                        .padding(24.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    // Header Info
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(swTask.companyName.take(1), fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(swTask.companyName, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                                Text("🏢 Verified Corporate Partner", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                                            }
                                        }

                                        SbxBadge(text = swTask.budget, status = "success")
                                    }

                                    // Content Center
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = swTask.title,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            lineHeight = 24.sp
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = swTask.description,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            lineHeight = 18.sp
                                        )
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Divider()
                                        Spacer(modifier = Modifier.height(12.dp))

                                        // TRUST ANALYSIS INDICATORS
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("PAYOUT TRUST", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text("⭐ 4.9 out of 5", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("SPEED", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text("⚡ 98% (Avg 2 days)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }

                                    // Actions Bottom Swiper
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Left button Skip
                                        IconButton(
                                            onClick = { viewModel.nextSwipe() },
                                            modifier = Modifier
                                                .size(54.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                        ) {
                                            Icon(Icons.Filled.Close, "Skip Card", tint = Color.Red, modifier = Modifier.size(24.dp))
                                        }

                                        // Apply/Interest Right button
                                        IconButton(
                                            onClick = {
                                                activeTaskForApply = swTask
                                                coverLetterText = "I saw this card on the Wave Swipe feed! I would love to solve this task immediately."
                                                showApplyModal = true
                                            },
                                            modifier = Modifier
                                                .size(60.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary)
                                        ) {
                                            Icon(Icons.Filled.Check, "Fast Signup Interest", tint = Color.White, modifier = Modifier.size(28.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "leaderboard" -> {
                        // --- REGIONAL CAMPUS LEADERBOARD & Hackathons ---
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp)
                        ) {
                            // --- REGIONAL CAMPUS CHAMPIONSHIP (Killer Feature #11) ---
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                    .padding(20.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.EmojiEvents,
                                        contentDescription = "Leaderboard Trophy",
                                        tint = Color(0xFFEA580C),
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "SBX REGIONAL CAMPUS WAR",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 12.sp,
                                        letterSpacing = 1.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "Students compile points from accepted corporate milestones to elevate their regional university rank.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                                )
                                Divider()
                                Spacer(modifier = Modifier.height(12.dp))

                                universityRanks.forEachIndexed { rIdx, rank ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (rank.name.contains("Stanford") || rank.name.contains("Nile"))
                                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                                                else Color.Transparent
                                            )
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "${rIdx + 1}.",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Black,
                                                color = when (rIdx + 1) {
                                                    1 -> Color(0xFFD97706)
                                                    2 -> Color(0xFF475569)
                                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                modifier = Modifier.width(20.dp)
                                            )
                                            Column {
                                                Text(rank.name, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                Text("${rank.activeStudents} active cadets enrolled", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }

                                        SbxBadge(
                                            text = "${rank.points} PTS",
                                            status = if (rIdx == 0) "success" else "default"
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // --- CORPORATE CHALLENGE MONTHLY HACKATHONS (Killer Feature #12) ---
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                    .padding(20.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.primary)
                                        .padding(16.dp)
                                ) {
                                    Column {
                                        SbxBadge(text = "GOOGLE SPONSORED HACKATHON WEEK", status = "success")
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Build Gemini Assistant Widget",
                                            fontWeight = FontWeight.Black,
                                            fontSize = 18.sp,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "Compile custom Jetpack Compose widgets triggering remote LLM APIs on local JVM emulator. Highly scrutinized by senior sponsors.",
                                            fontSize = 12.sp,
                                            color = Color.White.copy(alpha = 0.85f),
                                            lineHeight = 16.sp,
                                            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Sponsor Prize: $500 USD", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFCD34D))
                                            Text("Deadline: End of Month", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color.White)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                Text("SUBMIT CONTEST SOLUTION SOURCE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(6.dp))

                                if (challengeSuccessState) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF22C55E).copy(alpha = 0.12f))
                                            .padding(12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("✓ Code solution submitted to Google! Gained +220 HackXP instantly.", color = Color(0xFF16A34A), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    SbxTextField(
                                        value = challengeDocUrl,
                                        onValueChange = { challengeDocUrl = it },
                                        label = "GitHub Repository Submission Code URL",
                                        placeholder = "github.com/yourhandle/gemini-widget"
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    SbxButton(
                                        text = "Ship Project Solution (+220 HackXP)",
                                        onClick = {
                                            if (challengeDocUrl.trim().isNotEmpty()) {
                                                viewModel.submitChallengeEntry("Google Build Gemini Assistant", challengeDocUrl) {
                                                    challengeDocUrl = ""
                                                    challengeSuccessState = true
                                                }
                                            }
                                        },
                                        enabled = challengeDocUrl.trim().isNotEmpty(),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Interactive Fast Sign-Up Application Modal (With cover letter form)
    if (showApplyModal && activeTaskForApply != null) {
        val activeTask = activeTaskForApply!!
        AlertDialog(
            onDismissRequest = { showApplyModal = false },
            confirmButton = {
                SbxButton(
                    text = "Submit Application",
                    onClick = {
                        isSubmittingApp = true
                        viewModel.applyToTask(activeTask.id, coverLetterText) {
                            isSubmittingApp = false
                            showApplyModal = false
                        }
                    },
                    isLoading = isSubmittingApp,
                    testTag = "submit_application_button"
                )
            },
            dismissButton = {
                SbxSecondaryButton(
                    text = "Cancel",
                    onClick = { showApplyModal = false }
                )
            },
            title = {
                Text(
                    text = "Apply for ${activeTask.title}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Introduce yourself with a brief narrative cover letter highlighting alignment with the company criteria.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    SbxTextField(
                        value = coverLetterText,
                        onValueChange = { coverLetterText = it },
                        label = "Focus Statement & Intent",
                        placeholder = "Hi, I am Jane. I built checkout flows with React Native before...",
                        singleLine = false,
                        testTag = "cover_letter_input"
                    )
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

// --- TASKS LIST SCREEN ---
@Composable
fun TasksListScreen(viewModel: SbxViewModel) {
    val tasks by viewModel.filteredTasks.collectAsStateWithLifecycle()
    val rawTasks by viewModel.allTasks.collectAsStateWithLifecycle()
    
    val searchVal by viewModel.searchQuery.collectAsStateWithLifecycle()
    val activeCat by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val activeDiff by viewModel.selectedDifficulty.collectAsStateWithLifecycle()
    val remoteState by viewModel.remoteOnly.collectAsStateWithLifecycle()
    val activeOppType by viewModel.selectedOpportunityType.collectAsStateWithLifecycle()
    val activePayment by viewModel.selectedPaymentFilter.collectAsStateWithLifecycle()
    val allApplications by viewModel.allApplications.collectAsStateWithLifecycle()

    var showAdvancedFilters by remember { mutableStateOf(false) }
    var activeSubTab by remember { mutableStateOf("view_all") } // "view_all", "active", "pending"

    // Filter applications for current layout
    val activeApps = allApplications.filter {
        it.status.equals("Accepted", ignoreCase = true) ||
        it.status.equals("Interviewing", ignoreCase = true) ||
        it.status.equals("Interview Scheduled", ignoreCase = true) ||
        it.status.equals("In Progress", ignoreCase = true)
    }
    val pendingApps = allApplications.filter {
        it.status.equals("Pending", ignoreCase = true)
    }

    Scaffold(
        bottomBar = { SbxStudentBottomNav(activeTab = "tasks", viewModel = viewModel) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            SbxTopBar(title = "Task Board Hub", viewModel = viewModel, showBackButton = true)

            // Dynamic Segmented Sub-Tab Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // View All Switcher Button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (activeSubTab == "view_all") MaterialTheme.colorScheme.primary else Color.Transparent)
                        .clickable { activeSubTab = "view_all" }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search icon",
                            tint = if (activeSubTab == "view_all") Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "View All",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (activeSubTab == "view_all") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Active Switcher Button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (activeSubTab == "active") MaterialTheme.colorScheme.primary else Color.Transparent)
                        .clickable { activeSubTab = "active" }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (activeSubTab == "active") Color.White.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = activeApps.size.toString(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (activeSubTab == "active") Color.White else MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Active Gigs",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (activeSubTab == "active") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Pending Switcher Button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (activeSubTab == "pending") MaterialTheme.colorScheme.primary else Color.Transparent)
                        .clickable { activeSubTab = "pending" }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (activeSubTab == "pending") Color.White.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = pendingApps.size.toString(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (activeSubTab == "pending") Color.White else MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Pending",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (activeSubTab == "pending") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // content depends on the selected sub-tab
            when (activeSubTab) {
                "view_all" -> {
                    // Raw Categorical Chips List (Only for View All)
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .border(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                            .padding(vertical = 10.dp, horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val categories = listOf("All", "AI", "Cybersecurity", "Mobile Development", "Web Development", "Data Science", "Cloud Computing")
                        items(categories) { cat ->
                            val isSelected = activeCat.equals(cat, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { viewModel.selectCategory(cat) }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cat,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.padding(16.dp)) {
                        // Main Search Box with Toggle Advance chip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = searchVal,
                                onValueChange = { viewModel.updateSearchQuery(it) },
                                placeholder = { Text("Filter gigs...", fontSize = 14.sp) },
                                leadingIcon = { Icon(Icons.Default.FilterList, null) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                )
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (showAdvancedFilters) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                                    .clickable { showAdvancedFilters = !showAdvancedFilters },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = "Tune Filters",
                                    tint = if (showAdvancedFilters) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        // Advanced Filtering Drawer Block (With clean Opportunity Type and Payment Type Filters!)
                        AnimatedVisibility(visible = showAdvancedFilters) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Filter Opportunities",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                // REMOTE SWITCH
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Show Remote Tasks Only",
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Switch(
                                        checked = remoteState,
                                        onCheckedChange = { viewModel.setRemoteOnly(it) }
                                    )
                                }

                                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                                // OPPORTUNITY TYPES LIST (internships, gigs, projects, part-time)
                                Column {
                                    Text(
                                        "Gig/Opportunity Format",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    LazyRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        items(listOf("All", "Internship", "Project", "Part Time Job", "Freelance", "Volunteer")) { opt ->
                                            val isSelected = activeOppType.equals(opt, ignoreCase = true)
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent)
                                                    .border(
                                                        width = 1.dp,
                                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                                        shape = RoundedCornerShape(8.dp)
                                                    )
                                                    .clickable { viewModel.selectOpportunityType(opt) }
                                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = opt,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }

                                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                                // PAYMENT PARAMETERS (paid & unpaid)
                                Column {
                                    Text(
                                        "Payout / Compensation Status",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        listOf("All", "Paid Only", "Unpaid / Volunteer").forEach { payFilter ->
                                            val isSelected = activePayment.equals(payFilter, ignoreCase = true)
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent)
                                                    .border(
                                                        width = 1.dp,
                                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                                        shape = RoundedCornerShape(6.dp)
                                                    )
                                                    .clickable { viewModel.selectPaymentFilter(payFilter) }
                                                    .padding(vertical = 6.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = payFilter,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }

                                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                                // DIFFICULTY LEVEL
                                Column {
                                    Text(
                                        "Difficulty level Scale",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        listOf("All", "Beginner", "Intermediate", "Advanced").forEach { diff ->
                                            val isSelected = activeDiff.equals(diff, ignoreCase = true)
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent)
                                                    .border(
                                                        width = 1.dp,
                                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                                        shape = RoundedCornerShape(6.dp)
                                                    )
                                                    .clickable { viewModel.selectDifficulty(diff) }
                                                    .padding(vertical = 6.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = diff,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Tasks Lazy Feed
                        if (tasks.isEmpty()) {
                            SbxEmptyState(
                                title = "No Matches Found",
                                description = "Try expanding your keywords, toggling remote, or resetting your filter parameters.",
                                icon = Icons.Default.Search,
                                actionText = "Reset Filter Parameters",
                                onActionClick = {
                                    viewModel.updateSearchQuery("")
                                    viewModel.selectCategory("All")
                                    viewModel.selectDifficulty("All")
                                    viewModel.setRemoteOnly(false)
                                    viewModel.selectOpportunityType("All")
                                    viewModel.selectPaymentFilter("All")
                                }
                            )
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(tasks) { task ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.surface)
                                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                            .clickable { viewModel.selectTask(task.id) }
                                            .padding(16.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(32.dp)
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        task.companyName.take(1).uppercase(),
                                                        color = MaterialTheme.colorScheme.primary,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column {
                                                    Text(
                                                        task.companyName,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    Text(
                                                        task.title,
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            SbxBadge(text = task.budget, status = "success")
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = task.description,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        Spacer(modifier = Modifier.height(12.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                SbxBadge(text = task.difficulty)
                                                if (task.isRemote) {
                                                    SbxBadge(text = "Remote Task", status = "success")
                                                }
                                            }
                                            Text(
                                                text = "Due " + task.deadline,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "active" -> {
                    // Active Gigs Screen (Accepted or Interviewing)
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Active Indicator",
                                tint = Color(0xFF16A34A),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Your Active Tech Gigs",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "These contracts are currently active or undergoing interview loops. Communicate directly with corporate sponsors to secure high-priority review.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        if (activeApps.isEmpty()) {
                            SbxEmptyState(
                                title = "No Active Gigs Yet",
                                description = "Apply to tasks via the swipe deck or task grid to initiate collaboration.",
                                icon = Icons.Default.AssignmentTurnedIn,
                                actionText = "Browse Available Gigs",
                                onActionClick = { activeSubTab = "view_all" }
                            )
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(activeApps) { app ->
                                    val matchedTask = rawTasks.find { it.id == app.taskId }
                                    if (matchedTask != null) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(MaterialTheme.colorScheme.surface)
                                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                                .clickable { viewModel.selectTask(matchedTask.id) }
                                                .padding(16.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(matchedTask.companyName, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                                    Text(matchedTask.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                                }
                                                SbxBadge(
                                                    text = app.status.uppercase(),
                                                    status = if (app.status.contains("Accepted", ignoreCase = true)) "success" else "warning"
                                                )
                                            }
                                            
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                                            Spacer(modifier = Modifier.height(12.dp))

                                            // Work Progress Steps Indicator
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                                    Icon(Icons.Default.Upload, null, tint = Color(0xFF16A34A), modifier = Modifier.size(16.dp))
                                                    Text("Applied", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                                }
                                                Box(modifier = Modifier.weight(0.5f).height(1.5.dp).background(Color(0xFF16A34A)))
                                                
                                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                                    val isSelectedState = app.status.contains("Interview", ignoreCase = true) || app.status.contains("Accept", ignoreCase = true)
                                                    Icon(
                                                        imageVector = Icons.Default.Chat, 
                                                        contentDescription = null, 
                                                        tint = if (isSelectedState) Color(0xFF16A34A) else MaterialTheme.colorScheme.outline, 
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text("Interviewing", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isSelectedState) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline)
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .weight(0.5f)
                                                        .height(1.5.dp)
                                                        .background(if (app.status.contains("Accepted", ignoreCase = true)) Color(0xFF16A34A) else MaterialTheme.colorScheme.outline)
                                                )

                                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                                    val isHired = app.status.contains("Accepted", ignoreCase = true)
                                                    Icon(
                                                        imageVector = Icons.Default.WorkspacePremium, 
                                                        contentDescription = null, 
                                                        tint = if (isHired) Color(0xFF16A34A) else MaterialTheme.colorScheme.outline, 
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text("Hired / Active", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isHired) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "pending" -> {
                    // Pending Gigs Screen
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.HourglassEmpty,
                                contentDescription = "Pending Indicator",
                                tint = Color(0xFFEAB308),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Pending Submissions",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Your applications awaiting review. Sponsors typically complete dynamic resume and portfolio evaluation within 48-72 hours.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        if (pendingApps.isEmpty()) {
                            SbxEmptyState(
                                title = "No Pending Submissions",
                                description = "Browse tasks and apply to track review states in real time.",
                                icon = Icons.Default.HourglassDisabled,
                                actionText = "Find Gigs Now",
                                onActionClick = { activeSubTab = "view_all" }
                            )
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(pendingApps) { app ->
                                    val matchedTask = rawTasks.find { it.id == app.taskId }
                                    if (matchedTask != null) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(MaterialTheme.colorScheme.surface)
                                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                                .clickable { viewModel.selectTask(matchedTask.id) }
                                                .padding(16.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(matchedTask.companyName, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Text(matchedTask.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                                }
                                                SbxBadge(text = "UNDER REVIEW", status = "warning")
                                            }

                                            Spacer(modifier = Modifier.height(12.dp))
                                            Text(
                                                text = "Applied date: " + app.appliedDate,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            if (app.coverLetter.isNotEmpty()) {
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = "\"" + app.coverLetter + "\"",
                                                    fontSize = 12.sp,
                                                    fontStyle = FontStyle.Italic,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(12.dp))
                                            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                                            Spacer(modifier = Modifier.height(12.dp))

                                            // Real-time chronological tracker timeline
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(0xFF16A34A))
                                                )
                                                Text("Profile Received", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                                                Icon(Icons.Default.ArrowForward, null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(12.dp))
                                                
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(0xFFEAB308))
                                                )
                                                Text("Awaiting Sponsor Review", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- TASK DETAILS SCREEN WITH STICKY CARD & APPLY SHEET ---
@Composable
fun TaskDetailsScreen(viewModel: SbxViewModel, taskId: Int) {
    val task by viewModel.selectedTask.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allApps by viewModel.allApplications.collectAsStateWithLifecycle()

    var showApplyModal by remember { mutableStateOf(false) }
    var coverLetterText by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }

    val studentApplied = allApps.any { it.taskId == taskId && it.studentEmail == currentUser?.email }

    Scaffold(
        bottomBar = {
            if (currentUser?.userType == "STUDENT") {
                SbxStudentBottomNav(activeTab = "tasks", viewModel = viewModel)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            SbxTopBar(
                title = task?.companyName ?: "Opportunity details",
                viewModel = viewModel,
                showBackButton = true
            )

            if (task == null) {
                SbxLoadingCircle()
            } else {
                val activeTask = task!!
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    // Header Card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                            .padding(20.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    activeTask.companyName.take(1),
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    activeTask.companyName,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    activeTask.title,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SbxBadge(text = activeTask.category)
                            SbxBadge(text = activeTask.difficulty)
                            if (activeTask.isRemote) SbxBadge(text = "Remote Setup", status = "success")
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Dynamic Split Specs Layout on Desktop/Tablet
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Left Context Sheet
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                .padding(20.dp)
                        ) {
                            Text(
                                "Core Opportunity Description",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                activeTask.description,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 20.sp
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                "Desired Skills Inventory",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                activeTask.skills.split(",").forEach { skill ->
                                    if (skill.trim().isNotEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                skill.trim(),
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Right Sidebar Card (Milestone Budget, Dates & CTA action)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                .padding(20.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        "Milestone Payout",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        activeTask.budget,
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF16A34A)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        "Application Closed",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        activeTask.deadline,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Divider(modifier = Modifier.padding(vertical = 16.dp))

                            if (currentUser?.userType == "STUDENT") {
                                if (studentApplied) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color(0xFF16A34A).copy(alpha = 0.1f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Filled.Check, null, tint = Color(0xFF16A34A))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                "Applied Successfully!",
                                                color = Color(0xFF16A34A),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                } else {
                                    SbxButton(
                                        text = "Apply to This Gig",
                                        onClick = { showApplyModal = true },
                                        modifier = Modifier.fillMaxWidth(),
                                        icon = Icons.Default.Send,
                                        testTag = "open_apply_modal"
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "Logged in as tech company. Students apply directly to tasks.",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Interactive Standard Sheet for Application submission
    if (showApplyModal && task != null) {
        val activeTask = task!!
        AlertDialog(
            onDismissRequest = { showApplyModal = false },
            confirmButton = {
                SbxButton(
                    text = "Submit Application",
                    onClick = {
                        isSubmitting = true
                        viewModel.applyToTask(activeTask.id, coverLetterText) {
                            isSubmitting = false
                            showApplyModal = false
                        }
                    },
                    isLoading = isSubmitting,
                    testTag = "submit_application_button"
                )
            },
            dismissButton = {
                SbxSecondaryButton(
                    text = "Cancel",
                    onClick = { showApplyModal = false }
                )
            },
            title = {
                Text(
                    text = "Apply for ${activeTask.title}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Introduce yourself with a brief narrative cover letter highlighting alignment with the company criteria.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    SbxTextField(
                        value = coverLetterText,
                        onValueChange = { coverLetterText = it },
                        label = "Focus Statement & Intent",
                        placeholder = "Hi, I am Jane. I built checkout flows with React Native before...",
                        singleLine = false,
                        testTag = "cover_letter_input"
                    )
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

// --- COMPANY DASHBOARD SCREEN ---
@Composable
fun CompanyDashboardScreen(viewModel: SbxViewModel) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val tasks by viewModel.allTasks.collectAsStateWithLifecycle()
    val allApplications by viewModel.allApplications.collectAsStateWithLifecycle()

    var showApplicantDialogForTaskId by remember { mutableStateOf<Int?>(null) }

    val companyTasks = tasks.filter { it.companyName == currentUser?.name }
    val totalBudgetInt = companyTasks.sumOf { 
         it.budget.replace("$", "").replace(",", "").trim().toIntOrNull() ?: 1200
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.navigateTo(Screen.CreateTask) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Filled.Add, "Publish Task")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            SbxTopBar(
                title = "Corporate Workspace",
                viewModel = viewModel,
                showBackButton = false,
                actions = {
                    IconButton(onClick = { viewModel.navigateTo(Screen.CompanyProfile) }) {
                        Icon(Icons.Default.Settings, null)
                    }
                    IconButton(onClick = {
                        viewModel.selectChannel("general")
                        viewModel.navigateTo(Screen.Messaging)
                    }) {
                        Icon(Icons.Default.QuestionAnswer, null)
                    }
                    IconButton(onClick = { viewModel.logout() }) {
                        Icon(Icons.Default.ExitToApp, null)
                    }
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Admin: ${currentUser?.name ?: "Corporate Entity"}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "System Scope: ${currentUser?.companyIndustry ?: "Enterprise Hub"}",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    SbxAvatar(
                        name = currentUser?.name ?: "CO",
                        size = 46.dp
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Corporate General Statistics Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Active milestone Card
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = "ACTIVE TASKS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = companyTasks.size.toString(),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                        Text(
                            text = "Awaiting execution",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Hires Card
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = "TOTAL COMMITTED",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$$totalBudgetInt",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF16A34A),
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                        val totalApplications = allApplications.size
                        Text(
                            text = "$totalApplications applications received",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Posted task table title
                Text(
                    text = "My Posted Milestone Gigs",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                if (companyTasks.isEmpty()) {
                    SbxEmptyState(
                        title = "No Tasks Active Yet",
                        description = "Tap the bottom-right FAB button to draft and publish your first university project task!",
                        actionText = "Post Your First Task",
                        onActionClick = { viewModel.navigateTo(Screen.CreateTask) }
                    )
                } else {
                    companyTasks.forEach { task ->
                        val taskApps = allApplications.filter { it.taskId == task.id }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = task.title,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.padding(top = 4.dp)
                                    ) {
                                        SbxBadge(text = task.category)
                                        SbxBadge(text = task.budget, status = "success")
                                    }
                                }

                                if (taskApps.isNotEmpty()) {
                                    Button(
                                        onClick = { showApplicantDialogForTaskId = task.id },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                            contentColor = MaterialTheme.colorScheme.primary
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Text(
                                            "${taskApps.size} Applications",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "0 applications",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Interactive List of applicants
    if (showApplicantDialogForTaskId != null) {
        val taskId = showApplicantDialogForTaskId!!
        val task = tasks.find { it.id == taskId }
        val apps = allApplications.filter { it.taskId == taskId }

        AlertDialog(
            onDismissRequest = { showApplicantDialogForTaskId = null },
            confirmButton = {},
            dismissButton = {
                SbxSecondaryButton(
                    text = "Close Workspace",
                    onClick = { showApplicantDialogForTaskId = null }
                )
            },
            title = {
                Text(
                    text = task?.title ?: "Applications List",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (apps.isEmpty()) {
                        Text(
                            text = "No submissions received for this task yet.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(apps) { app ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                                        .padding(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = app.studentName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        SbxBadge(
                                            text = app.status,
                                            status = when (app.status) {
                                                "Accepted" -> "success"
                                                "Pending" -> "warning"
                                                "Declined" -> "error"
                                                else -> "info"
                                            }
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Statement: \"${app.coverLetter}\"",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    if (app.status == "Pending") {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Button(
                                                onClick = {
                                                    viewModel.updateApplicationStatus(app.id, "Accepted")
                                                    showApplicantDialogForTaskId = null
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Accept Hire", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }

                                            Button(
                                                onClick = {
                                                    viewModel.updateApplicationStatus(app.id, "Declined")
                                                    showApplicantDialogForTaskId = null
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Decline", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

// --- CREATE TASK SCREEN (COMPANY GIG PUBLISHER) ---
@Composable
fun CreateTaskScreen(viewModel: SbxViewModel) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("AI") }
    var difficulty by remember { mutableStateOf("Intermediate") }
    var budget by remember { mutableStateOf("") }
    var deadline by remember { mutableStateOf("") }
    var skills by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isRemote by remember { mutableStateOf(true) }
    var errorText by remember { mutableStateOf("") }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            SbxTopBar(title = "Publish New Opportunity", viewModel = viewModel, showBackButton = true)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                        .padding(20.dp)
                ) {
                    if (errorText.isNotEmpty()) {
                        Text(
                            text = errorText,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    SbxTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = "Project Gig Title",
                        placeholder = "e.g., Stripe React-Native Checkout integration",
                        testTag = "input_task_title"
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SbxSelectMenu(
                            selectedOption = category,
                            options = listOf("AI", "Cybersecurity", "Mobile Development", "Web Development", "Data Science", "Cloud Computing"),
                            onOptionSelected = { category = it },
                            label = "Scope Category",
                            modifier = Modifier.weight(1f)
                        )

                        SbxSelectMenu(
                            selectedOption = difficulty,
                            options = listOf("Beginner", "Intermediate", "Advanced"),
                            onOptionSelected = { difficulty = it },
                            label = "Target Experience",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SbxTextField(
                            value = budget,
                            onValueChange = { budget = it },
                            label = "Milestone Budget",
                            placeholder = "$1,500",
                            modifier = Modifier.weight(1f),
                            testTag = "input_task_budget"
                        )

                        SbxTextField(
                            value = deadline,
                            onValueChange = { deadline = it },
                            label = "Target Deadline Date",
                            placeholder = "July 15, 2026",
                            modifier = Modifier.weight(1f),
                            testTag = "input_task_deadline"
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    SbxTextField(
                        value = skills,
                        onValueChange = { skills = it },
                        label = "Prerequisite Skills (Comma Separated)",
                        placeholder = "Kotlin, Retrofit, Jetpack Compose",
                        testTag = "input_task_skills"
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    SbxTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = "Deliverable Description Details",
                        placeholder = "Submit detail specifications of what student needs to achieve...",
                        singleLine = false,
                        testTag = "input_task_desc"
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Offer as fully Remote opportunity",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Switch(
                            checked = isRemote,
                            onCheckedChange = { isRemote = it }
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    SbxButton(
                        text = "Publish Task to SBX",
                        onClick = {
                            if (title.isEmpty() || budget.isEmpty() || deadline.isEmpty() || description.isEmpty()) {
                                errorText = "Please fill in all mandatory fields."
                                return@SbxButton
                            }
                            viewModel.publishTask(
                                title = title,
                                category = category,
                                difficulty = difficulty,
                                budget = if (budget.startsWith("$")) budget else "$$budget",
                                deadline = deadline,
                                description = description,
                                skills = skills,
                                isRemote = isRemote
                            ) {
                                viewModel.navigateBack()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "publish_task_submit_button"
                    )
                }
            }
        }
    }
}

// --- MESSAGING (SLACK INSPIRED CHAT SCREEN) ---
@Composable
fun MessagingScreen(viewModel: SbxViewModel) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val activeChannel by viewModel.selectedChannelId.collectAsStateWithLifecycle()
    val messages by viewModel.currentChannelMessages.collectAsStateWithLifecycle()

    var messageText by remember { mutableStateOf("") }
    var attachedFileSim by remember { mutableStateOf<String?>(null) }
    var isTypingSim by remember { mutableStateOf(false) }

    var activeChatMode by remember { mutableStateOf("people") } // "people", "ai"
    val mentorMessages by viewModel.aiMentorMessages.collectAsStateWithLifecycle()
    var mentorInputText by remember { mutableStateOf("") }

    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        bottomBar = {
            if (currentUser?.userType == "STUDENT") {
                SbxStudentBottomNav(activeTab = "chat", viewModel = viewModel)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            SbxTopBar(
                title = "Channel Messaging",
                viewModel = viewModel,
                showBackButton = currentUser?.userType == "COMPANY"
            )

            // Chat Mode Selector Switcher (Talk to corporate people vs Career AI Mentor counselor)
            if (currentUser?.userType == "STUDENT") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .border(width = (0.5).dp, color = MaterialTheme.colorScheme.outline)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (activeChatMode == "people") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                            .border(1.dp, if (activeChatMode == "people") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                            .clickable { activeChatMode = "people" }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Groups,
                                contentDescription = "People",
                                tint = if (activeChatMode == "people") Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Talk to People & Channels",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (activeChatMode == "people") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (activeChatMode == "ai") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                            .border(1.dp, if (activeChatMode == "ai") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                            .clickable { activeChatMode = "ai" }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "AI Mentor",
                                tint = if (activeChatMode == "ai") Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Career AI Mentor",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (activeChatMode == "ai") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (currentUser?.userType == "STUDENT" && activeChatMode == "ai") {
                // --- AI CAREER MENTOR TIMELINE INTERFACE ---
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "AI Sparkle Header",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("SBX CO-PILOT CAREER COUNSELOR", fontSize = 13.sp, fontWeight = FontWeight.Black)
                        Text("Generative model custom aligned to Stanford & Nile CS syllabi.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                HorizontalDivider()

                // Chat Scroll
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(mentorMessages) { message ->
                        val isAi = message.sender == "AI"
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = if (isAi) Alignment.Start else Alignment.End
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 12.dp,
                                            topEnd = 12.dp,
                                            bottomStart = if (isAi) 0.dp else 12.dp,
                                            bottomEnd = if (isAi) 12.dp else 0.dp
                                        )
                                    )
                                    .background(
                                        if (isAi) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                        else MaterialTheme.colorScheme.primary
                                    )
                                    .padding(12.dp)
                                    .widthIn(max = 280.dp)
                            ) {
                                Text(
                                    text = message.content,
                                    fontSize = 13.sp,
                                    lineHeight = 17.sp,
                                    color = if (isAi) MaterialTheme.colorScheme.onSurface else Color.White
                                )
                            }
                            Text(
                                text = if (isAi) "Sbx Mentor Aligned" else "You",
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                // Preset Suggestion Chips
                Text(
                    text = "QUICK ASSISTANT INQUIRIES",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(
                        listOf(
                            "Optimize my CV credentials",
                            "Recommend next skills to study",
                            "Explain my current XP level",
                            "How to pass assessment badges"
                        )
                    ) { phrase ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                                .clickable { viewModel.askAiMentor(phrase) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(phrase, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

                // Custom Input Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .border(width = (0.5).dp, color = MaterialTheme.colorScheme.outline)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = mentorInputText,
                        onValueChange = { mentorInputText = it },
                        placeholder = { Text("Ask career path or certification advice...", fontSize = 13.sp) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedContainerColor = MaterialTheme.colorScheme.background,
                            unfocusedContainerColor = MaterialTheme.colorScheme.background
                        ),
                        singleLine = true
                    )

                    IconButton(
                        onClick = {
                            if (mentorInputText.trim().isNotEmpty()) {
                                viewModel.askAiMentor(mentorInputText)
                                mentorInputText = ""
                            }
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Filled.ArrowUpward, null, tint = Color.White)
                    }
                }
            } else {
                // --- CHAT WITH REAL PEOPLE / SPONSORS CHANNELS ---
                // Split Sidebar Layout simulated cleanly in header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .border(width = (0.5).dp, color = MaterialTheme.colorScheme.outline)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("general", "support", "hiring_board").forEach { ch ->
                        val isSelected = activeChannel == ch
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                                .clickable { viewModel.selectChannel(ch) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "#$ch",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Message Timeline list
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { Spacer(modifier = Modifier.height(10.dp)) }

                    items(messages) { msg ->
                        val isOwn = msg.senderName == currentUser?.name
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isOwn) Arrangement.End else Arrangement.Start,
                            verticalAlignment = Alignment.Top
                        ) {
                            if (!isOwn) {
                                SbxAvatar(name = msg.senderName, size = 32.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                            }

                            Column(
                                horizontalAlignment = if (isOwn) Alignment.End else Alignment.Start
                            ) {
                                // Header name
                                Text(
                                    text = msg.senderName + " (" + msg.senderRole + ")",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                // Chat bubble
                                Box(
                                    modifier = Modifier
                                        .padding(top = 4.dp)
                                        .clip(
                                            RoundedCornerShape(
                                                topStart = 12.dp,
                                                topEnd = 12.dp,
                                                bottomStart = if (isOwn) 12.dp else 2.dp,
                                                bottomEnd = if (isOwn) 2.dp else 12.dp
                                            )
                                        )
                                        .background(
                                            if (isOwn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                        .border(
                                            width = 0.5.dp,
                                            color = MaterialTheme.colorScheme.outline,
                                            shape = RoundedCornerShape(
                                                topStart = 12.dp,
                                                topEnd = 12.dp,
                                                bottomStart = if (isOwn) 12.dp else 2.dp,
                                                bottomEnd = if (isOwn) 2.dp else 12.dp
                                            )
                                        )
                                        .padding(12.dp)
                                ) {
                                    Column {
                                        Text(
                                            text = msg.content,
                                            color = if (isOwn) Color.White else MaterialTheme.colorScheme.onSurface,
                                            fontSize = 14.sp
                                        )

                                        if (msg.attachmentName != null) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Row(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(Color.Black.copy(alpha = 0.1f))
                                                    .padding(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.AttachFile,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(14.dp),
                                                    tint = if (isOwn) Color.White else MaterialTheme.colorScheme.primary
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    msg.attachmentName,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isOwn) Color.White else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (isOwn) {
                                Spacer(modifier = Modifier.width(8.dp))
                                SbxAvatar(name = msg.senderName, size = 32.dp)
                            }
                        }
                    }

                    if (isTypingSim) {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 40.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 1.dp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "A corporate partner is typing reply...",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Attachment indicator if active
                if (attachedFileSim != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline)
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AttachFile, null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(attachedFileSim!!, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        IconButton(onClick = { attachedFileSim = null }) {
                            Icon(Icons.Default.Close, null)
                        }
                    }
                }

                // Input Send Composer Block
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .border(width = (0.5).dp, color = MaterialTheme.colorScheme.outline)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        attachedFileSim = "Resume_Revision_" + (currentUser?.name?.replace(" ", "") ?: "Student") + ".pdf"
                    }) {
                        Icon(
                            imageVector = Icons.Default.AttachFile,
                            contentDescription = "Attach File",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        placeholder = { Text("Write message here...", fontSize = 14.sp) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.background,
                            unfocusedContainerColor = MaterialTheme.colorScheme.background,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    IconButton(
                        onClick = {
                            if (messageText.trim().isNotEmpty() || attachedFileSim != null) {
                                viewModel.sendMessage(messageText, attachedFileSim)
                                messageText = ""
                                attachedFileSim = null
                                
                                // Simulate intelligent company client instant typing back after 1500ms
                                coroutineScope.launch {
                                    delay(1200)
                                    isTypingSim = true
                                    delay(1800)
                                    isTypingSim = false
                                    viewModel.sendMessage(
                                        content = "Received! Our design and tech leads are reviewing our conversation in this channel. Looking forward to our scheduled sync!",
                                        attachmentName = null
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Send",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

// --- PROFILE SCREEN ---
@Composable
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
fun ProfileScreen(viewModel: SbxViewModel, isStudent: Boolean) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allTasks by viewModel.allTasks.collectAsStateWithLifecycle()
    val allApps by viewModel.allApplications.collectAsStateWithLifecycle()

    var nameVal by remember { mutableStateOf(currentUser?.name ?: "") }
    var bioVal by remember { mutableStateOf(currentUser?.bio ?: "") }
    var specVal by remember { mutableStateOf(if (isStudent) currentUser?.skills ?: "" else currentUser?.companyIndustry ?: "") }

    var isEditing by remember { mutableStateOf(false) }

    // Student Tab control
    var activeProfileTab by remember { mutableStateOf("identity") } // "identity", "badges", "team", "championship"

    // Quiz states gathered from SbxViewModel
    val activeQuizType by viewModel.activeAssessment.collectAsStateWithLifecycle()
    val quizAnswers by viewModel.quizAnswers.collectAsStateWithLifecycle()
    val quizResultState by viewModel.quizResultState.collectAsStateWithLifecycle()

    // University Ranks state
    val universityRanks by viewModel.universityRanks.collectAsStateWithLifecycle()

    // Joint Team state
    var newTeamNameInput by remember { mutableStateOf("") }

    // Simulated local upload states
    var isUploadingCv by remember { mutableStateOf(false) }
    var selectedCvFile by remember { mutableStateOf("") }
    var githubInput by remember { mutableStateOf(currentUser?.githubUrl ?: "") }
    var linkedinInput by remember { mutableStateOf(currentUser?.linkedinUrl ?: "") }

    val scope = rememberCoroutineScope()

    Scaffold(
        bottomBar = {
            if (currentUser?.userType == "STUDENT") {
                SbxStudentBottomNav(activeTab = "profile", viewModel = viewModel)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            SbxTopBar(
                title = "Sbx Cadet Console",
                viewModel = viewModel,
                showBackButton = !isEditing
            )

            // Student 4-Tab Control Navigation Bar
            if (currentUser?.userType == "STUDENT") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .border(width = (0.5).dp, color = MaterialTheme.colorScheme.outline)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        Pair("identity", "👤 Profile"),
                        Pair("badges", "🏅 Badges"),
                        Pair("team", "👥 Team"),
                        Pair("championship", "🏆 Ranks")
                    ).forEach { (tab, label) ->
                        val isSelected = activeProfileTab == tab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                                .clickable { activeProfileTab = tab }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                if (currentUser?.userType == "STUDENT") {
                    when (activeProfileTab) {
                        "identity" -> {
                            // --- TAB 1: IDENTITY, DIGITAL CREDENTIALS, PORTFOLIO & AUTO-BUILDER ---
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(contentAlignment = Alignment.BottomEnd) {
                                    SbxAvatar(name = currentUser?.name ?: "Profile avatar", size = 80.dp)
                                    val levelBadgeColor = when (currentUser?.level ?: 1) {
                                        5 -> Color(0xFF7C3AED)
                                        4 -> Color(0xFFEA580C)
                                        3 -> Color(0xFF2563EB)
                                        2 -> Color(0xFF16A34A)
                                        else -> Color(0xFF64748B)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(levelBadgeColor)
                                            .border(2.dp, Color.White, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = (currentUser?.level ?: 1).toString(),
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(14.dp))
                                
                                Text(
                                    text = currentUser?.name ?: "Unregistered Client",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = currentUser?.email ?: "Unknown address",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(10.dp))
                                
                                val levelName = when(currentUser?.level ?: 1) {
                                    5 -> "Expert Builder"
                                    4 -> "Sbx Innovator"
                                    3 -> "Sbx Builder"
                                    2 -> "Contributor"
                                    else -> "Explorer Cadet"
                                }
                                SbxBadge(
                                    text = "LEVEL ${currentUser?.level ?: 1} • $levelName",
                                    status = "success"
                                )

                                Spacer(modifier = Modifier.height(16.dp))
                                
                                // XP Progression Bar
                                val currentLevelXp = (currentUser?.xp ?: 0) % 100
                                val progressFraction = currentLevelXp / 100f
                                
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "CAREER EXPERIENCE PROGRESS",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            letterSpacing = 0.5.sp
                                        )
                                        Text(
                                            text = "${currentUser?.xp ?: 0} Total XP",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    LinearProgressIndicator(
                                        progress = progressFraction,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        color = MaterialTheme.colorScheme.primary,
                                        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${100 - currentLevelXp} XP to next Career Rank",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.align(Alignment.End)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Narrative Portfolio details (Name, bio, skills editor)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                    .padding(20.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Narrative Portfolio Details",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    IconButton(onClick = {
                                        if (isEditing) {
                                            viewModel.updateProfile(nameVal, bioVal, specVal)
                                        }
                                        isEditing = !isEditing
                                    }) {
                                        Icon(
                                            imageVector = if (isEditing) Icons.Default.Save else Icons.Default.Edit,
                                            contentDescription = "Edit Profile"
                                        )
                                    }
                                }

                                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                                if (isEditing) {
                                    SbxTextField(
                                        value = nameVal,
                                        onValueChange = { nameVal = it },
                                        label = "Professional Full Name",
                                        testTag = "edit_profile_name"
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    SbxTextField(
                                        value = specVal,
                                        onValueChange = { specVal = it },
                                        label = "Specialized Skills (divided by comma)",
                                        testTag = "edit_profile_spec"
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    SbxTextField(
                                        value = bioVal,
                                        onValueChange = { bioVal = it },
                                        label = "Biography Tagline Statement",
                                        singleLine = false,
                                        testTag = "edit_profile_bio"
                                    )
                                } else {
                                    Text("Representative Name", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                                    Text(currentUser?.name ?: "N/A", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 2.dp, bottom = 12.dp))

                                    Text("Skills Inventory", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                                    Text(currentUser?.skills ?: "Not specified", fontSize = 14.sp, modifier = Modifier.padding(top = 2.dp, bottom = 12.dp))

                                    Text("Strategic Career Narrative", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                                    Text(currentUser?.bio ?: "Not specified", fontSize = 14.sp, modifier = Modifier.padding(top = 2.dp, bottom = 12.dp), lineHeight = 18.sp)
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Interactive CV, Github, and Linkedin account connector
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                    .padding(20.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CloudUpload, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("AI COORDINATES & ACCOUNT CONNECTORS", fontSize = 12.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    text = "Store your master credentials, parse CV files, and connect active GitHub / LinkedIn profiles to augment matching priority.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                                )

                                HorizontalDivider()
                                Spacer(modifier = Modifier.height(14.dp))

                                SbxTextField(
                                    value = selectedCvFile,
                                    onValueChange = { selectedCvFile = it },
                                    label = "Upload CV File Path",
                                    placeholder = "Resume_Stanford_CS_Jane.pdf",
                                    testTag = "profile_cv_input"
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                SbxTextField(
                                    value = githubInput,
                                    onValueChange = { githubInput = it },
                                    label = "Active Github Profile Link",
                                    placeholder = "github.com/coder-handle",
                                    testTag = "profile_github_input"
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                SbxTextField(
                                    value = linkedinInput,
                                    onValueChange = { linkedinInput = it },
                                    label = "LinkedIn Business Link",
                                    placeholder = "linkedin.com/in/jane-doe",
                                    testTag = "profile_linkedin_input"
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                SbxButton(
                                    text = if (isUploadingCv) "AI Analytics Parsing..." else "Register AI Coordinates (+120 Score)",
                                    onClick = {
                                        if (selectedCvFile.isEmpty()) {
                                            selectedCvFile = "Resume_Revision_Stanford.pdf"
                                        }
                                        isUploadingCv = true
                                        scope.launch {
                                            delay(1000)
                                            viewModel.simulateCvUpload(selectedCvFile, githubInput, linkedinInput)
                                            isUploadingCv = false
                                        }
                                    },
                                    isLoading = isUploadingCv,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "submit_coords_btn"
                                )

                                if (currentUser?.cvFilename?.isNotEmpty() == true) {
                                    Spacer(modifier = Modifier.height(14.dp))
                                    HorizontalDivider()
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("CONNECTED ACCOUNTS VERIFIED", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        listOf(
                                            Pair("📄 CV FILE", currentUser?.cvFilename ?: ""),
                                            Pair("💻 GITHUB", currentUser?.githubUrl ?: ""),
                                            Pair("👔 LINKEDIN", currentUser?.linkedinUrl ?: "")
                                        ).forEach { (lbl, valStr) ->
                                            if (valStr.isNotEmpty()) {
                                                Column(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                                        .padding(6.dp)
                                                ) {
                                                    Text(lbl, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Text(valStr, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Portfolio Builder Showcase
                            val completedApps = allApps.filter { it.status == "Accepted" || it.status == "Approved" || it.status == "Completed" }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                    .padding(20.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("SBX AUTOPORTFOLIO SHOWCASE", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    text = "Perfect verified case-studies compiled automatically upon completing corporate contracts.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                                )
                                HorizontalDivider()

                                if (completedApps.isEmpty()) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "No milestones completed yet. Once a client partner signs off any task, our AI compiler immediately drafts visual proof documents, technology blueprints, and key metrics here.",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 16.sp
                                    )
                                } else {
                                    completedApps.forEach { app ->
                                        val task = allTasks.find { it.id == app.taskId }
                                        if (task != null) {
                                            Spacer(modifier = Modifier.height(14.dp))
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                                                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                                    .padding(14.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(task.title, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                                    SbxBadge(text = "VERIFIED GIG SUCCESS", status = "success")
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text("Sponsor: ${task.companyName} • Budget: ${task.budget}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text("Technologies Scoped: ${task.skills}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text("✓ Successfully complied with client checklists in the workspace.", fontSize = 12.sp, color = Color(0xFF16A34A), fontWeight = FontWeight.Medium)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        "badges" -> {
                            // --- TAB 2: SKILLS VERIFICATION & MINI-ASSESSMENT CENTER ---
                            val badgeStr = currentUser?.verifiedBadges ?: ""
                            val badgesList = badgeStr.split(",").map { it.trim() }.filter { it.isNotEmpty() }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                    .padding(20.dp)
                            ) {
                                Text("VERIFIED SKILLS BADGES PINNED", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 0.5.sp)
                                Spacer(modifier = Modifier.height(10.dp))
                                
                                if (badgesList.isEmpty()) {
                                    Text(
                                        text = "No verified badges yet. Start an assessment exam below to showcase certified competence on your live profile.",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 16.sp
                                    )
                                } else {
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        maxItemsInEachRow = 3
                                    ) {
                                        badgesList.forEach { badge ->
                                            Row(
                                                modifier = Modifier
                                                    .padding(vertical = 4.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFF22C55E).copy(alpha = 0.12f))
                                                    .border(1.dp, Color(0xFF22C55E).copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF22C55E), modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Verified $badge", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Interactive assessments widget
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                    .padding(20.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Verified, "Verified Icon", tint = Color(0xFF16A34A), modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("VERIFIED SKILLS ASSESSMENT CENTER", fontSize = 12.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    text = "Complete swift technical assessments verified by engineering partners. Verified candidates appear at the top of client search cards.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 16.sp,
                                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                                )

                                HorizontalDivider()
                                Spacer(modifier = Modifier.height(14.dp))

                                if (activeQuizType == null) {
                                    Text("AVAILABLE EXAMS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 10.dp))
                                    
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf(
                                            Pair("Flutter", "Darts async loops & state machines"),
                                            Pair("React", "Next.js UI reconciliation & server states"),
                                            Pair("AI", "Transformers, weights configurations, LLM parameters"),
                                            Pair("Cybersecurity", "OWASP, session token injections, JWT scopes")
                                        ).forEach { (quiz, desc) ->
                                            val hasBadge = currentUser?.verifiedBadges?.contains(quiz) == true
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(if (hasBadge) Color(0xFF22C55E).copy(alpha = 0.05f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                                                    .border(1.dp, if (hasBadge) Color(0xFF22C55E).copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                                    .clickable { viewModel.startAssessment(quiz) }
                                                    .padding(12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text(quiz, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                        if (hasBadge) {
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Text("✓ COMPLETED", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                                                        }
                                                    }
                                                    Text(desc, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                Icon(
                                                    imageVector = if (hasBadge) Icons.Filled.CheckCircle else Icons.Filled.ChevronRight,
                                                    contentDescription = null,
                                                    tint = if (hasBadge) Color(0xFF16A34A) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    // Current Quiz timeline
                                    val quizName = activeQuizType ?: "Selected Assessment"
                                    val questionsList = viewModel.assessmentsMap[quizName] ?: emptyList()

                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("ACTIVE EXAM: $quizName", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            IconButton(onClick = { viewModel.closeAssessment() }, modifier = Modifier.size(24.dp)) {
                                                Icon(Icons.Filled.Close, null, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(12.dp))

                                        questionsList.forEachIndexed { qIdx, question ->
                                            Text(text = "${qIdx + 1}. ${question.text}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                            Spacer(modifier = Modifier.height(6.dp))

                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                question.options.forEachIndexed { optIdx, option ->
                                                    val isSelected = quizAnswers[qIdx] == optIdx
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f))
                                                            .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                                            .clickable { viewModel.selectQuizAnswer(qIdx, optIdx) }
                                                            .padding(10.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        RadioButton(
                                                            selected = isSelected,
                                                            onClick = { viewModel.selectQuizAnswer(qIdx, optIdx) },
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text(option, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(14.dp))
                                        }

                                        HorizontalDivider()
                                        Spacer(modifier = Modifier.height(12.dp))

                                        if (quizResultState == "PASSED") {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFF22C55E).copy(alpha = 0.1f))
                                                    .padding(12.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("✓ Passed and Claimed Badge (+150 XP)!", color = Color(0xFF16A34A), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Spacer(modifier = Modifier.height(10.dp))
                                            SbxButton(text = "Close Quiz", onClick = { viewModel.closeAssessment() }, modifier = Modifier.fillMaxWidth())
                                        } else if (quizResultState == "FAILED") {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFFEF4444).copy(alpha = 0.1f))
                                                    .padding(12.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("❌ Some answers incorrect. Retake test immediately!", color = Color(0xFFDC2626), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Spacer(modifier = Modifier.height(10.dp))
                                            SbxSecondaryButton(text = "Retry", onClick = { viewModel.startAssessment(quizName) }, modifier = Modifier.fillMaxWidth())
                                        } else {
                                            val answeredAll = quizAnswers.size == questionsList.size
                                            SbxButton(
                                                text = "Verify Answers & Claim Badge",
                                                onClick = { viewModel.submitAssessmentQuiz() },
                                                enabled = answeredAll,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        "team" -> {
                            // --- TAB 3: REGIONAL SYNDICATE TEAM FORMATION ---
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                    .padding(20.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Groups, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("REGIONAL SYNDICATE MATCH", fontSize = 12.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    text = "Form teams with cross-functional developers, designers and product managers to unlock premium corporate problems.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 16.sp,
                                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                                )

                                HorizontalDivider()
                                Spacer(modifier = Modifier.height(12.dp))

                                if (currentUser?.teamName?.isNotEmpty() == true) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Groups, null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text("Your Linked Syndicate: '${currentUser?.teamName}'", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            Text("Multi-role matching is currently active for this syndicate.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = newTeamNameInput,
                                            onValueChange = { newTeamNameInput = it },
                                            placeholder = { Text("Syndicate project name (e.g. ECU Hackers)", fontSize = 12.sp) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                            )
                                        )
                                        SbxButton(
                                            text = "Form Team",
                                            onClick = {
                                                if (newTeamNameInput.trim().isNotEmpty()) {
                                                    viewModel.registerTeam(newTeamNameInput)
                                                    newTeamNameInput = ""
                                                }
                                            },
                                            testTag = "submit_team_btn"
                                        )
                                    }
                                }
                            }
                        }
                        "championship" -> {
                            // --- TAB 4: CAMPUS CHAMPIONSHIP SCOREBOARD ---
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                    .padding(20.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Leaderboard, null, tint = Color(0xFFEA580C), modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("OFFICIAL UNILINK CHAMPIONSHIP LEADERBOARD", fontSize = 12.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text("Real-time leaderboard ranks based on verified developer contract clearances.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp, bottom = 12.dp))

                                HorizontalDivider()
                                Spacer(modifier = Modifier.height(10.dp))

                                universityRanks.forEachIndexed { rIdx, rank ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp)
                                            .background(if (rIdx == 0) Color(0xFFFEF3C7) else Color.Transparent)
                                            .padding(8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("#${rIdx + 1}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (rIdx==0) Color(0xFFD97706) else MaterialTheme.colorScheme.onSurface)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column {
                                                Text(rank.name, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                Text("Cadets active: ${rank.activeStudents}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                        Text("${rank.points} XP", fontSize = 13.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                                    }
                                    if (rIdx < universityRanks.size - 1) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // --- COMPANY USER STANDARD PROFILE SCREEN ---
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box {
                            SbxAvatar(name = currentUser?.name ?: "Corporate Partner", size = 80.dp)
                        }
                        
                        Spacer(modifier = Modifier.height(14.dp))
                        
                        Text(
                            text = currentUser?.name ?: "Corporate Entity",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = currentUser?.email ?: "",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        SbxBadge(
                            text = "OFFICIAL SPONSOR",
                            status = "success"
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Sponsor Configurations", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            IconButton(onClick = {
                                if (isEditing) {
                                    viewModel.updateProfile(nameVal, bioVal, specVal)
                                }
                                isEditing = !isEditing
                            }) {
                                Icon(imageVector = if (isEditing) Icons.Default.Save else Icons.Default.Edit, contentDescription = "Edit")
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        if (isEditing) {
                            SbxTextField(value = nameVal, onValueChange = { nameVal = it }, label = "Company Sponsor Label", testTag = "company_edit_name")
                            Spacer(modifier = Modifier.height(12.dp))
                            SbxTextField(value = specVal, onValueChange = { specVal = it }, label = "Track Specialization Domain", testTag = "company_edit_track")
                            Spacer(modifier = Modifier.height(12.dp))
                            SbxTextField(value = bioVal, onValueChange = { bioVal = it }, label = "Company Narrative Bio", singleLine = false, testTag = "company_edit_bio")
                        } else {
                            Text("Corporate Entity", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                            Text(currentUser?.name ?: "N/A", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 2.dp, bottom = 12.dp))

                            Text("Core Tech Sector", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                            Text(currentUser?.companyIndustry ?: "N/A", fontSize = 14.sp, modifier = Modifier.padding(top = 2.dp, bottom = 12.dp))

                            Text("Overview / Focus Statement", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                            Text(currentUser?.bio ?: "N/A", fontSize = 14.sp, modifier = Modifier.padding(top = 2.dp, bottom = 12.dp), lineHeight = 18.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Sign Out Action Button
                SbxSecondaryButton(
                    text = "Sign Out from Sbx",
                    onClick = { viewModel.logout() },
                    modifier = Modifier.fillMaxWidth().testTag("sign_out_button")
                )
            }
        }
    }
}

// --- BRAND NEW INTERACTIVE M3 SCREENS FOR THE TALENT ECOSYSTEM ---

@Composable
fun LearningHubScreen(viewModel: SbxViewModel) {
    val studentTracks by viewModel.studentLearningTracks.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            SbxTopBar(
                title = "SBX LEARNING HUB",
                viewModel = viewModel
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = "Education Icon",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Gamified Career Tracks",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Complete structured technology modules curated by recruiting corporate sponsors to earn massive XP gains (+200 XP), unlock achievements, and immediately qualify for exclusive verified talent searches.",
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            if (studentTracks.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = "Empty",
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No Tracks Started Yet", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Initialize student sandbox parameters to seed tracks.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                items(studentTracks.size) { index ->
                    val track = studentTracks[index]
                    val progressPercent = (track.currentModule * 100) / track.totalModules
                    val isFinished = track.isCompleted || track.currentModule >= track.totalModules

                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("track_card_${track.id}"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (isFinished) Color(0xFF16A34A) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = when (track.trackName) {
                                            "AI" -> Icons.Default.SmartToy
                                            "Cybersecurity" -> Icons.Default.Lock
                                            "Mobile Development" -> Icons.Default.PhoneAndroid
                                            "Web Development" -> Icons.Default.Language
                                            "Data Science" -> Icons.Default.Assessment
                                            "Cloud Computing" -> Icons.Default.Cloud
                                            else -> Icons.Default.Code
                                        },
                                        contentDescription = "Track Icon",
                                        tint = if (isFinished) Color(0xFF16A34A) else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        track.trackName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isFinished) Color(0xFFDCFCE7) else MaterialTheme.colorScheme.secondaryContainer)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        if (isFinished) "✓ COMPLETED" else "MODULE ${track.currentModule}/${track.totalModules}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isFinished) Color(0xFF15803D) else MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                track.description,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 16.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // ProgressBar
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                LinearProgressIndicator(
                                    progress = { track.currentModule.toFloat() / track.totalModules.toFloat() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = if (isFinished) Color(0xFF16A34A) else MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    "$progressPercent%",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isFinished) Color(0xFF16A34A) else MaterialTheme.colorScheme.onSurface
                                )
                            }

                            if (!isFinished) {
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = {
                                        viewModel.progressLearningTrack(track.id, track.currentModule, track.trackName)
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("btn_progress_track_${track.id}"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    Icon(Icons.Default.School, contentDescription = "Learn", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Progress Module (+50 XP)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Spacer(modifier = Modifier.height(14.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.WorkspacePremium,
                                        contentDescription = "Badge Icon",
                                        tint = Color(0xFFEA580C),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        "Qualified sponsor certificate unlocked!",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFEA580C)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun ResumeBuilderScreen(viewModel: SbxViewModel) {
    val resume by viewModel.studentResume.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    var eduInput by remember { mutableStateOf(resume?.education ?: "") }
    var expInput by remember { mutableStateOf(resume?.experience ?: "") }
    var sksInput by remember { mutableStateOf(resume?.skills ?: "") }
    var prjsInput by remember { mutableStateOf(resume?.projects ?: "") }
    var certsInput by remember { mutableStateOf(resume?.certifications ?: "") }

    LaunchedEffect(resume) {
        resume?.let {
            eduInput = it.education
            expInput = it.experience
            sksInput = it.skills
            prjsInput = it.projects
            certsInput = it.certifications
        }
    }

    Scaffold(
        topBar = {
            SbxTopBar(
                title = "AI RESUME BUILDER",
                viewModel = viewModel
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Craft Your Match Presentation",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Configure structured career profile records. Our deep matching engine dynamically scores your background compatibility percentage against every sponsor task live.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                    )
                }
            }

            OutlinedTextField(
                value = eduInput,
                onValueChange = { eduInput = it },
                label = { Text("Education Details") },
                placeholder = { Text("e.g. Stanford University - BS Computer Science") },
                modifier = Modifier.fillMaxWidth().testTag("edu_input"),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = expInput,
                onValueChange = { expInput = it },
                label = { Text("Professional Experience") },
                placeholder = { Text("e.g. Frontend developer at tech lab, Hackathon Leader") },
                modifier = Modifier.fillMaxWidth().testTag("exp_input"),
                shape = RoundedCornerShape(12.dp),
                minLines = 3
            )

            OutlinedTextField(
                value = sksInput,
                onValueChange = { sksInput = it },
                label = { Text("Technical Skills (comma separated)") },
                placeholder = { Text("e.g. Kotlin, React, TypeScript, Jetpack Compose") },
                modifier = Modifier.fillMaxWidth().testTag("sks_input"),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = prjsInput,
                onValueChange = { prjsInput = it },
                label = { Text("Milestone Projects") },
                placeholder = { Text("e.g. SpaceSync Terminal dashboard, AI tts messenger") },
                modifier = Modifier.fillMaxWidth().testTag("prjs_input"),
                shape = RoundedCornerShape(12.dp),
                minLines = 2
            )

            OutlinedTextField(
                value = certsInput,
                onValueChange = { certsInput = it },
                label = { Text("Certifications & Honors") },
                placeholder = { Text("e.g. Google Associate Developer, Top 10 National Ranking") },
                modifier = Modifier.fillMaxWidth().testTag("certs_input"),
                shape = RoundedCornerShape(12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        viewModel.updateResume(eduInput, expInput, sksInput, prjsInput, certsInput, resume?.aiSuggestions ?: "")
                    },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("save_resume_button")
                ) {
                    Text("Save Draft", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        viewModel.requestAiResumeAudit(eduInput, expInput, sksInput, prjsInput)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary
                    ),
                    modifier = Modifier.weight(1.2f).height(48.dp).testTag("ai_audit_button")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = "AI", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("AI Audit", fontWeight = FontWeight.Bold)
                }
            }

            resume?.aiSuggestions?.let { suggestions ->
                if (suggestions.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("ai_suggestions_card"),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.SmartToy,
                                    contentDescription = "AI Suggestions",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "AI RESUME SUGGESTIONS",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    letterSpacing = 0.5.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                suggestions,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun PublicPortfolioScreen(viewModel: SbxViewModel, studentEmail: String) {
    val studentUser by viewModel.selectedPublicStudentUser.collectAsStateWithLifecycle()
    val portfolioProjects by viewModel.selectedPublicStudentPortfolio.collectAsStateWithLifecycle()
    val resume by viewModel.selectedPublicStudentResume.collectAsStateWithLifecycle()
    val achievements by viewModel.selectedPublicStudentAchievements.collectAsStateWithLifecycle()
    val loggedInUser by viewModel.currentUser.collectAsStateWithLifecycle()

    val isCompany = loggedInUser?.userType == "COMPANY"

    // Interview Scheduling Form States
    var showScheduler by remember { mutableStateOf(false) }
    var interviewTime by remember { mutableStateOf("June 25, 2026 at 2:00 PM") }
    var interviewNotes by remember { mutableStateOf("Primary technical review on Kotlin monorepos.") }

    // Review & Rating Form States
    var showReviewForm by remember { mutableStateOf(false) }
    var ratingStars by remember { mutableStateOf(5f) }
    var reviewFeedback by remember { mutableStateOf("Outstanding candidate! Exhibited masterful skill in reactive Compose design paradigms.") }

    LaunchedEffect(studentEmail) {
        viewModel.selectedPublicStudentEmail.value = studentEmail
    }

    Scaffold(
        topBar = {
            SbxTopBar(
                title = "PORTFOLIO: ${studentUser?.name?.uppercase() ?: "STUDENT"}",
                viewModel = viewModel
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                if (studentUser == null) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Loading candidate resume files...")
                    }
                } else {
                    val user = studentUser!!
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = user.avatarUrl.uppercase(),
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(user.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text("Student Bridge Developer • Stanford University", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(user.bio, fontSize = 13.sp, lineHeight = 18.sp)
                        
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("LEVEL", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text("${user.level} (${viewModel.getLevelName(user.level)})", fontSize = 14.sp, fontWeight = FontWeight.Black)
                            }
                            Column {
                                Text("GAMIFIED XP", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text("${user.xp} XP", fontSize = 14.sp, fontWeight = FontWeight.Black)
                            }
                            Column {
                                Text("EMPLOYABILITY", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                                Text("${user.employabilityScore}/1000", fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color(0xFF16A34A))
                            }
                        }
                    }
                }
            }

            if (isCompany && studentUser != null) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "Corporate Recruiter Tools",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { showScheduler = !showScheduler },
                                modifier = Modifier.weight(1f).testTag("btn_toggle_scheduler"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Icon(Icons.Default.CalendarToday, contentDescription = "Schedule", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Invite Interview", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { showReviewForm = !showReviewForm },
                                modifier = Modifier.weight(1f).testTag("btn_toggle_review_form"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary
                                )
                            ) {
                                Icon(Icons.Default.RateReview, contentDescription = "Rate", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Submit Review", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (showScheduler) {
                            HorizontalDivider()
                            Text("SCHEDULE RECRUITING INTERVIEW", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = interviewTime,
                                onValueChange = { interviewTime = it },
                                label = { Text("Interview Time Slot") },
                                modifier = Modifier.fillMaxWidth().testTag("interview_time_input")
                            )
                            OutlinedTextField(
                                value = interviewNotes,
                                onValueChange = { interviewNotes = it },
                                label = { Text("Interview Invitation Notes") },
                                modifier = Modifier.fillMaxWidth().testTag("interview_notes_input")
                            )
                            Button(
                                onClick = {
                                    studentUser?.let { sUser ->
                                        viewModel.scheduleInterview(
                                            applicationId = 1, // Sandbox application target id
                                            taskId = 1, // Sandbox task target id
                                            studentEmail = sUser.email,
                                            studentName = sUser.name,
                                            time = interviewTime,
                                            notes = interviewNotes
                                        )
                                        showScheduler = false
                                    }
                                },
                                modifier = Modifier.align(Alignment.End).testTag("btn_submit_interview")
                            ) {
                                Text("Send Invitation", fontWeight = FontWeight.Bold)
                            }
                        }

                        if (showReviewForm) {
                            HorizontalDivider()
                            Text("POST VERIFIED RECRUITER REVIEW", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Sponsor Rating: ", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                Slider(
                                    value = ratingStars,
                                    onValueChange = { ratingStars = it },
                                    valueRange = 1f..5f,
                                    steps = 3,
                                    modifier = Modifier.weight(1f).testTag("rating_slider")
                                )
                                Text("${ratingStars.toInt()} ⭐", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            OutlinedTextField(
                                value = reviewFeedback,
                                onValueChange = { reviewFeedback = it },
                                label = { Text("Sponsor Testimonial Comment") },
                                modifier = Modifier.fillMaxWidth().testTag("review_feedback_input")
                            )
                            Button(
                                onClick = {
                                    studentUser?.let { sUser ->
                                        viewModel.submitReview(
                                            targetEmail = sUser.email,
                                            rating = ratingStars,
                                            feedback = reviewFeedback
                                        )
                                        showReviewForm = false
                                    }
                                },
                                modifier = Modifier.align(Alignment.End).testTag("btn_submit_review")
                            ) {
                                Text("Submit Review", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "SKILL VERIFICATION BADGES",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                studentUser?.let { sUser ->
                    if (sUser.verifiedBadges.isEmpty()) {
                        Text("No badges earned yet. Take validation quizzes inside the student panel.", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            sUser.verifiedBadges.split(",").map { it.trim() }.forEach { badge ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFFFEDD5))
                                        .border(1.dp, Color(0xFFF97316), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.WorkspacePremium,
                                            contentDescription = "Badge",
                                            tint = Color(0xFFEA580C),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            "$badge Verified",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFC2410C)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "STUDENT PORTFOLIO PROJECTS",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.5.sp
                )
            }

            if (portfolioProjects.isEmpty()) {
                item {
                    Text("No projects added to display database.", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                }
            } else {
                items(portfolioProjects.size) { index ->
                    val proj = portfolioProjects[index]
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(proj.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(proj.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 16.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("SKILLS DEVELOPED: ${proj.skillsUsed}", fontSize = 10.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                            if (proj.githubUrl.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("🔗 GitHub: ${proj.githubUrl}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "ACHIEVEMENTS GRANTED",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.5.sp
                )
            }

            if (achievements.isEmpty()) {
                item {
                    Text("No achievements granted yet.", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                }
            } else {
                items(achievements.size) { index ->
                    val ach = achievements[index]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when (ach.icon) {
                                "smart_toy" -> Icons.Default.SmartToy
                                "send" -> Icons.Default.Send
                                else -> Icons.Default.EmojiEvents
                            },
                            contentDescription = ach.title,
                            tint = Color(0xFFD97706),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(ach.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(ach.description, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}

// Simple fallback helper matching theme text keys
private val ColorScheme.onSurfaceAnswer: Color get() = this.onSurfaceVariant
