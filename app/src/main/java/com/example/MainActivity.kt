package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.AutoGraph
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
import androidx.compose.material3.NavigationBarItemDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.audio.SoundEffectsEngine
import com.example.audio.SoundEvent
import com.example.audio.VoiceCoachTtsManager
import com.example.data.AiGoalRepository
import com.example.data.GoalsRepository
import com.example.data.SettingsRepository
import com.example.data.configureAppCheck
import com.example.data.local.LocalGoalsDatabase
import com.example.model.AnimationLevel
import com.example.model.AppLanguageTone
import com.example.model.FullUserPreferences
import com.example.model.Goal
import com.example.ui.GoalsViewModel
import com.example.ui.UiState
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.auth.signOut
import com.example.ui.components.CelebrationConfettiOverlay
import com.example.ui.components.CoffeeEnergyDialog
import com.example.ui.components.DailyCoinPacksDialog
import com.example.ui.components.HeartShopDialog
import com.example.ui.components.SceneryWeatherBackground
import com.example.ui.components.StatsDashboardScreen
import com.example.ui.components.TopHudBar
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AiCoachDialog
import com.example.ui.screens.GoalEditorDialog
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TemplatesScreen
import com.example.ui.theme.GoalsListTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private enum class AppTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val activeColor: Color,
    val testTag: String
) {
    GOALS(R.string.nav_goals, Icons.Rounded.Flag, Icons.Outlined.Flag, Color(0xFFF59E0B), "tab_goals"),
    TEMPLATES(R.string.nav_templates, Icons.Rounded.AutoFixHigh, Icons.Outlined.AutoFixHigh, Color(0xFF10B981), "tab_templates"),
    PROFILE(R.string.nav_profile, Icons.Rounded.Person, Icons.Outlined.Person, Color(0xFFFB7185), "tab_profile"),
    GUIDE(R.string.nav_guide, Icons.Rounded.Help, Icons.Outlined.HelpOutline, Color(0xFF38BDF8), "tab_guide"),
    SETTINGS(R.string.nav_settings, Icons.Rounded.Settings, Icons.Outlined.Settings, Color(0xFFA78BFA), "tab_settings"),
    ABOUT(R.string.nav_about, Icons.Rounded.Info, Icons.Outlined.Info, Color(0xFF60A5FA), "tab_about")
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
            val preferences by settingsRepo.fullPreferencesFlow.collectAsStateWithLifecycle(
                initialValue = FullUserPreferences()
            )
            GoalsListTheme(preferences = preferences) {
                AppContent(settingsRepo = settingsRepo, preferences = preferences)
            }
        }
    }
}

@Composable
private fun AppContent(
    settingsRepo: SettingsRepository,
    preferences: FullUserPreferences
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            onUnauthenticated = {},
            scope = scope
        )
    }

    LaunchedEffect(
        preferences.musicEnabled,
        preferences.musicVolume,
        preferences.musicGenre,
        preferences.musicTrackIndex
    ) {
        SoundEffectsEngine.syncAmbientMusic(
            scope = scope,
            enabled = preferences.musicEnabled,
            volume = preferences.musicVolume,
            genre = preferences.musicGenre,
            trackIndex = preferences.musicTrackIndex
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
    val ttsManager = remember(context) { VoiceCoachTtsManager(context) }

    DisposableEffect(Unit) {
        onDispose { ttsManager.shutdown() }
    }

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
    val economy by viewModel.economyState.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val aiPlanState by viewModel.aiPlanState.collectAsStateWithLifecycle()
    val coachMessages by viewModel.coachMessages.collectAsStateWithLifecycle()
    val coachStreamState by viewModel.coachStreamState.collectAsStateWithLifecycle()
    val showCelebration by viewModel.celebrationEvent.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    var showEditorDialog by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<Goal?>(null) }
    var showAiCoachDialog by remember { mutableStateOf(false) }
    var showStatsDashboard by remember { mutableStateOf(false) }
    var showDailyCoinsDialog by remember { mutableStateOf(false) }
    var showHeartShopDialog by remember { mutableStateOf(false) }
    var showCoffeeDialog by remember { mutableStateOf(false) }

    val shareAppAction: () -> Unit = {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_SUBJECT,
                context.getString(R.string.app_name)
            )
            putExtra(
                Intent.EXTRA_TEXT,
                "اپلیکیشن «${context.getString(R.string.app_name)}» (نسخه ${BuildConfig.VERSION_NAME}) — برنامه‌ریز هوشمند اهداف با کادرهای سه‌بعدی و هوش مصنوعی Gemini:\nhttps://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}"
            )
        }
        context.startActivity(Intent.createChooser(shareIntent, "اشتراک‌گذاری برنامه لیست اهداف"))
    }

    BackHandler(enabled = showStatsDashboard || selectedTab != AppTab.GOALS) {
        if (showStatsDashboard) {
            showStatsDashboard = false
        } else {
            onSelectTab(AppTab.GOALS)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        SceneryWeatherBackground(modifier = Modifier.fillMaxSize())

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                Column {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = when (selectedTab) {
                                    AppTab.GOALS -> if (preferences.languageTone == AppLanguageTone.ENGLISH) "Goals List" else stringResource(R.string.app_name)
                                    AppTab.TEMPLATES -> stringResource(R.string.nav_templates)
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
                                onClick = {
                                    viewModel.playSfx(SoundEvent.CLICK)
                                    showStatsDashboard = !showStatsDashboard
                                },
                                modifier = Modifier.testTag("topbar_stats_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoGraph,
                                    contentDescription = "داشبورد آمار و نمودارها",
                                    tint = if (showStatsDashboard) Color(0xFFFBBF24) else MaterialTheme.colorScheme.onBackground
                                )
                            }
                            IconButton(
                                onClick = {
                                    viewModel.playSfx(SoundEvent.CLICK)
                                    showStatsDashboard = false
                                    onSelectTab(AppTab.PROFILE)
                                },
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
                            containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
                            titleContentColor = MaterialTheme.colorScheme.onBackground
                        )
                    )

                    TopHudBar(
                        economy = economy,
                        onCoinsClick = {
                            viewModel.playSfx(SoundEvent.CLICK)
                            showDailyCoinsDialog = true
                        },
                        onHeartsClick = {
                            viewModel.playSfx(SoundEvent.CLICK)
                            showHeartShopDialog = true
                        },
                        onCoffeeClick = {
                            viewModel.playSfx(SoundEvent.CLICK)
                            showCoffeeDialog = true
                        },
                        onXpClick = {
                            viewModel.playSfx(SoundEvent.CLICK)
                            onSelectTab(AppTab.PROFILE)
                        }
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = Color(0xFF0F172A).copy(alpha = 0.94f)
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected && !showStatsDashboard,
                                onClick = {
                                    viewModel.playSfx(SoundEvent.CLICK)
                                    showStatsDashboard = false
                                    onSelectTab(tab)
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                        tint = if (selected) tab.activeColor else Color(0xFF94A3B8)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Clip,
                                        color = if (selected) tab.activeColor else Color(0xFFCBD5E1)
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = tab.activeColor.copy(alpha = 0.22f)
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (selectedTab == AppTab.GOALS && !showStatsDashboard) {
                    ExtendedFloatingActionButton(
                        onClick = {
                            viewModel.playSfx(SoundEvent.CLICK)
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
                        containerColor = Color(0xFF10B981),
                        contentColor = Color.White,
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
                        containerColor = Color(0xFF0F172A).copy(alpha = 0.92f)
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected && !showStatsDashboard,
                                onClick = {
                                    viewModel.playSfx(SoundEvent.CLICK)
                                    showStatsDashboard = false
                                    onSelectTab(tab)
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                        tint = if (selected) tab.activeColor else Color(0xFF94A3B8)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes), color = Color.White, fontSize = 11.sp) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    if (showStatsDashboard) {
                        val currentGoals = (allGoalsState as? UiState.Success)?.data.orEmpty()
                        StatsDashboardScreen(
                            goals = currentGoals,
                            economy = economy,
                            onBackClick = { showStatsDashboard = false }
                        )
                    } else {
                    val animDuration = (240 * preferences.speedPreset.durationScale).toInt().coerceAtLeast(1)
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = {
                            if (preferences.animationLevel == AnimationLevel.OFF) {
                                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                            } else {
                                val forward = targetState.ordinal >= initialState.ordinal
                                (slideInHorizontally(tween(animDuration)) { if (forward) it / 4 else -it / 4 } + fadeIn(tween(animDuration))) togetherWith
                                    (slideOutHorizontally(tween(animDuration)) { if (forward) -it / 4 else it / 4 } + fadeOut(tween(animDuration)))
                            }
                        },
                        label = "tab_slide"
                    ) { tab ->
                        when (tab) {
                            AppTab.GOALS -> GoalsScreen(
                                allGoalsState = allGoalsState,
                                filteredGoalsState = filteredGoalsState,
                                filterState = filterState,
                                economy = economy,
                                nickname = economy.nickname.ifBlank { userDisplayName },
                                showMotivationalBanner = preferences.showMotivationalBanner,
                                onSearchChange = viewModel::updateSearchQuery,
                                onSelectCategory = viewModel::selectCategory,
                                onSelectTag = viewModel::selectTag,
                                onSelectStatus = viewModel::selectStatusFilter,
                                onOpenAiCoach = { showAiCoachDialog = true },
                                onOpenStatsDashboard = { showStatsDashboard = true },
                                onSpeakSummary = { text -> ttsManager.speakMultiLine(text, preferences) },
                                onCompleteTurboFocus = viewModel::completeTurboFocusRound,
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
                                onAddInlineMilestone = viewModel::addMilestoneToGoal,
                                onRemoveInlineMilestone = viewModel::removeMilestoneFromGoal,
                                onDeleteGoal = viewModel::deleteGoal
                            )

                            AppTab.TEMPLATES -> TemplatesScreen(
                                onAddTemplateToGoals = { tpl ->
                                    viewModel.addGoalFromTemplate(tpl) {
                                        onSelectTab(AppTab.GOALS)
                                    }
                                }
                            )

                            AppTab.PROFILE -> ProfileScreen(
                                isSignedIn = viewModel.isCloudSignedIn,
                                userDisplayName = userDisplayName,
                                userEmail = userEmail,
                                allGoalsState = allGoalsState,
                                economy = economy,
                                onAuthSuccess = onAuthChanged,
                                onSignOutClick = {
                                    signOut(
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        onSignOutComplete = onAuthChanged
                                    )
                                },
                                onOpenGoalsClick = { onSelectTab(AppTab.GOALS) },
                                onOpenSettingsClick = { onSelectTab(AppTab.SETTINGS) },
                                onSelectHero = { id -> scope.launch { settingsRepo.setSelectedHero(id) } },
                                onSaveCustomAvatarPath = { path -> scope.launch { settingsRepo.setCustomAvatarPath(path) } },
                                onSaveShamsiBirthday = { y, m, d -> scope.launch { settingsRepo.setShamsiBirthDate(y, m, d) } },
                                onSaveLocalIdentity = { nick, contact, ok -> scope.launch { settingsRepo.setProfileIdentity(nick, contact, ok) } },
                                onAnalyzeScorecardWithAi = viewModel::askAiSinglePrompt
                            )

                            AppTab.GUIDE -> GuideScreen(
                                onSpeakText = { txt -> ttsManager.speakMultiLine(txt, preferences) },
                                onAskGuideAi = viewModel::askAiSinglePrompt
                            )

                            AppTab.SETTINGS -> SettingsScreen(
                                preferences = preferences,
                                settingsRepository = settingsRepo,
                                isSignedIn = viewModel.isCloudSignedIn,
                                userDisplayName = userDisplayName,
                                onOpenProfileClick = { onSelectTab(AppTab.PROFILE) },
                                onTestTtsVoice = {
                                    ttsManager.speakSmartWelcome(
                                        nickname = economy.nickname.ifBlank { userDisplayName },
                                        prefs = preferences
                                    )
                                },
                                onShareAppClick = shareAppAction,
                                onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                            )

                            AppTab.ABOUT -> AboutScreen(
                                onRedeemPromoCode = { code ->
                                    val result = settingsRepo.redeemPromoCode(code)
                                    if (result.first) viewModel.playSfx(SoundEvent.COIN)
                                    result
                                },
                                onSummarizeChangelogWithAi = viewModel::askAiSinglePrompt,
                                onShareAppClick = shareAppAction
                            )
                        }
                    }
                    }
                }
            }
        }

        CelebrationConfettiOverlay(visible = showCelebration)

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
                onSave = { title, desc, category, priority, progress, targetDate, milestones, customTags, colorHex ->
                    viewModel.saveGoal(
                        editingGoal = editingGoal,
                        title = title,
                        description = desc,
                        category = category,
                        priority = priority,
                        progress = progress,
                        targetDateLabel = targetDate,
                        milestones = milestones,
                        customTags = customTags,
                        colorHex = colorHex,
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

        if (showDailyCoinsDialog) {
            DailyCoinPacksDialog(
                economy = economy,
                onClaimPack = viewModel::claimDailyPack,
                onWatchFocusRewardVideo = viewModel::watchFocusBoostVideo,
                onDismiss = { showDailyCoinsDialog = false }
            )
        }

        if (showHeartShopDialog) {
            HeartShopDialog(
                economy = economy,
                onBuyHearts = viewModel::buyHearts,
                onDismiss = { showHeartShopDialog = false }
            )
        }

        if (showCoffeeDialog) {
            CoffeeEnergyDialog(
                economy = economy,
                onBuyCoffee = viewModel::buyCoffee,
                onDismiss = { showCoffeeDialog = false }
            )
        }
    }
}
