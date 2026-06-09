package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.*
import com.example.data.repository.SbxRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Navigation Screen Definitions
sealed class Screen {
    object Login : Screen()
    object Register : Screen()
    object StudentDashboard : Screen()
    object TasksList : Screen()
    data class TaskDetails(val taskId: Int) : Screen()
    object CompanyDashboard : Screen()
    object CreateTask : Screen()
    object Messaging : Screen()
    object StudentProfile : Screen()
    object CompanyProfile : Screen()
    object LearningHub : Screen() // Brand new screen
    object ResumeBuilder : Screen() // Brand new screen
    data class PublicPortfolio(val studentEmail: String) : Screen() // Brand new screen
}

class SbxViewModel(private val repository: SbxRepository) : ViewModel() {

    // Theme state
    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    fun toggleTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    // Navigation Stack for robust back navigation
    private val navStack = mutableListOf<Screen>(Screen.Login)
    private val _activeScreen = MutableStateFlow<Screen>(Screen.Login)
    val activeScreen: StateFlow<Screen> = _activeScreen.asStateFlow()

    fun navigateTo(screen: Screen) {
        if (_activeScreen.value != screen) {
            navStack.add(screen)
            _activeScreen.value = screen
        }
    }

    fun navigateBack() {
        if (navStack.size > 1) {
            navStack.removeAt(navStack.lastIndex)
            _activeScreen.value = navStack.last()
        }
    }

    fun clearTo(screen: Screen) {
        navStack.clear()
        navStack.add(screen)
        _activeScreen.value = screen
    }

    // Logged in User State
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    // --- Developer Level System Names ---
    fun getLevelName(level: Int): String {
        return when (level) {
            1 -> "Rookie"
            2 -> "Explorer"
            3 -> "Builder"
            4 -> "Specialist"
            5 -> "Expert"
            6 -> "Elite"
            7 -> "Master"
            else -> "Legend"
        }
    }

    // --- Dual Mode Discovery State ---
    private val _isSwipeMode = MutableStateFlow(false)
    val isSwipeMode: StateFlow<Boolean> = _isSwipeMode.asStateFlow()

    fun setSwipeMode(enabled: Boolean) {
        _isSwipeMode.value = enabled
    }

    // --- Saved Tasks ---
    private val _savedTaskIds = MutableStateFlow<Set<Int>>(emptySet())
    val savedTaskIds: StateFlow<Set<Int>> = _savedTaskIds.asStateFlow()

    fun toggleSaveTask(taskId: Int) {
        val current = _savedTaskIds.value.toMutableSet()
        if (current.contains(taskId)) {
            current.remove(taskId)
        } else {
            current.add(taskId)
        }
        _savedTaskIds.value = current
    }

    // --- Public Portfolio Access (For Recruiter or Student Showcase) ---
    val selectedPublicStudentEmail = MutableStateFlow<String?>(null)
    val selectedPublicStudentUser = selectedPublicStudentEmail.flatMapLatest { email ->
        if (email != null) {
            flow<UserEntity?> {
                emit(repository.getUserByEmail(email))
            }
        } else flowOf<UserEntity?>(null)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val selectedPublicStudentPortfolio = selectedPublicStudentEmail.flatMapLatest { email ->
        if (email != null) repository.getPortfolioProjectsForStudent(email) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedPublicStudentResume = selectedPublicStudentEmail.flatMapLatest { email ->
        if (email != null) repository.getResumeForStudent(email) else flowOf(null)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val selectedPublicStudentAchievements = selectedPublicStudentEmail.flatMapLatest { email ->
        if (email != null) repository.getAchievementsForStudent(email) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun navigateToPublicPortfolio(email: String) {
        selectedPublicStudentEmail.value = email
        navigateTo(Screen.PublicPortfolio(email))
    }

    // --- Dynamic Profile Completion (Recruiter Trust Feature) ---
    fun getProfileCompletionPercentage(user: UserEntity?, resume: ResumeEntity?, portfolioCount: Int): Int {
        if (user == null) return 0
        var score = 20 // starts with registered account
        if (user.bio.isNotEmpty() && user.bio.length > 10) score += 15
        if (user.skills.isNotEmpty()) score += 15
        if (user.githubUrl.isNotEmpty()) score += 10
        if (user.linkedinUrl.isNotEmpty()) score += 10
        if (resume != null && resume.education.isNotEmpty()) score += 15
        if (portfolioCount > 0) score += 15
        return score.coerceAtMost(100)
    }

    // --- Dynamic Student Core State Flows from Room ---
    val studentAchievements = currentUser.flatMapLatest { user ->
        if (user != null) repository.getAchievementsForStudent(user.email) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val studentPortfolioProjects = currentUser.flatMapLatest { user ->
        if (user != null) repository.getPortfolioProjectsForStudent(user.email) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val studentResume = currentUser.flatMapLatest { user ->
        if (user != null) repository.getResumeForStudent(user.email) else flowOf(null)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val studentInterviews = currentUser.flatMapLatest { user ->
        if (user != null) {
            if (user.userType == "STUDENT") {
                repository.getInterviewsForStudent(user.email)
            } else {
                repository.getAllInterviews()
            }
        } else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val studentLearningTracks = currentUser.flatMapLatest { user ->
        if (user != null) repository.getLearningTracksForStudent(user.email) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Matching Engine Percentage Calculation ---
    fun getMatchPercentage(task: TaskEntity, user: UserEntity?): Int {
        if (user == null) return 50
        var score = 55
        
        // Skill categories overlap match
        val taskSkills = task.skills.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
        val userSkills = user.skills.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
        val matchingSkills = taskSkills.intersect(userSkills.toSet())
        if (matchingSkills.isNotEmpty()) {
            score += matchingSkills.size * 12
        }
        
        // Badges matching skills
        val userBadges = user.verifiedBadges.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
        for (badge in userBadges) {
            if (task.skills.lowercase().contains(badge) || task.title.lowercase().contains(badge)) {
                score += 15
            }
        }
        
        // Difficulty adjustments
        val taskDiff = task.difficulty.lowercase()
        if (user.level >= 5 && taskDiff == "advanced") score += 10
        if (user.level in 3..4 && taskDiff == "intermediate") score += 10
        if (user.level <= 2 && taskDiff == "beginner") score += 10
        
        // Minor boost for general XP
        if (user.xp > 500) score += 5

        return score.coerceIn(40, 99)
    }

    // --- Mock Seeding Helper for Gamification Sandbox ---
    private fun preseedStudentSandboxData(email: String) {
        viewModelScope.launch {
            // Pre-seed 2 Achievements
            val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date())
            repository.insertAchievement(
                AchievementEntity(
                    studentEmail = email,
                    title = "First Bridge Cadet",
                    description = "Logged inside the SkillsBridgeExchange talent pipeline.",
                    icon = "school",
                    grantedDate = dateStr
                )
            )
            repository.insertAchievement(
                AchievementEntity(
                    studentEmail = email,
                    title = "AI Career Consultation",
                    description = "Consulted Career AI Mentor regarding talent matching.",
                    icon = "smart_toy",
                    grantedDate = dateStr
                )
            )

            // Pre-seed 1 Portfolio Project
            repository.insertPortfolioProject(
                PortfolioProjectEntity(
                    studentEmail = email,
                    title = "SpaceSync Monorepo Dashboard",
                    description = "Built a responsive Kotlin & Jetpack Compose terminal simulation dashboard with beautiful radial ambient UI widgets.",
                    skillsUsed = "Kotlin, JC, Canvas Draw",
                    githubUrl = "github.com/sbx-engineer/spacesync-dashboard",
                    liveUrl = "spacesync.sh"
                )
            )

            // Pre-seed Learning Tracks
            val tracks = listOf(
                Pair("AI", "Learn basic and advanced attention mechanisms, model decoding, neural fine-tuning, and direct API integration using Gemini."),
                Pair("Cybersecurity", "Secure backend server endpoints, configure password cryptography with robust salting, and defend against query parameter injections."),
                Pair("Mobile Development", "Configure robust Jetpack Compose state management, model-driven architectures, and responsive adaptive interfaces for multi-window/tablet devices."),
                Pair("Web Development", "Master modern frontend frameworks, dynamic styling systems, reactive state management, and real-time full-stack API integration flow pipelines."),
                Pair("Data Science", "Perform deep statistical research, compile scalable machine learning training datasets, and clean multi-variable inputs with Python libraries."),
                Pair("Cloud Computing", "Architect scalable cloud infrastructure, load balance containerized microservices, configure serverless functions, and optimize secure database clusters.")
            )
            for (track in tracks) {
                repository.insertLearningTrack(
                    LearningTrackEntity(
                        trackName = track.first,
                        description = track.second,
                        totalModules = 4,
                        currentModule = 1,
                        studentEmail = email,
                        isCompleted = false
                    )
                )
            }

            // Pre-seed starting resume
            repository.insertResume(
                ResumeEntity(
                    studentEmail = email,
                    education = "Stanford University - BS Computer Science",
                    experience = "Open Source Library Contributor, Hackathon Winner 2025",
                    skills = "Kotlin, React, TypeScript, Compose, Jetpack",
                    projects = "SpaceSync Monorepo Dashboard, Android TTS App",
                    certifications = "Google Professional Cloud Dev",
                    aiSuggestions = "Add metrics like +12% performance, outline specific state management libraries like Riverpod or Flow."
                )
            )
        }
    }

    // --- Carrier Command Center Models ---
    data class MentorMessage(
        val sender: String, // "AI" or "USER"
        val content: String,
        val timestamp: String = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.US).format(java.util.Date())
    )

    data class UniversityRank(
        val name: String,
        val points: Int,
        val activeStudents: Int,
        val rank: Int,
        val discipline: String = "Engineering"
    )

    data class QuizQuestion(
        val text: String,
        val options: List<String>,
        val correctIndex: Int
    )

    val activeAssessment = MutableStateFlow<String?>(null) // "Python", "Flutter", "React", "AI", "Cybersecurity"
    val quizAnswers = MutableStateFlow<Map<Int, Int>>(emptyMap())
    val quizResultState = MutableStateFlow<String?>(null)

    // Real-time task notifications
    val liveNotification = MutableSharedFlow<TaskEntity>(extraBufferCapacity = 5)

    private val _aiMentorMessages = MutableStateFlow<List<MentorMessage>>(
        listOf(
            MentorMessage("AI", "Hello! I am your SBX Career AI Mentor. 🚀\nI can help optimize your CV, guide your learning roadmaps, or suggest what skills to build next. Ask me anything!")
        )
    )
    val aiMentorMessages: StateFlow<List<MentorMessage>> = _aiMentorMessages.asStateFlow()

    private val _universityRanks = MutableStateFlow<List<UniversityRank>>(
        listOf(
            UniversityRank("ECU (Egyptian Chinese University)", 4850, 48, 1, "Software Engineering"),
            UniversityRank("Cairo University", 3920, 32, 2, "Computer Science"),
            UniversityRank("Ain Shams University", 3210, 24, 3, "Information Systems"),
            UniversityRank("American University in Cairo", 2800, 15, 4, "Data Science"),
            UniversityRank("Alexandria University", 2150, 11, 5, "Computer Engineering")
        )
    )
    val universityRanks: StateFlow<List<UniversityRank>> = _universityRanks.asStateFlow()

    val assessmentsMap = mapOf(
        "Python" to listOf(
            QuizQuestion("What is the primary utility of list comprehensions in Python?", listOf("To make code execution faster via multi-threading", "To write concise, readable, one-line list instantiations", "To encrypt string variables automatically", "None of the above"), 1),
            QuizQuestion("Which keyword handles generator outputs dynamically in Python loops?", listOf("return", "emit", "yield", "produce"), 2),
            QuizQuestion("What module manages high-performance asynchronous execution loop structures?", listOf("threading", "asyncio", "multiprocessing", "concurrent.futures"), 1)
        ),
        "Flutter" to listOf(
            QuizQuestion("How does Flutter achieve extremely high UI rendering performance?", listOf("By compilation directly to native ARM machine code", "By using high-level WebView layers", "By interpreting JS strings at runtime", "None of the above"), 0),
            QuizQuestion("Which architectural pattern is officially recommended for scalable reactive state in Flutter?", listOf("MVC", "Redux", "Bloc / Riverpod", "Angular components"), 2),
            QuizQuestion("What command completes code generation tasks (like packing JSON models)?", listOf("flutter run app", "flutter pub run build_runner build", "flutter compile dev", "npm run generate"), 1)
        ),
        "React" to listOf(
            QuizQuestion("Which hook caches a computed value specifically to avoid unnecessary recalculations?", listOf("useCallback", "useMemo", "useState", "useEffect"), 1),
            QuizQuestion("What performs visual differential updates comparing virtual nodes?", listOf("Reconciliation (Fiber Tree)", "Shadow DOM Engine", "Babel Transpilation", "Webpack Loader"), 0),
            QuizQuestion("What is a pure components core requirement in React?", listOf("Never rendering dynamic text", "Not modifying state input during layout passes", "Always returning a promise", "Extending ActivityLifecycle"), 1)
        ),
        "AI" to listOf(
            QuizQuestion("What fundamental attention architecture is the core of LLMs like Gemini?", listOf("Transformer Self-Attention", "Recurrent LSTM", "Convolutional Max-Pooling", "Random Forest Trees"), 0),
            QuizQuestion("What does the temperature parameter control during Gemini decoding?", listOf("Processing GPU heat limit", "Output generation randomness (creativity)", "The API context limit size", "The token speed count"), 1),
            QuizQuestion("Which technique corrects model hallucinations using reliable dynamic external lookups?", listOf("RAG (Retrieval-Augmented Generation)", "Zero-Shot Prompting", "Fine-Tuning Lora weights", "RLHF"), 0)
        ),
        "Cybersecurity" to listOf(
            QuizQuestion("Which cryptographic protocol guarantees secure encryption over the worldwide web (HTTPS)?", listOf("FTP", "TLS / SSL", "SSH-Tunneling", "SHA-256 Hash"), 1),
            QuizQuestion("How should a secure backend safeguard passwords prior to database insertion?", listOf("Base64 Encoding", "Plain Text with salt", "Hashing with a robust salt (bcrypt / Argon2)", "AES Symmetric Encryption"), 2),
            QuizQuestion("What injection attack pattern is neutralized by adopting SQL parameterized queries?", listOf("XSS (Cross-Site Scripting)", "XSRF (Request Forgery)", "SQL Injection", "DDoS Buffer Overflow"), 2)
        )
    )

    // Swipe index
    private val _swipeIndex = MutableStateFlow(0)
    val swipeIndex: StateFlow<Int> = _swipeIndex.asStateFlow()

    fun nextSwipe() {
        viewModelScope.launch {
            val total = filteredTasks.value.size
            if (total > 0) {
                _swipeIndex.value = (_swipeIndex.value + 1) % total
            }
        }
    }

    // Tasks and advanced filters
    val allTasks: StateFlow<List<TaskEntity>> = repository.getAllTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _selectedDifficulty = MutableStateFlow("All")
    val selectedDifficulty: StateFlow<String> = _selectedDifficulty.asStateFlow()

    private val _remoteOnly = MutableStateFlow(false)
    val remoteOnly: StateFlow<Boolean> = _remoteOnly.asStateFlow()

    // Additional filter streams
    private val _selectedOpportunityType = MutableStateFlow("All")
    val selectedOpportunityType: StateFlow<String> = _selectedOpportunityType.asStateFlow()

    private val _selectedSkillFilter = MutableStateFlow("All")
    val selectedSkillFilter: StateFlow<String> = _selectedSkillFilter.asStateFlow()

    private val _selectedPaymentFilter = MutableStateFlow("All") // "All", "Paid Only", "Unpaid / Volunteer"
    val selectedPaymentFilter: StateFlow<String> = _selectedPaymentFilter.asStateFlow()

    private val _sortBy = MutableStateFlow("Default") // "Default", "Budget: High to Low", "Deadline: Soonest", "Match Score: Highest"
    val sortBy: StateFlow<String> = _sortBy.asStateFlow()

    val filteredTasks: StateFlow<List<TaskEntity>> = combine(
        allTasks,
        _searchQuery,
        _selectedCategory,
        _selectedDifficulty,
        _remoteOnly,
        _selectedOpportunityType,
        _selectedSkillFilter,
        _selectedPaymentFilter,
        _sortBy,
        _currentUser
    ) { flowValues ->
        val tasks = flowValues[0] as List<TaskEntity>
        val query = flowValues[1] as String
        val cat = flowValues[2] as String
        val diff = flowValues[3] as String
        val remote = flowValues[4] as Boolean
        val oppType = flowValues[5] as String
        val skillFilter = flowValues[6] as String
        val paymentFilter = flowValues[7] as String
        val sorting = flowValues[8] as String
        val user = flowValues[9] as UserEntity?

        val earnMode = user?.earnWhileLearningMode == true

        var list = tasks.filter { task ->
            val matchesQuery = task.title.contains(query, ignoreCase = true) ||
                    task.companyName.contains(query, ignoreCase = true) ||
                    task.description.contains(query, ignoreCase = true) ||
                    task.skills.contains(query, ignoreCase = true)

            val matchesCategory = cat == "All" || task.category.equals(cat, ignoreCase = true)

            val matchesDifficulty = if (earnMode) {
                task.difficulty.equals("Beginner", ignoreCase = true) || task.difficulty.equals("Intermediate", ignoreCase = true)
            } else {
                diff == "All" || task.difficulty.equals(diff, ignoreCase = true)
            }

            val matchesRemote = !remote || task.isRemote

            // Filter for opportunity type: Internship, Project, Part Time Job, Freelance, Volunteer
            val matchesOppType = when (oppType) {
                "All" -> true
                "Internship" -> task.title.lowercase().contains("intern") || task.description.lowercase().contains("intern")
                "Project" -> task.title.lowercase().contains("project") || task.description.lowercase().contains("project") || task.title.lowercase().contains("dashboard") || task.title.lowercase().contains("playbook") || task.title.lowercase().contains("module") || task.title.lowercase().contains("audit")
                "Part Time Job" -> task.title.lowercase().contains("part time") || task.title.lowercase().contains("part-time") || task.description.lowercase().contains("part time") || task.description.lowercase().contains("part-time")
                "Freelance" -> task.title.lowercase().contains("freelance") || task.title.lowercase().contains("contract") || task.description.lowercase().contains("freelance") || task.title.lowercase().contains("gig") || task.description.lowercase().contains("contract")
                "Volunteer" -> task.budget.lowercase().contains("unpaid") || task.budget.lowercase().contains("volunteer") || task.title.lowercase().contains("volunteer") || task.description.lowercase().contains("volunteer")
                else -> true
            }

            // Payment check: "All", "Paid Only", "Unpaid / Volunteer"
            val matchesPayment = when (paymentFilter) {
                "All" -> true
                "Paid Only" -> !task.budget.contains("unpaid", ignoreCase = true) && !task.budget.contains("volunteer", ignoreCase = true) && !task.budget.contains("$0") && !task.title.contains("volunteer", ignoreCase = true)
                "Unpaid / Volunteer" -> task.budget.contains("unpaid", ignoreCase = true) || task.budget.contains("volunteer", ignoreCase = true) || task.budget.contains("$0") || task.title.contains("volunteer", ignoreCase = true)
                else -> true
            }

            // Skill specific filter
            val matchesSkill = skillFilter == "All" || task.skills.contains(skillFilter, ignoreCase = true)

            matchesQuery && matchesCategory && matchesDifficulty && matchesRemote && matchesOppType && matchesPayment && matchesSkill
        }

        // Apply Sorting Options
        list = when (sorting) {
            "Budget: High to Low" -> {
                list.sortedByDescending {
                    val rawNum = it.budget.replace(Regex("[^0-9]"), "")
                    rawNum.toIntOrNull() ?: 0
                }
            }
            "Deadline: Soonest" -> {
                list.sortedBy { it.deadline }
            }
            "Match Score: Highest" -> {
                list.sortedByDescending { getMatchPercentage(it, user) }
            }
            else -> {
                if (earnMode) {
                    list.sortedWith(compareBy { if (it.difficulty.equals("Beginner", ignoreCase = true)) 0 else 1 })
                } else {
                    list
                }
            }
        }
        list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filter update actions
    fun updateSearchQuery(query: String) { _searchQuery.value = query }
    fun selectCategory(category: String) { _selectedCategory.value = category }
    fun selectDifficulty(diff: String) { _selectedDifficulty.value = diff }
    fun setRemoteOnly(remote: Boolean) { _remoteOnly.value = remote }
    fun selectOpportunityType(type: String) { _selectedOpportunityType.value = type }
    fun selectSkillFilter(skill: String) { _selectedSkillFilter.value = skill }
    fun selectPaymentFilter(filter: String) { _selectedPaymentFilter.value = filter }
    fun setSortBy(sort: String) { _sortBy.value = sort }

    // Selected Task Detail State
    private val _selectedTaskId = MutableStateFlow<Int?>(null)
    val selectedTask: StateFlow<TaskEntity?> = _selectedTaskId
        .flatMapLatest { id ->
            if (id != null) {
                repository.getTaskById(id)
            } else {
                flowOf(null)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun selectTask(taskId: Int) {
        _selectedTaskId.value = taskId
        navigateTo(Screen.TaskDetails(taskId))
    }

    // Applications list
    private val _allApplications = MutableStateFlow<List<ApplicationEntity>>(emptyList())
    val allApplications: StateFlow<List<ApplicationEntity>> = _allApplications.asStateFlow()

    // Dashboard calculations
    val activeApplicationsCount: StateFlow<Int> = _allApplications.map { list ->
        list.count { it.status == "Pending" || it.status == "Interviewing" || it.status == "Interview Scheduled" }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val completedTasksCount: StateFlow<Int> = _allApplications.map { list ->
        list.count { it.status == "Accepted" || it.status == "Completed" }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Chat Messenger State
    private val _selectedChannelId = MutableStateFlow("general")
    val selectedChannelId: StateFlow<String> = _selectedChannelId.asStateFlow()

    val currentChannelMessages: StateFlow<List<MessageEntity>> = _selectedChannelId
        .flatMapLatest { channel ->
            repository.getMessagesForChannel(channel)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectChannel(channelId: String) {
        _selectedChannelId.value = channelId
    }

    // Prepopulate DB on start if empty
    init {
        viewModelScope.launch {
            val tasks = repository.getAllTasks().first()
            if (tasks.isEmpty()) {
                seedInitialData()
            }
            currentUser.collect { user ->
                if (user != null) {
                    if (user.userType == "STUDENT") {
                        repository.getApplicationsForStudent(user.email).collect { apps ->
                            _allApplications.value = apps
                        }
                    } else {
                        repository.getAllApplications().collect { apps ->
                            _allApplications.value = apps
                        }
                    }
                }
            }
        }
    }

    // Preseed mock SaaS database contents
    private suspend fun seedInitialData() {
        val seedTasks = listOf(
            TaskEntity(
                companyName = "Stripe",
                title = "Stripe Checkout React Native Integration (Freelance Contract)",
                description = "We are rebuilding our mobile checkout module and need an experienced student developer to integrate dynamic taxation, split payouts, and Apple Pay modules using the modern Stripe RN SDK. Detailed deliverables include UI components, rigorous edge-case payment testing, and API integration guides.",
                skills = "React Native, Stripe API, TypeScript, Jest",
                budget = "$2,400",
                deadline = "June 30, 2026",
                category = "Mobile Development",
                difficulty = "Advanced",
                isRemote = true
            ),
            TaskEntity(
                companyName = "Vercel",
                title = "Optimize Turborepo Workspace Build Cache Pipelines (Project Task)",
                description = "Our client engineering team has reported slow cold build times in extremely large monorepos. We need a modern, high-performance optimization audit on workspace dependencies. You will set up custom remote task hashing, analyze and trim redundant Webpack configurations, and deliver a benchmark score dashboard.",
                skills = "NodeJS, Turborepo, NextJS, CI/CD",
                budget = "$1,850",
                deadline = "July 15, 2026",
                category = "Web Development",
                difficulty = "Advanced",
                isRemote = true
            ),
            TaskEntity(
                companyName = "Figma",
                title = "Automated Component Library Audit Tool (Project Task)",
                description = "Design system scale is an ongoing challenge. Build a Figma plugin in TypeScript that scans a file, checks if all text and color nodes are connected to local material/token tokens, and prints a visual compliance score sheet with bulk-fix utilities.",
                skills = "TypeScript, Figma Plugin API, CSS",
                budget = "$1,500",
                deadline = "June 25, 2026",
                category = "Web Development",
                difficulty = "Intermediate",
                isRemote = true
            ),
            TaskEntity(
                companyName = "Linear",
                title = "Interactive Keyboard Shortcut Playbook (Part Time Job)",
                description = "Create a gorgeous, interactive educational onboarding wizard web application that teaches users active Linear keyboard hotkeys through a gamified challenge platform. Minimal animations, elegant typography and high contrast feedback are critical.",
                skills = "React, TailwindCSS, Framer Motion",
                budget = "$1,200",
                deadline = "July 08, 2026",
                category = "Web Development",
                difficulty = "Intermediate",
                isRemote = true
            ),
            TaskEntity(
                companyName = "Notion",
                title = "Developer Documentation Guide Restructuring (Part Time Job)",
                description = "Restructure and beautify our developer facing API reference guides. Write comprehensive, clean code sample blocks for SDK endpoints in Kotlin, Go, and Python. Setup automated Markdown testing to ensure no dead URL links exist.",
                skills = "Technical Writing, API Docs, Markdown",
                budget = "$850",
                deadline = "June 20, 2026",
                category = "Web Development",
                difficulty = "Beginner",
                isRemote = true
            ),
            TaskEntity(
                companyName = "Attentive",
                title = "SMS Campaign Conversion Rate Analytics Dashboard (Project Task)",
                description = "Build a light SaaS reporting page for companies to view click-through-rates, custom demographic conversions, and revenue insights. We will provide mock JSON payloads, you build responsive Vico/Canvas charts and interactive filter forms.",
                skills = "Compose, Kotlin, Coroutines, Vico Charts",
                budget = "$1,100",
                deadline = "July 01, 2026",
                category = "Data Science",
                difficulty = "Intermediate",
                isRemote = false
            ),
            TaskEntity(
                companyName = "Google",
                title = "Winter AI Research Internship (Large Language Models)",
                description = "Join our main Google DeepMind architecture validation team as a winter research intern. You will construct custom benchmarking suites for routing multi-token reasoning flows using Jax and Python, evaluate contextual attention limits, and optimize server-side model decoding latency constraints.",
                skills = "Jax, Python, PyTorch, LLMs, Gemini",
                budget = "$6,500 / mo",
                deadline = "November 30, 2026",
                category = "AI",
                difficulty = "Advanced",
                isRemote = true
            ),
            TaskEntity(
                companyName = "ClimateTech Foundation",
                title = "Climate Graph Database Redesign (Volunteer Project)",
                description = "We are seeking a passionate volunteer developer to contribute to our open-source carbon footprint tracker monorepo. Help map Graph Database relations into responsive Jetpack Compose canvas visualizer maps, completely customizable for environmental nonprofits.",
                skills = "Kotlin, Compose, Canvas, Neo4j, Graphing",
                budget = "Unpaid (Volunteer)",
                deadline = "July 30, 2026",
                category = "Data Science",
                difficulty = "Beginner",
                isRemote = true
            ),
            TaskEntity(
                companyName = "Supabase",
                title = "Billing UX Flow Migration (Freelance Contract)",
                description = "A swift freelance contract to overhaul legacy user workspace tier billing calculators. Integrate dynamic multi-seat layouts, premium plans breakdown forms, and real-time Stripe checkout receipt status callbacks.",
                skills = "React, TailwindCSS, TypeScript, Stripe",
                budget = "$1,900 Fixed",
                deadline = "June 30, 2026",
                category = "Web Development",
                difficulty = "Intermediate",
                isRemote = true
            ),
            TaskEntity(
                companyName = "Vercel",
                title = "Web Framework Technical Advocate Internship",
                description = "Evangelize modern Next.js Server Actions and core middleware hydration flows. Design highly interactive developer playgrounds, write clear code samples, and publish modular educational guides for enterprise customers.",
                skills = "NextJS, React, Markdown, Next API",
                budget = "$3,200 / mo",
                deadline = "August 15, 2026",
                category = "Web Development",
                difficulty = "Intermediate",
                isRemote = true
            ),
            TaskEntity(
                companyName = "SafeWater NGO",
                title = "Community Water Purity Dashboard (NGO Volunteer)",
                description = "Social impact project seeking a self-taught engineer to configure simplified local testing databases. Secure endpoints, configure password cryptography with robust salting, and defend against query parameter injections. Build straightforward fillable forms, secure local CSV export pipelines, and basic responsive tracking cards.",
                skills = "React, TailwindCSS, Supabase, LocalDB, Cryptography, Cybersecurity",
                budget = "Unpaid (Volunteer)",
                deadline = "September 10, 2026",
                category = "Cybersecurity",
                difficulty = "Beginner",
                isRemote = true
            ),
            TaskEntity(
                companyName = "DeepMind",
                title = "AI Model Fine-Tuning Part Time Job",
                description = "Configure custom benchmarks for routing reasoning flows, fine-tune contextual attention limits for AI, and optimize decoders.",
                skills = "Python, PyTorch, Jax, LLMs",
                budget = "$4,500 / mo",
                deadline = "December 15, 2026",
                category = "AI",
                difficulty = "Advanced",
                isRemote = true
            ),
            TaskEntity(
                companyName = "CrowdStrike",
                title = "Cybersecurity SOC Analyst Part Time Job",
                description = "Monitor workspace cloud server logs, verify signature compliance parameters, perform local vulnerability testing pipelines.",
                skills = "Cybersecurity, Python, Linux, Bash",
                budget = "$3,900 / mo",
                deadline = "October 20, 2026",
                category = "Cybersecurity",
                difficulty = "Intermediate",
                isRemote = true
            ),
            TaskEntity(
                companyName = "AWS",
                title = "Cloud Infrastructure Terraform Deployments (Freelance Contract)",
                description = "Build a light SaaS reporting page for companies to view cloud resources, AWS budgets, and Terraform plans. We will provide mock config modules, you build responsive deployment dashboard and status indicators.",
                skills = "Terraform, AWS, Cloud, Node.js",
                budget = "$2,800",
                deadline = "August 30, 2026",
                category = "Cloud Computing",
                difficulty = "Advanced",
                isRemote = true
            )
        )

        for (task in seedTasks) {
            repository.insertTask(task)
        }

        val seedMessages = listOf(
            MessageEntity(
                channelId = "general",
                senderName = "Alex Riviera (Stripe)",
                senderRole = "COMPANY",
                content = "Welcome everyone to Sbx Bridges! This general channel is for students and tech companies to converse directly about active opportunities and skill bridging."
            ),
            MessageEntity(
                channelId = "general",
                senderName = "Marcus Vance",
                senderRole = "STUDENT",
                content = "Great to be here! Looking forward to applying for some mobile checkout tasks. Let me know if anyone has questions about my Kotlin/RN skills!"
            ),
            MessageEntity(
                channelId = "general",
                senderName = "Lee (Vercel)",
                senderRole = "COMPANY",
                content = "We just posted an advanced Turborepo build speed optimization task! Happy to answer any questions about the remote caching requirement right here."
            )
        )

        for (msg in seedMessages) {
            repository.insertMessage(msg)
        }
    }

    // --- Authentication Actions ---
    fun login(email: String, userType: String, onResponse: (Boolean) -> Unit) {
        viewModelScope.launch {
            val trimmedEmail = email.trim()
            if (trimmedEmail.isEmpty()) {
                onResponse(false)
                return@launch
            }

            var user = repository.getUserByEmail(trimmedEmail)
            if (user == null) {
                val defaultName = trimmedEmail.substringBefore("@")
                    .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }

                val defaultBio = if (userType == "STUDENT") {
                    "Computer Science undergraduate. Passionate about Fullstack NextJS, Kotlin App design, and API integrations."
                } else {
                    "Product Engineering team scaling modern developer toolchains and integrations."
                }

                val defaultSkills = if (userType == "STUDENT") {
                    "Kotlin, React, TypeScript, Jetpack Compose, Tailwind"
                } else ""

                val defaultIndustry = if (userType == "COMPANY") {
                    "Developer Tools / Fintech"
                } else ""

                user = UserEntity(
                    email = trimmedEmail,
                    userType = userType,
                    name = defaultName,
                    bio = defaultBio,
                    skills = defaultSkills,
                    companyIndustry = defaultIndustry,
                    avatarUrl = defaultName.lowercase().take(3),
                    xp = 200,
                    level = 2
                )
                repository.insertUser(user)
                
                if (userType == "STUDENT") {
                    preseedStudentSandboxData(trimmedEmail)
                }
            }

            _currentUser.value = user
            _searchQuery.value = ""
            _selectedCategory.value = "All"
            _selectedDifficulty.value = "All"
            _remoteOnly.value = false

            if (user.userType == "STUDENT") {
                clearTo(Screen.StudentDashboard)
            } else {
                clearTo(Screen.CompanyDashboard)
            }
            onResponse(true)
        }
    }

    fun register(email: String, fullName: String, userType: String, description: String, skillsOrIndustry: String, onResponse: (Boolean) -> Unit) {
        viewModelScope.launch {
            val trimmedEmail = email.trim()
            if (trimmedEmail.isEmpty() || fullName.isEmpty()) {
                onResponse(false)
                return@launch
            }

            val skills = if (userType == "STUDENT") skillsOrIndustry else ""
            val industry = if (userType == "COMPANY") skillsOrIndustry else ""

            val user = UserEntity(
                email = trimmedEmail,
                userType = userType,
                name = fullName.trim(),
                bio = description.trim(),
                skills = skills.trim(),
                companyIndustry = industry.trim(),
                avatarUrl = fullName.trim().lowercase().take(3),
                xp = 100,
                level = 1
            )

            repository.insertUser(user)
            _currentUser.value = user

            _searchQuery.value = ""
            _selectedCategory.value = "All"
            _selectedDifficulty.value = "All"
            _remoteOnly.value = false

            if (userType == "STUDENT") {
                preseedStudentSandboxData(trimmedEmail)
                clearTo(Screen.StudentDashboard)
            } else {
                clearTo(Screen.CompanyDashboard)
            }
            onResponse(true)
        }
    }

    fun logout() {
        _currentUser.value = null
        clearTo(Screen.Login)
    }

    // --- Student Actions ---
    fun applyToTask(taskId: Int, coverLetter: String, onComplete: () -> Unit) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date())
            val app = ApplicationEntity(
                taskId = taskId,
                studentName = user.name,
                studentEmail = user.email,
                status = "Pending",
                appliedDate = dateStr,
                coverLetter = coverLetter.trim()
            )
            repository.insertApplication(app)

            // Dynamic XP reward for First Application
            val currentApps = _allApplications.value
            if (currentApps.isEmpty()) {
                awardAchievement(
                    "First Application Cadet",
                    "Submitted your very first professional task application.",
                    "send"
                )
                gainXpAndCheckLevel(100)
            } else {
                gainXpAndCheckLevel(20)
            }

            val companyTask = allTasks.value.find { it.id == taskId }
            if (companyTask != null) {
                val dmChannelId = "dm_${companyTask.companyName.lowercase()}_${user.avatarUrl}"
                repository.insertMessage(
                    MessageEntity(
                        channelId = dmChannelId,
                        senderName = user.name,
                        senderRole = "STUDENT",
                        content = "Hey ${companyTask.companyName}! I just submitted my application for '${companyTask.title}'. Here's my focus statement: '$coverLetter'. Hope we can work together!"
                    )
                )
                repository.insertMessage(
                    MessageEntity(
                        channelId = dmChannelId,
                        senderName = "${companyTask.companyName} Bot",
                        senderRole = "COMPANY",
                        content = "Hi ${user.name}, thanks for applying! We've received your cover letter and skills inventory ($user.skills). Our engineers are reviewing it and will message you shortly!"
                    )
                )
            }
            onComplete()
        }
    }

    // --- Portfolio Management Actions ---
    fun addPortfolioProject(title: String, description: String, skills: String, github: String, live: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.insertPortfolioProject(
                PortfolioProjectEntity(
                    studentEmail = user.email,
                    title = title.trim(),
                    description = description.trim(),
                    skillsUsed = skills.trim(),
                    githubUrl = github.trim(),
                    liveUrl = live.trim()
                )
            )
            awardAchievement(
                "Showcase Architect",
                "Successfully added a portfolio project to your designer catalog.",
                "folder_special"
            )
            gainXpAndCheckLevel(80)
        }
    }

    fun deletePortfolioProject(projectId: Int) {
        viewModelScope.launch {
            repository.deletePortfolioProject(projectId)
        }
    }

    // --- Resume Builder Actions ---
    fun updateResume(edu: String, exp: String, sks: String, prjs: String, certs: String, suggestions: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.insertResume(
                ResumeEntity(
                    studentEmail = user.email,
                    education = edu.trim(),
                    experience = exp.trim(),
                    skills = sks.trim(),
                    projects = prjs.trim(),
                    certifications = certs.trim(),
                    aiSuggestions = suggestions.trim()
                )
            )
            gainXpAndCheckLevel(40)
        }
    }

    fun requestAiResumeAudit(edu: String, exp: String, sks: String, prjs: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            delay(1000)
            val suggestedText = """
                🤖 **Career AI Resume Insights & Enhancements**
                • **Quantify Metrics**: In your experience, specify how you optimized layouts (e.g., 'rendered frames in <16ms causing 24% load decrease').
                • **Add Certification Alignment**: Mentioning 'Verified Security Badges' will boost matching score for senior Stripe components (+18%).
                • **Skill Insertion**: Ensure 'TypeScript' matches your Figma plugin projects directly.
            """.trimIndent()
            
            repository.insertResume(
                ResumeEntity(
                    studentEmail = user.email,
                    education = edu.trim(),
                    experience = exp.trim(),
                    skills = sks.trim(),
                    projects = prjs.trim(),
                    aiSuggestions = suggestedText
                )
            )

            _aiMentorMessages.value = _aiMentorMessages.value + MentorMessage(
                "AI",
                "I have audited your live resume! 📝\nAdded specialized suggestions matching top tasks in your stream. Access your Resume Builder to review details."
            )
        }
    }

    // --- Interview Management Actions ---
    fun scheduleInterview(applicationId: Int, taskId: Int, studentEmail: String, studentName: String, time: String, notes: String) {
        val company = _currentUser.value ?: return
        viewModelScope.launch {
            val interview = InterviewEntity(
                applicationId = applicationId,
                taskId = taskId,
                studentEmail = studentEmail,
                studentName = studentName,
                companyName = company.name,
                scheduledTime = time,
                notes = notes
            )
            repository.insertInterview(interview)

            // Update application status to "Interview Scheduled"
            repository.updateApplicationStatus(applicationId, "Interview Scheduled")

            // Send notification message to student general DM
            val dmChannelId = "dm_${company.name.lowercase()}_${studentName.lowercase().take(3)}"
            repository.insertMessage(
                MessageEntity(
                    channelId = dmChannelId,
                    senderName = company.name,
                    senderRole = "COMPANY",
                    content = "💡 Great news! We would love to interview you for our task. Scheduled: $time. Notes: $notes"
                )
            )
        }
    }

    fun updateInterviewStatus(interviewId: Int, status: String) {
        viewModelScope.launch {
            repository.updateInterviewStatus(interviewId, status)
        }
    }

    // --- Reviews & Ratings Actions ---
    fun submitReview(targetEmail: String, rating: Float, feedback: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.insertReview(
                ReviewEntity(
                    reviewerEmail = user.email,
                    reviewerName = user.name,
                    targetEmail = targetEmail,
                    rating = rating,
                    feedback = feedback
                )
            )
            // If Student is reviewing a Company
            val targetUser = repository.getUserByEmail(targetEmail)
            if (targetUser != null && targetUser.userType == "COMPANY") {
                val oldTrust = targetUser.companyTrustScore
                val newTrust = ((oldTrust * 4) + rating) / 5f
                repository.insertUser(targetUser.copy(companyTrustScore = newTrust))
            }
        }
    }

    // --- Learning Hub Actions ---
    fun startLearningTrack(trackName: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.insertLearningTrack(
                LearningTrackEntity(
                    trackName = trackName,
                    description = "Comprehensive module learning track curated for Sbx pipelines.",
                    totalModules = 4,
                    currentModule = 1,
                    studentEmail = user.email
                )
            )
        }
    }

    fun progressLearningTrack(trackId: Int, currentModule: Int, trackName: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val nextMod = currentModule + 1
            val isFinished = nextMod > 4
            repository.insertLearningTrack(
                LearningTrackEntity(
                    id = trackId,
                    trackName = trackName,
                    description = "Comprehensive module learning track curated for Sbx pipelines.",
                    totalModules = 4,
                    currentModule = if (isFinished) 4 else nextMod,
                    studentEmail = user.email,
                    isCompleted = isFinished
                )
            )

            if (isFinished) {
                awardAchievement(
                    "$trackName Champion",
                    "Completed the $trackName curriculum path fully on SBX.",
                    "military_tech"
                )
                gainXpAndCheckLevel(200)
            } else {
                gainXpAndCheckLevel(50)
            }
        }
    }

    // --- Admin Platform Reporting foundation ---
    fun submitAdminReport(reportedEmail: String, reason: String, comment: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.insertAdminReport(
                AdminReportEntity(
                    reporterEmail = user.email,
                    reportedUserEmail = reportedEmail,
                    reason = reason,
                    comment = comment
                )
            )
        }
    }

    // --- Company Actions ---
    fun publishTask(title: String, category: String, difficulty: String, budget: String, deadline: String, description: String, skills: String, isRemote: Boolean, onComplete: () -> Unit) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val task = TaskEntity(
                companyName = user.name,
                title = title.trim(),
                description = description.trim(),
                skills = skills.trim(),
                budget = budget.trim(),
                deadline = deadline.trim(),
                category = category,
                difficulty = difficulty,
                isRemote = isRemote
            )
            val assignedId = repository.insertTask(task)
            liveNotification.emit(task.copy(id = assignedId.toInt()))
            onComplete()
        }
    }

    fun simulateLiveCompanyUpload() {
        viewModelScope.launch {
            val companies = listOf("Netflix", "HubSpot", "Supabase", "Figma", "DigitalOcean", "Google")
            val titles = listOf(
                "Optimize Core Web Vitals Render Pipelines",
                "Figma Plugin: Auto-Layout Layout Lint Analyzer",
                "Android AV1 Video Decoding Profile Integrator",
                "HubSpot Contacts Synced Pipeline Hook",
                "Deploy Cloud Platform Management Widget",
                "Integrate Gemini Flash Vision Multi-modal Modules"
            )
            val selectedCompany = companies.random()
            val selectedTitle = titles.random()

            val seedDesc = "Sponsors are actively recruiting on Sbx Bridges. Build an expert sandbox prototype that accomplishes: 1) Responsive Compose views. 2) Local database persistence. 3) Full integration checklists with robust error logging. Top active candidates receive fast interview screening."

            val simulatedTask = TaskEntity(
                companyName = selectedCompany,
                title = selectedTitle,
                description = seedDesc,
                skills = "Kotlin, Retrofit, Room Database, Jetpack Compose",
                budget = "$${(1200 + (0..10).random() * 200)}",
                deadline = "End of Semester",
                category = listOf("AI", "Cybersecurity", "Mobile Development", "Web Development", "Data Science", "Cloud Computing").random(),
                difficulty = listOf("Beginner", "Intermediate", "Advanced").random(),
                isRemote = true
            )
            val assignedId = repository.insertTask(simulatedTask)
            liveNotification.emit(simulatedTask.copy(id = assignedId.toInt()))
        }
    }

    fun updateApplicationStatus(appId: Int, status: String) {
        viewModelScope.launch {
            repository.updateApplicationStatus(appId, status)
            // Trigger achievement for student upon first acceptance!
            if (status == "Accepted") {
                val app = _allApplications.value.find { it.id == appId }
                if (app != null) {
                    awardAchievement(
                        "Task Overlord",
                        "Secured an official corporate task contract acceptance.",
                        "workspace_premium"
                    )
                    gainXpAndCheckLevel(150)
                }
            }
        }
    }

    // --- Chat Actions ---
    fun sendMessage(content: String, attachmentName: String? = null) {
        val user = _currentUser.value ?: return
        val currentChannel = _selectedChannelId.value
        val messageText = content.trim()
        if (messageText.isEmpty() && attachmentName == null) return

        viewModelScope.launch {
            val msg = MessageEntity(
                channelId = currentChannel,
                senderName = user.name,
                senderRole = user.userType,
                content = messageText,
                attachmentName = attachmentName
            )
            repository.insertMessage(msg)
        }
    }

    // --- Profile Editing Actions ---
    fun updateProfile(name: String, bio: String, skillsOrIndustry: String) {
        val current = _currentUser.value ?: return
        viewModelScope.launch {
            val updated = current.copy(
                name = name.trim(),
                bio = bio.trim(),
                skills = if (current.userType == "STUDENT") skillsOrIndustry.trim() else "",
                companyIndustry = if (current.userType == "COMPANY") skillsOrIndustry.trim() else ""
            )
            repository.insertUser(updated)
            _currentUser.value = updated
        }
    }

    // --- CV Upload & Profile Upgrades ---
    fun simulateCvUpload(filename: String, github: String, linkedin: String) {
        val current = _currentUser.value ?: return
        viewModelScope.launch {
            val oldSkills = current.skills
            val newSkills = if (oldSkills.isEmpty()) "Flutter, Firebase, TypeScript" else "$oldSkills, Flutter, Firebase, TypeScript"

            val originalXp = current.xp + 100
            val newLevel = evaluateLevelForXp(originalXp)

            val updated = current.copy(
                cvFilename = filename,
                githubUrl = if (github.isEmpty()) "github.com/${current.name.lowercase().replace(" ", "")}" else github,
                linkedinUrl = if (linkedin.isEmpty()) "linkedin.com/in/${current.name.lowercase().replace(" ", "")}" else linkedin,
                skills = newSkills,
                xp = originalXp,
                level = newLevel,
                employabilityScore = (current.employabilityScore + 120).coerceAtMost(1000)
            )
            repository.insertUser(updated)
            _currentUser.value = updated

            awardAchievement(
                "CV Builder Verified",
                "Linked professional corporate profiles and uploaded resume documentation.",
                "verified"
            )

            _aiMentorMessages.value = _aiMentorMessages.value + listOf(
                MentorMessage("USER", "Linked my professional identity: CV ($filename), GitHub, & LinkedIn!"),
                MentorMessage("AI", "Perfect! I've scanned your CV & profiles. 🤖\n\n**Analysis Metrics:**\n• **Detected Core Competency:** Flutter Mobile, Firebase Backend, React Componentry, CI/CD.\n• **Match Recommendations:** Stripe, Vercel, and Linear.\n• **Match Score:** **94%** match for 'Stripe Checkout Mobile Integration'.\n\nYour **Employability Score** has jumped to **${updated.employabilityScore}**! 🚀 Try passing a **Flutter Assessment** next to unlock your verification badge.")
            )
        }
    }

    // --- Premium Verified Skill Badges (Assessments) ---
    fun startAssessment(quizType: String) {
        activeAssessment.value = quizType
        quizAnswers.value = emptyMap()
        quizResultState.value = null
    }

    fun selectQuizAnswer(questionIndex: Int, optionIndex: Int) {
        val currentAnswers = quizAnswers.value.toMutableMap()
        currentAnswers[questionIndex] = optionIndex
        quizAnswers.value = currentAnswers
    }

    fun submitAssessmentQuiz() {
        val quizType = activeAssessment.value ?: return
        val questions = assessmentsMap[quizType] ?: return
        val answers = quizAnswers.value
        val current = _currentUser.value ?: return

        var allCorrect = true
        for (i in questions.indices) {
            val correctAns = questions[i].correctIndex
            val selectedAns = answers[i]
            if (selectedAns != correctAns) {
                allCorrect = false
            }
        }

        viewModelScope.launch {
            if (allCorrect) {
                val oldBadges = current.verifiedBadges
                val newBadges = if (oldBadges.isEmpty()) quizType else {
                    if (oldBadges.contains(quizType)) oldBadges else "$oldBadges, $quizType"
                }

                val originalXp = current.xp + 150
                val newLevel = evaluateLevelForXp(originalXp)

                val updated = current.copy(
                    verifiedBadges = newBadges,
                    xp = originalXp,
                    level = newLevel,
                    employabilityScore = (current.employabilityScore + 85).coerceAtMost(1000)
                )
                repository.insertUser(updated)
                _currentUser.value = updated
                quizResultState.value = "PASSED"

                awardAchievement(
                    "$quizType Certification",
                    "Passed skill assessment validation with 100% correct response accuracy.",
                    "card_membership"
                )

                _aiMentorMessages.value = _aiMentorMessages.value + MentorMessage(
                    "AI",
                    "Congratulations! 🎉 You successfully passed the **$quizType Assessment**!\n• Added Verified Badge: **✅ Verified $quizType Developer**\n• Gained **+150 XP** (Now Level $newLevel - ${getLevelName(newLevel)})\n• **Employability Score** raised to **${updated.employabilityScore}/1000**!"
                )
            } else {
                quizResultState.value = "FAILED"
            }
        }
    }

    fun closeAssessment() {
        activeAssessment.value = null
        quizAnswers.value = emptyMap()
        quizResultState.value = null
    }

    // --- Earn While Learning Mode ---
    fun toggleEarnWhileLearning() {
        val current = _currentUser.value ?: return
        viewModelScope.launch {
            val updated = current.copy(
                earnWhileLearningMode = !current.earnWhileLearningMode
            )
            repository.insertUser(updated)
            _currentUser.value = updated

            val stateText = if (updated.earnWhileLearningMode) {
                "Activated 'Earn While Learning' mode! Prioritizing entry-level, low-barrier, mentorship-focused tasks to help you build confidence."
            } else {
                "Standard workspace mode active. Displaying all opportunities."
            }

            _aiMentorMessages.value = _aiMentorMessages.value + MentorMessage("AI", stateText)
        }
    }

    // --- Team Formation ---
    fun registerTeam(teamName: String) {
        val current = _currentUser.value ?: return
        if (teamName.trim().isEmpty()) return
        viewModelScope.launch {
            val updated = current.copy(
                teamName = teamName.trim()
            )
            repository.insertUser(updated)
            _currentUser.value = updated

            _aiMentorMessages.value = _aiMentorMessages.value + MentorMessage(
                "AI",
                "Fantastic! You've formed team **'${teamName.trim()}'**. You can now apply jointly for cross-functional opportunities requiring Flutter Developers, Designers, and Backend engineers."
            )
        }
    }

    // --- Interactive AI Career Mentor Counselor ---
    fun askAiMentor(query: String) {
        if (query.trim().isEmpty()) return
        val current = _currentUser.value ?: return

        viewModelScope.launch {
            val userMsg = MentorMessage("USER", query)
            _aiMentorMessages.value = _aiMentorMessages.value + userMsg

            val lower = query.lowercase()
            val aiReply = when {
                lower.contains("cv") || lower.contains("resume") -> {
                    "CV optimization is crucial! Based on your details, I suggest:\n1. **Lead with impact**: Instead of saying 'built checkouts', state 'Integrated Stripe SDK reducing checkout friction by 18%'.\n2. **Include badges**: Add your 'Verified ${current.verifiedBadges.ifEmpty { "Flutter" }}' status right at the top.\n3. **Github Link**: Keep it pinned with clean Readme files.\n\nOpen the **Resume Builder** from the dashboard for instant feedback!"
                }
                lower.contains("skill") || lower.contains("learn") || lower.contains("next") -> {
                    "Your current skills are **${current.skills.ifEmpty { "Kotlin, React" }}**. To boost your employability score dynamically (+45 points), I highly recommend learning **TypeScript & State Management** next.\nThere is an active opportunity by **Figma** right now requiring TypeScript! Take a mini assessment to earn a badge."
                }
                lower.contains("flutter") || lower.contains("mobile") -> {
                    "Flutter is a powerhouse. Our recommendations:\n1. Master **Riverpod / Bloc** state engines.\n2. Complete a beginner-friendly UI task on Sbx (like 'Key Shortcut Playbook').\nYour verification test score will count heavily for Stripe/Google challenge tasks!"
                }
                lower.contains("level") || lower.contains("xp") || lower.contains("gam") -> {
                    "You are currently **Level ${current.level} (${getLevelName(current.level)})**.\n\n**XP Gain Road:**\n• Complete 1 gig task: **+100 XP**\n• Earn 1 skill badge: **+150 XP**\n• Enter Monthly Hackathon: **+200 XP**"
                }
                lower.contains("score") || lower.contains("employability") -> {
                    "Your current Employability Score is **${current.employabilityScore}/1000**.\n\n🚀 **Next Recommended Action:**\nComplete the 'Figma Plugin API' task to add +35 points! Passing skill assessments also boosts credit instantly."
                }
                else -> {
                    "I hear you! As your Sbx Mentor, I recommend focusing on building practical, verified task experience. Completing tasks for companies like Stripe, Figma, or Vercel automatically creates a custom **Auto Portfolio Showcase** on your profile, proving your expertise instantly. Would you like to check out active opportunities?"
                }
            }

            delay(800)
            _aiMentorMessages.value = _aiMentorMessages.value + MentorMessage("AI", aiReply)
        }
    }

    // --- Hackathon Contest Submission ---
    fun submitChallengeEntry(challengeTitle: String, submissionUrl: String, onComplete: () -> Unit) {
        val current = _currentUser.value ?: return
        viewModelScope.launch {
            val originalXp = current.xp + 220
            val newLevel = evaluateLevelForXp(originalXp)
            val updated = current.copy(
                xp = originalXp,
                level = newLevel,
                employabilityScore = (current.employabilityScore + 95).coerceAtMost(1000)
            )
            repository.insertUser(updated)
            _currentUser.value = updated

            awardAchievement(
                "Hackathon Gladiator",
                "Submitted active showcase prototype entry to '$challengeTitle'.",
                "emoji_events"
            )

            _aiMentorMessages.value = _aiMentorMessages.value + MentorMessage(
                "AI",
                "Incredible! 🏆 You entered the **$challengeTitle** with submission '$submissionUrl'.\n• Earned **+220 Hackathon XP**!\n• Raised **Employability Score** to **${updated.employabilityScore}/1000**!\n• Corporate judges will score your entry shortly."
            )
            onComplete()
        }
    }

    // --- Helper Gamification Level Calculation ---
    private fun evaluateLevelForXp(xpPoints: Int): Int {
        return when {
            xpPoints >= 1000 -> 8 // Legend
            xpPoints >= 800 -> 7 // Master
            xpPoints >= 650 -> 6 // Elite
            xpPoints >= 500 -> 5 // Expert
            xpPoints >= 380 -> 4 // Specialist
            xpPoints >= 260 -> 3 // Builder
            xpPoints >= 150 -> 2 // Explorer
            else -> 1 // Rookie
        }
    }

    private suspend fun gainXpAndCheckLevel(xpGain: Int) {
        val current = _currentUser.value ?: return
        val newXp = current.xp + xpGain
        val newLevel = evaluateLevelForXp(newXp)
        val updated = current.copy(
            xp = newXp,
            level = newLevel,
            employabilityScore = (current.employabilityScore + (xpGain / 4)).coerceAtMost(1000)
        )
        repository.insertUser(updated)
        _currentUser.value = updated
    }

    private suspend fun awardAchievement(title: String, description: String, icon: String) {
        val user = _currentUser.value ?: return
        val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date())
        repository.insertAchievement(
            AchievementEntity(
                studentEmail = user.email,
                title = title,
                description = description,
                icon = icon,
                grantedDate = dateStr
            )
        )
    }
}

class SbxViewModelFactory(private val repository: SbxRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SbxViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SbxViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
