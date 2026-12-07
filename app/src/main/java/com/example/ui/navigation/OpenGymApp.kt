package com.example.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.core.auth.AuthScreen
import com.example.core.auth.PendingRegistration
import com.example.core.auth.RoleOnboardingScreen
import com.example.core.auth.attemptAutoSignIn
import com.example.core.auth.authStateFlow
import com.example.core.auth.signOut
import com.example.core.data.NetworkMonitor
import com.example.core.data.OfflineToCloudSyncer
import com.example.core.data.OpenGymPlanAndNutritionRepository
import com.example.core.data.OpenGymRepository
import com.example.core.data.SqliteBarzinDataSource
import com.example.core.data.local.BarzinLocalDatabase
import com.example.core.data.local.OfflineAccountAuthRepository
import com.example.core.data.local.OfflineSessionStore
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.LanguageMenuButton
import com.example.core.i18n.LanguagePreferences
import com.example.core.i18n.LocalAppStrings
import com.example.core.i18n.LocalExtendedStrings
import com.example.core.i18n.extendedStringsFor
import com.example.core.i18n.stringsFor
import com.example.core.model.PrimaryGoal
import com.example.core.model.UserPersonalizationProfile
import com.example.core.model.UserProfile
import com.example.core.model.UserRole
import com.example.feature.dashboard.DashboardScreen
import com.example.feature.dashboard.MainViewModel
import com.example.feature.dashboard.UiState
import com.example.feature.gym.GymHubScreen
import com.example.feature.nutrition.NutritionScreen
import com.example.feature.personalization.PersonalizationEditorDialog
import com.example.feature.progress.ProgressScreen
import com.example.feature.workouts.WorkoutsScreen
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSync
import com.example.ui.theme.OpenGymTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

const val ROUTE_HOME = "home"
const val ROUTE_WORKOUTS = "workouts"
const val ROUTE_NUTRITION = "nutrition"
const val ROUTE_GYM = "gym"
const val ROUTE_PROGRESS = "progress"

private enum class MainTab(
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME(ROUTE_HOME, Icons.Filled.Home, Icons.Outlined.Home),
    WORKOUTS(ROUTE_WORKOUTS, Icons.Filled.FitnessCenter, Icons.Outlined.FitnessCenter),
    NUTRITION(ROUTE_NUTRITION, Icons.Filled.Restaurant, Icons.Outlined.Restaurant),
    GYM(ROUTE_GYM, Icons.Filled.Storefront, Icons.Outlined.Storefront),
    PROGRESS(ROUTE_PROGRESS, Icons.Filled.Insights, Icons.Outlined.Insights)
}

@Composable
fun OpenGymRoot(auth: FirebaseAuth = Firebase.auth) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val languagePrefs = remember { LanguagePreferences(context.applicationContext) }
    val localDb = remember { BarzinLocalDatabase.getInstance(context.applicationContext) }
    val offlineSessionStore = remember { OfflineSessionStore(context.applicationContext) }
    val offlineAuthRepo = remember(localDb, offlineSessionStore) {
        OfflineAccountAuthRepository(localDb, offlineSessionStore)
    }
    val selectedLanguage by languagePrefs.preferredLanguage.collectAsStateWithLifecycle(initialValue = AppLanguage.ENGLISH)
    val activeOfflineUid by offlineAuthRepo.activeOfflineUid.collectAsStateWithLifecycle(initialValue = null)
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {},
            onUnauthenticated = {},
            scope = scope
        )
    }

    val layoutDirection = if (selectedLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val localizedStrings = remember(selectedLanguage) { stringsFor(selectedLanguage) }
    val localizedExtended = remember(selectedLanguage) { extendedStringsFor(selectedLanguage) }

    var pendingRegistration by remember { mutableStateOf<PendingRegistration?>(null) }

    OpenGymTheme(
        darkTheme = true,
        isRtlScript = selectedLanguage.isRtl
    ) {
        CompositionLocalProvider(
            LocalAppStrings provides localizedStrings,
            LocalExtendedStrings provides localizedExtended,
            LocalLayoutDirection provides layoutDirection
        ) {
            val user = currentUser
            when {
                user != null -> {
                    key("cloud_${user.uid}") {
                        AuthenticatedShell(
                            currentUserId = user.uid,
                            initialDisplayName = user.displayName ?: "Barzin Athlete",
                            pendingRegistration = pendingRegistration,
                            onClearPendingRegistration = { pendingRegistration = null },
                            selectedLanguage = selectedLanguage,
                            onLanguageSelected = { lang -> scope.launch { languagePrefs.setLanguage(lang) } },
                            isLocalOfflineMode = false,
                            localDb = localDb,
                            onSignOut = {
                                pendingRegistration = null
                                scope.launch { offlineAuthRepo.signOutOfflineAccount() }
                                signOut(credentialManager = credentialManager, scope = scope)
                            }
                        )
                    }
                }

                activeOfflineUid != null -> {
                    val offlineUid = activeOfflineUid!!
                    key("sqlite_$offlineUid") {
                        AuthenticatedShell(
                            currentUserId = offlineUid,
                            initialDisplayName = "Barzin Athlete",
                            pendingRegistration = null,
                            onClearPendingRegistration = {},
                            selectedLanguage = selectedLanguage,
                            onLanguageSelected = { lang -> scope.launch { languagePrefs.setLanguage(lang) } },
                            isLocalOfflineMode = true,
                            localDb = localDb,
                            onSignOut = {
                                pendingRegistration = null
                                scope.launch { offlineAuthRepo.signOutOfflineAccount() }
                            }
                        )
                    }
                }

                else -> {
                    AuthScreen(
                        currentLanguage = selectedLanguage,
                        onLanguageSelected = { lang -> scope.launch { languagePrefs.setLanguage(lang) } },
                        onPrepareRegistration = { draft -> pendingRegistration = draft },
                        onAuthSuccess = {},
                        onOfflineSignIn = { username, password ->
                            offlineAuthRepo.signInOfflineAccount(username, password).map { Unit }
                        },
                        onOfflineRegister = { req ->
                            offlineAuthRepo.createOfflineAccount(
                                username = req.username,
                                password = req.password,
                                displayName = req.displayName,
                                role = req.role,
                                preferredLanguage = selectedLanguage.code,
                                gymName = req.gymName,
                                specialty = req.specialty,
                                coachCodeInput = req.coachCode
                            ).map { Unit }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedShell(
    currentUserId: String,
    initialDisplayName: String,
    pendingRegistration: PendingRegistration?,
    onClearPendingRegistration: () -> Unit,
    selectedLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    isLocalOfflineMode: Boolean,
    localDb: BarzinLocalDatabase,
    onSignOut: () -> Unit
) {
    val s = LocalAppStrings.current
    val ext = LocalExtendedStrings.current
    val viewModel: MainViewModel = viewModel(
        key = if (isLocalOfflineMode) "sqlite_$currentUserId" else "cloud_$currentUserId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                if (isLocalOfflineMode) {
                    val sqliteRepo = SqliteBarzinDataSource(localDb, currentUserId)
                    MainViewModel(
                        repository = sqliteRepo,
                        networkMonitor = NetworkMonitor(app),
                        currentUserId = currentUserId,
                        planRepository = sqliteRepo,
                        isLocalOfflineMode = true
                    )
                } else {
                    val databaseId = app.getString(R.string.firestore_database_id)
                    val db = FirebaseFirestore.getInstance(databaseId)
                    MainViewModel(
                        repository = OpenGymRepository(db),
                        networkMonitor = NetworkMonitor(app),
                        currentUserId = currentUserId,
                        planRepository = OpenGymPlanAndNutritionRepository(db),
                        isLocalOfflineMode = false
                    )
                }
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val studentsState by viewModel.studentsState.collectAsStateWithLifecycle()
    val routinesState by viewModel.routinesState.collectAsStateWithLifecycle()
    val logsState by viewModel.workoutLogsState.collectAsStateWithLifecycle()
    val metricsState by viewModel.progressMetricsState.collectAsStateWithLifecycle()
    val gymSessionsState by viewModel.gymSessionsState.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val activeDraft by viewModel.activeDraft.collectAsStateWithLifecycle()
    val selectedStudentId by viewModel.selectedStudentId.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val errorBanner by viewModel.errorBanner.collectAsStateWithLifecycle()

    val context = LocalContext.current
    LaunchedEffect(isLocalOfflineMode, isOnline, profileState) {
        val state = profileState
        if (!isLocalOfflineMode && isOnline && state is UiState.Success && state.data != null) {
            val databaseId = context.getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(databaseId)
            OfflineToCloudSyncer.syncPendingFromSqliteIfNeeded(
                db = localDb,
                cloudCore = OpenGymRepository(db),
                cloudPlan = OpenGymPlanAndNutritionRepository(db),
                targetUid = currentUserId
            )
        }
    }

    LaunchedEffect(selectedLanguage) {
        viewModel.syncLanguagePreference(selectedLanguage.code)
    }

    LaunchedEffect(profileState, pendingRegistration) {
        val state = profileState
        if (state is UiState.Success && pendingRegistration != null) {
            if (state.data == null) {
                viewModel.registerProfile(
                    displayName = pendingRegistration.displayName,
                    role = pendingRegistration.role,
                    languageCode = selectedLanguage.code,
                    gymName = pendingRegistration.gymName,
                    specialty = pendingRegistration.specialty,
                    coachCode = pendingRegistration.coachCode
                )
            }
            onClearPendingRegistration()
        }
    }

    when (val pState = profileState) {
        UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = s.loadingText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = pState.message,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }

        is UiState.Success -> {
            val profile = pState.data
            if (profile == null) {
                var onboardingGoal by remember { mutableStateOf(PrimaryGoal.GENERAL_FITNESS) }
                RoleOnboardingScreen(
                    initialName = initialDisplayName,
                    currentLanguage = selectedLanguage,
                    onLanguageSelected = onLanguageSelected,
                    isSubmitting = isBusy,
                    errorMessage = errorBanner,
                    onSubmit = { name, role, gym, spec, code ->
                        viewModel.registerProfile(name, role, selectedLanguage.code, gym, spec, code)
                        viewModel.planAndNutrition.savePersonalizationAndRegeneratePlan(
                            UserPersonalizationProfile(
                                userId = currentUserId,
                                primaryGoal = onboardingGoal.name
                            )
                        )
                    },
                    onSignOut = onSignOut,
                    onGoalSelected = { onboardingGoal = it }
                )
            } else {
                MainWorkspaceScaffold(
                    profile = profile,
                    students = (studentsState as? UiState.Success)?.data ?: emptyList(),
                    routines = (routinesState as? UiState.Success)?.data ?: emptyList(),
                    logs = (logsState as? UiState.Success)?.data ?: emptyList(),
                    metrics = (metricsState as? UiState.Success)?.data ?: emptyList(),
                    gymSessions = (gymSessionsState as? UiState.Success)?.data ?: emptyList(),
                    isOnline = isOnline,
                    selectedLanguage = selectedLanguage,
                    selectedStudentId = selectedStudentId,
                    activeDraft = activeDraft,
                    feedbackMessage = feedbackMessage,
                    errorBanner = errorBanner,
                    onClearFeedback = viewModel::clearFeedback,
                    onLanguageSelected = onLanguageSelected,
                    onSignOut = onSignOut,
                    viewModel = viewModel
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainWorkspaceScaffold(
    profile: UserProfile,
    students: List<UserProfile>,
    routines: List<com.example.core.model.WorkoutRoutine>,
    logs: List<com.example.core.model.WorkoutSessionLog>,
    metrics: List<com.example.core.model.ProgressMetric>,
    gymSessions: List<com.example.core.model.GymSession>,
    isOnline: Boolean,
    selectedLanguage: AppLanguage,
    selectedStudentId: String?,
    activeDraft: com.example.core.model.ActiveWorkoutDraft?,
    feedbackMessage: String?,
    errorBanner: String?,
    onClearFeedback: () -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    onSignOut: () -> Unit,
    viewModel: MainViewModel
) {
    val s = LocalAppStrings.current
    val ext = LocalExtendedStrings.current
    var currentTab by rememberSaveable { mutableStateOf(MainTab.HOME) }
    var openRoutineCreateDialog by remember { mutableStateOf(false) }
    var openPersonalizationDialog by remember { mutableStateOf(false) }
    var assignTargetStudentId by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    val planHolder = viewModel.planAndNutrition
    val personalization by planHolder.effectivePersonalization.collectAsStateWithLifecycle()
    val weeklyPlanState by planHolder.weeklyPlanState.collectAsStateWithLifecycle()
    val nutritionConfig by planHolder.effectiveNutritionConfig.collectAsStateWithLifecycle()
    val maintenance by planHolder.maintenanceEstimate.collectAsStateWithLifecycle()
    val calorieTarget by planHolder.calorieTargetSummary.collectAsStateWithLifecycle()
    val patternTarget by planHolder.patternDailyTarget.collectAsStateWithLifecycle()
    val dailyAggregate by planHolder.dailyNutrientAggregate.collectAsStateWithLifecycle()
    val dailyMeals by planHolder.dailyMealLogs.collectAsStateWithLifecycle()
    val customFoodsState by planHolder.customFoodsState.collectAsStateWithLifecycle()
    val selectedDateKey by planHolder.selectedDateKey.collectAsStateWithLifecycle()
    val isTodayTrainingDay by planHolder.isTodayTrainingDay.collectAsStateWithLifecycle()
    val ruleSet by planHolder.ruleSet.collectAsStateWithLifecycle()
    val influenceFactors by planHolder.planInfluenceFactors.collectAsStateWithLifecycle()
    val assessmentComparisons by planHolder.assessmentComparisons.collectAsStateWithLifecycle()

    LaunchedEffect(feedbackMessage, errorBanner) {
        val msg = errorBanner ?: feedbackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            onClearFeedback()
        }
    }

    if (currentTab != MainTab.HOME) {
        BackHandler { currentTab = MainTab.HOME }
    }

    fun tabLabel(tab: MainTab): String = when (tab) {
        MainTab.HOME -> s.navHome
        MainTab.WORKOUTS -> s.navWorkouts
        MainTab.NUTRITION -> ext.navNutrition
        MainTab.GYM -> s.navGym
        MainTab.PROGRESS -> s.navProgress
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = s.appName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Surface(
                                color = if (profile.userRole == UserRole.COACH) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.secondaryContainer
                                },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (profile.userRole == UserRole.COACH) s.coachBadge else s.studentBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (profile.userRole == UserRole.COACH) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.secondary
                                    },
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    },
                    actions = {
                        // Live Cloud Sync / Offline status pill
                        Surface(
                            color = if (isOnline) EmeraldContainer else AmberContainer,
                            shape = CircleShape,
                            modifier = Modifier.padding(end = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isOnline) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                                    contentDescription = if (isOnline) s.statusSynced else s.statusOffline,
                                    tint = if (isOnline) EmeraldSync else AmberGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isOnline) s.statusSynced else if (viewModel.isLocalOfflineMode) ext.localOfflineBadge else s.statusOffline,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isOnline) EmeraldSync else AmberGold,
                                    maxLines = 1
                                )
                            }
                        }

                        // Collapsible Language Switcher Menu
                        LanguageMenuButton(
                            selected = selectedLanguage,
                            onSelect = onLanguageSelected,
                            compactIconOnly = true,
                            buttonTestTag = "top_bar_language_button"
                        )

                        IconButton(
                            onClick = onSignOut,
                            modifier = Modifier.testTag("top_bar_sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = s.signOut,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tabLabel(tab)
                                    )
                                },
                                label = {
                                    Text(
                                        text = tabLabel(tab),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("nav_tab_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tabLabel(tab)
                                    )
                                },
                                label = { Text(tabLabel(tab), maxLines = 1) },
                                modifier = Modifier.testTag("rail_tab_${tab.route}")
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (!isOnline) {
                        Surface(
                            color = AmberContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, AmberGold.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = if (viewModel.isLocalOfflineMode) ext.connectGoogleHint else s.offlineSavedBanner,
                                style = MaterialTheme.typography.labelMedium,
                                color = AmberGold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp)
                    ) {
                        when (currentTab) {
                            MainTab.HOME -> DashboardScreen(
                                profile = profile,
                                students = students,
                                routines = routines,
                                logs = logs,
                                selectedStudentId = selectedStudentId,
                                onSelectStudent = viewModel::selectStudentFilter,
                                onLinkCoach = viewModel::linkToCoach,
                                onUnlinkCoach = viewModel::unlinkCoach,
                                onStartRoutine = { routine ->
                                    viewModel.startWorkoutFromRoutine(routine)
                                    currentTab = MainTab.WORKOUTS
                                },
                                onStartFreeWorkout = {
                                    viewModel.startFreeWorkout()
                                    currentTab = MainTab.WORKOUTS
                                },
                                onOpenAssignRoutine = { stId ->
                                    assignTargetStudentId = stId
                                    openRoutineCreateDialog = true
                                    currentTab = MainTab.WORKOUTS
                                },
                                personalization = personalization,
                                planInfluenceFactors = influenceFactors,
                                selectedLanguage = selectedLanguage,
                                onOpenEditPersonalization = { openPersonalizationDialog = true },
                                calorieTargetKcal = calorieTarget.targetKcal,
                                dailyIntakeKcal = dailyAggregate.totals.energyKcal
                            )

                            MainTab.WORKOUTS -> WorkoutsScreen(
                                profile = profile,
                                students = students,
                                routines = routines,
                                activeDraft = activeDraft,
                                showCreateDialogExternal = openRoutineCreateDialog,
                                initialAssignStudentId = assignTargetStudentId,
                                onDismissCreateDialogExternal = {
                                    openRoutineCreateDialog = false
                                    assignTargetStudentId = null
                                },
                                onCreateRoutine = viewModel::createRoutine,
                                onDeleteRoutine = viewModel::deleteRoutine,
                                onStartRoutine = viewModel::startWorkoutFromRoutine,
                                onStartFreeWorkout = { viewModel.startFreeWorkout() },
                                onUpdateSet = viewModel::updateActiveSet,
                                onAddSet = viewModel::addSetToActiveDraft,
                                onCompleteWorkout = viewModel::completeActiveWorkout,
                                onDiscardWorkout = viewModel::discardActiveDraft,
                                personalization = personalization,
                                weeklyPlan = (weeklyPlanState as? UiState.Success)?.data,
                                selectedLanguage = selectedLanguage,
                                onEditPersonalization = { openPersonalizationDialog = true },
                                onRegeneratePlan = planHolder::regenerateWeeklyPlan,
                                onTogglePlanDayComplete = planHolder::togglePlanDayCompletion,
                                onStartPlanDayWorkout = viewModel::startWorkoutFromPlanDay,
                                onSwapPlanExercise = planHolder::swapPlanExercise
                            )

                            MainTab.NUTRITION -> NutritionScreen(
                                selectedDateKey = selectedDateKey,
                                config = nutritionConfig,
                                maintenance = maintenance,
                                targetSummary = calorieTarget,
                                patternTarget = patternTarget,
                                isTodayTrainingDay = isTodayTrainingDay,
                                dailyAggregate = dailyAggregate,
                                dailyMeals = dailyMeals,
                                customFoods = (customFoodsState as? UiState.Success)?.data ?: emptyList(),
                                ruleSet = ruleSet,
                                selectedLanguage = selectedLanguage,
                                onEditBodyInputs = { openPersonalizationDialog = true },
                                onSaveConfig = planHolder::saveNutritionConfig,
                                onLogFood = planHolder::logFoodMeal,
                                onLogRecipe = planHolder::logRecipeMeal,
                                onUpdatePortion = planHolder::updateMealLogPortion,
                                onDeleteMeal = planHolder::deleteMealLog,
                                onCreateCustomFood = planHolder::createCustomFood,
                                onToggleDevFixtureMode = planHolder::toggleDevFixtureRulePreview
                            )

                            MainTab.GYM -> GymHubScreen(
                                profile = profile,
                                sessions = gymSessions,
                                onCreateSession = viewModel::createGymSession,
                                onToggleBook = viewModel::toggleGymSessionBooking,
                                onUpdateStatus = viewModel::updateGymSessionStatus
                            )

                            MainTab.PROGRESS -> ProgressScreen(
                                profile = profile,
                                students = students,
                                metrics = metrics,
                                selectedStudentId = selectedStudentId,
                                onSelectStudent = viewModel::selectStudentFilter,
                                onLogMetric = viewModel::logProgressMetric,
                                onExportJson = viewModel::exportDataJson,
                                onImportJson = viewModel::importRoutinesJson,
                                assessmentComparisons = assessmentComparisons,
                                ruleSet = ruleSet,
                                selectedLanguage = selectedLanguage,
                                onRecordAssessment = planHolder::recordAssessment
                            )
                        }
                    }
                }
            }
        }
    }

    if (openPersonalizationDialog) {
        PersonalizationEditorDialog(
            initial = personalization,
            selectedLanguage = selectedLanguage,
            previewDiff = planHolder::previewProposedDiff,
            onDismiss = { openPersonalizationDialog = false },
            onConfirmApply = { updated ->
                planHolder.savePersonalizationAndRegeneratePlan(updated)
            }
        )
    }
}
