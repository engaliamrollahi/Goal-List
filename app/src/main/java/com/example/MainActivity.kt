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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Help
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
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
import com.example.model.Goal
import com.example.model.UserPreferences
import com.example.ui.GoalsViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOut
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AiCoachDialog
import com.example.ui.screens.GoalEditorDialog
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.GuideScreen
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

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        key(user.uid) {
            AuthenticatedGoalsShell(
                currentUserId = user.uid,
                userDisplayName = user.displayName,
                userEmail = user.email,
                settingsRepo = settingsRepo
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedGoalsShell(
    currentUserId: String,
    userDisplayName: String?,
    userEmail: String?,
    settingsRepo: SettingsRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: GoalsViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                GoalsViewModel(
                    repository = GoalsRepository(db),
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

    var selectedTab by rememberSaveable { mutableStateOf(AppTab.GOALS) }
    var showEditorDialog by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<Goal?>(null) }
    var showAiCoachDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = selectedTab != AppTab.GOALS) {
        selectedTab = AppTab.GOALS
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
                                AppTab.GUIDE -> stringResource(R.string.nav_guide)
                                AppTab.SETTINGS -> stringResource(R.string.nav_settings)
                                AppTab.ABOUT -> stringResource(R.string.nav_about)
                            },
                            style = MaterialTheme.typography.headlineMedium
                        )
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
                                onClick = { selectedTab = tab },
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
                                onClick = { selectedTab = tab },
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

                        AppTab.GUIDE -> GuideScreen()

                        AppTab.SETTINGS -> SettingsScreen(
                            preferences = preferences,
                            userDisplayName = userDisplayName,
                            userEmail = userEmail,
                            onThemeModeChange = viewModel::updateThemeMode,
                            onShowCompletedChange = viewModel::updateShowCompletedGoals,
                            onShowBannerChange = viewModel::updateShowMotivationalBanner,
                            onSortOrderChange = viewModel::updateSortOrder,
                            onSignOutClick = {
                                signOut(
                                    credentialManager = credentialManager,
                                    scope = scope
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
