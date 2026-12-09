package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Help
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AiGoalRepository
import com.example.data.GoalsRepository
import com.example.data.SettingsRepository
import com.example.data.configureAppCheck
import com.example.data.local.LocalGoalsDatabase
import com.example.model.Goal
import com.example.model.UserPreferences
import com.example.ui.GoalsViewModel
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.auth.signOut
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AiCoachDialog
import com.example.ui.screens.GoalEditorDialog
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.GoalsListTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class AppTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    GOALS(R.string.nav_goals, Icons.Rounded.Flag, Icons.Outlined.Flag, "tab_goals"),
    PROFILE(R.string.nav_profile, Icons.Rounded.Person, Icons.Outlined.Person, "tab_profile"),
    GUIDE(R.string.nav_guide, Icons.Rounded.Help, Icons.Outlined.HelpOutline, "tab_guide"),
    SETTINGS(R.string.nav_settings, Icons.Rounded.Settings, Icons.Outlined.Settings, "tab_settings"),
    ABOUT(R.string.nav_about, Icons.Rounded.Info, Icons.Outlined.Info, "tab_about")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure Firebase App Check with launch intent before any UI or ViewModels
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val settingsRepo = remember(context) { SettingsRepository(context) }
            val preferences by settingsRepo.preferencesFlow.collectAsStateWithLifecycle(
                initialValue = UserPreferences()
            )
            GoalsListTheme(themeMode = preferences.themeMode) {
                AppContent(settingsRepo = settingsRepo)
            }
        }
    }
}

@Composable
private fun AppContent(settingsRepo: SettingsRepository) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    // Attempt silent auto-sign-in in background without blocking the main Goals screen
    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            onUnauthenticated = {},
            scope = scope
        )
    }

    val uid = currentUser?.uid.orEmpty()
    var selectedTab by rememberSaveable { mutableStateOf(AppTab.GOALS) }

    key(uid) {
        MainGoalsShell(
            currentUserId = uid,
            userDisplayName = currentUser?.displayName,
            userEmail = currentUser?.email,
            selectedTab = selectedTab,
            onSelectTab = { selectedTab = it },
            onAuthChanged = { currentUser = Firebase.auth.currentUser },
            settingsRepo = settingsRepo
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainGoalsShell(
    currentUserId: String,
    userDisplayName: String?,
    userEmail: String?,
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    onAuthChanged: () -> Unit,
    settingsRepo: SettingsRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: GoalsViewModel = viewModel(
        key = currentUserId.ifBlank { "guest" },
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                val localDao = LocalGoalsDatabase.getInstance(app).localGoalDao()
                GoalsViewModel(
                    repository = GoalsRepository(db = db, localDao = localDao),
                    settingsRepository = settingsRepo,
                    aiRepository = AiGoalRepository(),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val allGoalsState by viewModel.allGoalsState.collectAsStateWithLifecycle()
    val filteredGoalsState by viewModel.filteredGoalsState.collectAsStateWithLifecycle()
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val aiPlanState by viewModel.aiPlanState.collectAsStateWithLifecycle()
    val coachMessages by viewModel.coachMessages.collectAsStateWithLifecycle()
    val coachStreamState by viewModel.coachStreamState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    var showEditorDialog by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<Goal?>(null) }
    var showAiCoachDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = selectedTab != AppTab.GOALS) {
        onSelectTab(AppTab.GOALS)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = when (selectedTab) {
                                AppTab.GOALS -> stringResource(R.string.app_name)
                                AppTab.PROFILE -> stringResource(R.string.nav_profile)
                                AppTab.GUIDE -> stringResource(R.string.nav_guide)
                                AppTab.SETTINGS -> stringResource(R.string.nav_settings)
                                AppTab.ABOUT -> stringResource(R.string.nav_about)
                            },
                            style = MaterialTheme.typography.headlineMedium
                        )
                    },
                    actions = {
                        IconButton(
                            onClick = { onSelectTab(AppTab.PROFILE) },
                            modifier = Modifier.testTag("topbar_profile_button")
                        ) {
                            if (viewModel.isCloudSignedIn) {
                                Surface(
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    shape = CircleShape,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = (userDisplayName?.firstOrNull() ?: 'ک').toString(),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                    }
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = stringResource(R.string.cd_open_profile),
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { onSelectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (selectedTab == AppTab.GOALS) {
                    ExtendedFloatingActionButton(
                        onClick = {
                            editingGoal = null
                            viewModel.resetAiPlanState()
                            showEditorDialog = true
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.cd_add_goal)
                            )
                        },
                        text = { Text(stringResource(R.string.goals_add_fab)) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("add_goal_fab")
                    )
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
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { onSelectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (selectedTab) {
                        AppTab.GOALS -> GoalsScreen(
                            allGoalsState = allGoalsState,
                            filteredGoalsState = filteredGoalsState,
                            filterState = filterState,
                            showMotivationalBanner = preferences.showMotivationalBanner,
                            onSearchChange = viewModel::updateSearchQuery,
                            onSelectCategory = viewModel::selectCategory,
                            onSelectStatus = viewModel::selectStatusFilter,
                            onOpenAiCoach = { showAiCoachDialog = true },
                            onAddGoalClick = {
                                editingGoal = null
                                viewModel.resetAiPlanState()
                                showEditorDialog = true
                            },
                            onEditGoalClick = { goal ->
                                editingGoal = goal
                                viewModel.resetAiPlanState()
                                showEditorDialog = true
                            },
                            onToggleGoalComplete = viewModel::toggleGoalCompletion,
                            onToggleMilestone = viewModel::toggleMilestone,
                            onDeleteGoal = viewModel::deleteGoal
                        )

                        AppTab.PROFILE -> ProfileScreen(
                            isSignedIn = viewModel.isCloudSignedIn,
                            userDisplayName = userDisplayName,
                            userEmail = userEmail,
                            allGoalsState = allGoalsState,
                            onAuthSuccess = onAuthChanged,
                            onSignOutClick = {
                                signOut(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onSignOutComplete = onAuthChanged
                                )
                            },
                            onOpenGoalsClick = { onSelectTab(AppTab.GOALS) },
                            onOpenSettingsClick = { onSelectTab(AppTab.SETTINGS) }
                        )

                        AppTab.GUIDE -> GuideScreen()

                        AppTab.SETTINGS -> SettingsScreen(
                            preferences = preferences,
                            isSignedIn = viewModel.isCloudSignedIn,
                            userDisplayName = userDisplayName,
                            userEmail = userEmail,
                            onThemeModeChange = viewModel::updateThemeMode,
                            onShowCompletedChange = viewModel::updateShowCompletedGoals,
                            onShowBannerChange = viewModel::updateShowMotivationalBanner,
                            onSortOrderChange = viewModel::updateSortOrder,
                            onOpenProfileClick = { onSelectTab(AppTab.PROFILE) },
                            onSignOutClick = {
                                signOut(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onSignOutComplete = onAuthChanged
                                )
                            }
                        )

                        AppTab.ABOUT -> AboutScreen()
                    }
                }
            }
        }

        if (showEditorDialog) {
            GoalEditorDialog(
                editingGoal = editingGoal,
                isSaving = isSaving,
                aiPlanState = aiPlanState,
                onGenerateAiPlan = viewModel::generateMilestonePlan,
                onConsumeAiPlan = viewModel::resetAiPlanState,
                onDismiss = {
                    viewModel.resetAiPlanState()
                    showEditorDialog = false
                },
                onSave = { title, desc, category, priority, progress, targetDate, milestones ->
                    viewModel.saveGoal(
                        editingGoal = editingGoal,
                        title = title,
                        description = desc,
                        category = category,
                        priority = priority,
                        progress = progress,
                        targetDateLabel = targetDate,
                        milestones = milestones,
                        onSuccess = {
                            viewModel.resetAiPlanState()
                            showEditorDialog = false
                        }
                    )
                },
                onDelete = editingGoal?.let { goalToDelete ->
                    {
                        viewModel.deleteGoal(goalToDelete)
                        viewModel.resetAiPlanState()
                        showEditorDialog = false
                    }
                }
            )
        }

        if (showAiCoachDialog) {
            AiCoachDialog(
                messages = coachMessages,
                streamState = coachStreamState,
                onSendMessage = viewModel::sendCoachMessage,
                onAnalyzeGoalsClick = viewModel::analyzeAllGoals,
                onClearChat = viewModel::clearCoachChat,
                onDismiss = { showAiCoachDialog = false }
            )
        }
    }
}
