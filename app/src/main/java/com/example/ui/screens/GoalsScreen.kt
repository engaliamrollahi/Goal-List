package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppLanguageTone
import com.example.model.EconomyState
import com.example.model.Goal
import com.example.model.GoalCategory
import com.example.model.GoalPriority
import com.example.ui.GoalStatusFilter
import com.example.ui.GoalsFilterState
import com.example.ui.UiState
import com.example.ui.components.Beveled3DCard
import com.example.ui.components.Beveled3DPillButton
import com.example.ui.components.HomeMenuHub
import com.example.ui.theme.LocalAppPreferences
import com.example.ui.theme.PriorityHighBg
import com.example.ui.theme.PriorityHighRed
import com.example.ui.theme.PriorityLowBg
import com.example.ui.theme.PriorityLowBlue
import com.example.ui.theme.PriorityMediumAmber
import com.example.ui.theme.PriorityMediumBg
import com.example.util.LocalizationHelper
import kotlinx.coroutines.delay

@Composable
fun GoalsScreen(
    allGoalsState: UiState<List<Goal>>,
    filteredGoalsState: UiState<List<Goal>>,
    filterState: GoalsFilterState,
    economy: EconomyState,
    nickname: String?,
    showMotivationalBanner: Boolean,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (GoalCategory?) -> Unit,
    onSelectTag: (String?) -> Unit,
    onSelectStatus: (GoalStatusFilter) -> Unit,
    onOpenAiCoach: () -> Unit,
    onOpenStatsDashboard: () -> Unit,
    onSpeakSummary: (String) -> Unit,
    onCompleteTurboFocus: () -> Unit,
    onAddGoalClick: () -> Unit,
    onEditGoalClick: (Goal) -> Unit,
    onToggleGoalComplete: (Goal) -> Unit,
    onToggleMilestone: (Goal, String) -> Unit,
    onAddInlineMilestone: (Goal, String) -> Unit,
    onRemoveInlineMilestone: (Goal, String) -> Unit,
    onDeleteGoal: (Goal) -> Unit,
    isSignedIn: Boolean = false,
    onOpenTemplates: () -> Unit = {},
    onOpenProfile: () -> Unit = {},
    onOpenGuide: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onOpenAbout: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val prefs = LocalAppPreferences.current
    val usePersian = prefs.usePersianDigits
    val isEnglish = prefs.languageTone == AppLanguageTone.ENGLISH

    val allGoals = (allGoalsState as? UiState.Success)?.data.orEmpty()
    val totalCount = allGoals.size
    val completedCount = allGoals.count { it.completed }
    val averageProgress = if (allGoals.isEmpty()) 0 else (allGoals.sumOf { it.progress.toInt() } / allGoals.size).coerceIn(0, 100)
    val availableTags = remember(allGoals) {
        allGoals.flatMap { it.customTags }.distinct().sorted()
    }

    var turboRunning by remember { mutableStateOf(false) }
    var turboSecondsLeft by remember { mutableIntStateOf(60) }
    var focusTargetTitle by remember { mutableStateOf("") }

    LaunchedEffect(turboRunning) {
        if (turboRunning) {
            turboSecondsLeft = 60
            while (turboRunning && turboSecondsLeft > 0) {
                delay(1000L)
                turboSecondsLeft--
            }
            if (turboRunning && turboSecondsLeft == 0) {
                turboRunning = false
                onCompleteTurboFocus()
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 780.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (showMotivationalBanner) {
                item(key = "hero_banner") {
                    GoalsHeroSummaryCard(
                        totalCount = totalCount,
                        completedCount = completedCount,
                        averageProgress = averageProgress,
                        streakDays = economy.currentStreakDays,
                        showStreakWidget = prefs.showStreakWidget,
                        nickname = nickname,
                        onOpenStatsDashboard = onOpenStatsDashboard,
                        onSpeakSummary = onSpeakSummary
                    )
                }
            }

            // Interactive 3D Action Strip: AI Coach + Stats Charts + 60s Turbo + Random Spinner
            item(key = "quick_actions_row") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Beveled3DPillButton(
                        onClick = onOpenAiCoach,
                        topColor = Color(0xFF1D4ED8),
                        bottomColor = Color(0xFF1E3A8A),
                        lipColor = Color(0xFF0B1437),
                        modifier = Modifier
                            .weight(1.1f)
                            .testTag("open_ai_coach_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = stringResource(R.string.cd_open_ai_coach),
                                tint = Color(0xFFFCD34D),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isEnglish) "AI" else "مربی",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }

                    Beveled3DPillButton(
                        onClick = onOpenStatsDashboard,
                        topColor = Color(0xFF7C3AED),
                        bottomColor = Color(0xFF4C1D95),
                        lipColor = Color(0xFF2E1065),
                        modifier = Modifier
                            .weight(1.05f)
                            .testTag("open_stats_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoGraph,
                                contentDescription = if (isEnglish) "Statistics" else "آمار و نمودارها",
                                tint = Color(0xFFFDE68A),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isEnglish) "Stats" else "نمودارها",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }

                    Beveled3DPillButton(
                        onClick = {
                            if (turboRunning) {
                                turboRunning = false
                            } else {
                                val activeGoals = allGoals.filter { !it.completed }
                                focusTargetTitle = activeGoals.randomOrNull()?.title
                                    ?: if (isEnglish) "60s Deep Focus" else "تمرکز ۶۰ ثانیه‌ای"
                                turboRunning = true
                            }
                        },
                        topColor = if (turboRunning) Color(0xFFDC2626) else Color(0xFFD97706),
                        bottomColor = if (turboRunning) Color(0xFF991B1B) else Color(0xFF92400E),
                        lipColor = Color(0xFF451A03),
                        modifier = Modifier
                            .weight(1.05f)
                            .testTag("turbo_focus_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = if (turboRunning) Icons.Rounded.Stop else Icons.Rounded.Bolt,
                                contentDescription = "تمرکز توربو",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = if (turboRunning) {
                                    "${LocalizationHelper.formatNumber(turboSecondsLeft, usePersian)}s"
                                } else {
                                    if (isEnglish) "Turbo" else "توربو"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }

                    Beveled3DPillButton(
                        onClick = {
                            val activeGoals = allGoals.filter { !it.completed }
                            val picked = activeGoals.randomOrNull()
                            if (picked != null) {
                                focusTargetTitle = picked.title
                                onSpeakSummary("پیشنهاد امروز برای شروع: ${picked.title}")
                            } else {
                                onAddGoalClick()
                            }
                        },
                        topColor = Color(0xFF059669),
                        bottomColor = Color(0xFF065F46),
                        lipColor = Color(0xFF022C22),
                        modifier = Modifier
                            .weight(0.85f)
                            .testTag("spin_goal_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Casino,
                                contentDescription = "انتخاب تصادفی هدف",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = if (isEnglish) "Pick" else "قرعه",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            item(key = "home_menu_hub") {
                HomeMenuHub(
                    isSignedIn = isSignedIn,
                    goalCount = totalCount,
                    onOpenTemplates = onOpenTemplates,
                    onOpenStats = onOpenStatsDashboard,
                    onOpenProfile = onOpenProfile,
                    onOpenGuide = onOpenGuide,
                    onOpenSettings = onOpenSettings,
                    onOpenAbout = onOpenAbout
                )
            }

            if (turboRunning || focusTargetTitle.isNotBlank()) {
                item(key = "turbo_banner") {
                    Beveled3DCard(contentPadding = PaddingValues(12.dp)) { palette ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (turboRunning) "جلسه تمرکز فعال: $focusTargetTitle" else "پیشنهاد تمرکز: $focusTargetTitle",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.contentColor
                                )
                                Text(
                                    text = if (turboRunning) {
                                        "زمان باقی‌مانده: ${LocalizationHelper.formatNumber(turboSecondsLeft, usePersian)} ثانیه • جایزه: +۲۰ سکه و +۴۰ XP"
                                    } else {
                                        "برای شروع یک دقیقه تمرکز خالص دکمه توربو را بزنید."
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.accentColor
                                )
                            }
                            if (turboRunning) {
                                CircularProgressIndicator(
                                    progress = { turboSecondsLeft / 60f },
                                    color = Color(0xFFFBBF24),
                                    trackColor = Color.White.copy(alpha = 0.2f),
                                    modifier = Modifier.size(34.dp),
                                    strokeWidth = 4.dp
                                )
                            } else {
                                IconButton(onClick = { focusTargetTitle = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "بستن", tint = palette.contentColor)
                                }
                            }
                        }
                    }
                }
            }

            item(key = "search_and_filters") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = filterState.searchQuery,
                        onValueChange = onSearchChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("goals_search_input"),
                        placeholder = {
                            Text(
                                if (isEnglish) "Search goals or #tags..." else stringResource(R.string.goals_search_hint)
                            )
                        },
                        leadingIcon = { Icon(imageVector = Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (filterState.searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { onSearchChange("") },
                                    modifier = Modifier.testTag("clear_search_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.cd_clear_search)
                                    )
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                        ),
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(GoalStatusFilter.entries, key = { it.name }) { status ->
                            val selected = filterState.statusFilter == status
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectStatus(status) },
                                label = { Text(if (isEnglish) status.englishLabel else status.persianLabel) },
                                modifier = Modifier.testTag("status_chip_${status.name.lowercase()}")
                            )
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item(key = "all_categories") {
                            FilterChip(
                                selected = filterState.selectedCategory == null,
                                onClick = { onSelectCategory(null) },
                                label = { Text(if (isEnglish) "All Categories" else "همه دسته‌ها") },
                                modifier = Modifier.testTag("category_chip_all")
                            )
                        }
                        items(GoalCategory.entries, key = { it.name }) { category ->
                            val selected = filterState.selectedCategory == category
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectCategory(category) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = category.icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else category.accentColor
                                    )
                                },
                                label = { Text(if (isEnglish) category.englishLabel else category.persianLabel) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = category.accentColor.copy(alpha = 0.28f),
                                    selectedLabelColor = MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier.testTag("category_chip_${category.name.lowercase()}")
                            )
                        }
                    }

                    if (availableTags.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            item(key = "all_tags") {
                                FilterChip(
                                    selected = filterState.selectedTag == null,
                                    onClick = { onSelectTag(null) },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.LocalOffer, contentDescription = null, modifier = Modifier.size(14.dp))
                                    },
                                    label = { Text(if (isEnglish) "All Tags" else "همه برچسب‌ها") },
                                    modifier = Modifier.testTag("tag_chip_all")
                                )
                            }
                            items(availableTags, key = { "tag_$it" }) { tag ->
                                FilterChip(
                                    selected = filterState.selectedTag == tag,
                                    onClick = { onSelectTag(tag) },
                                    label = { Text("#$tag") },
                                    modifier = Modifier.testTag("tag_chip_$tag")
                                )
                            }
                        }
                    }
                }
            }

            when (filteredGoalsState) {
                is UiState.Loading -> {
                    item(key = "loading_state") {
                        Beveled3DCard { palette ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(color = palette.accentColor)
                                Text(
                                    text = stringResource(R.string.goals_loading),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.secondaryContentColor
                                )
                            }
                        }
                    }
                }

                is UiState.Error -> {
                    item(key = "error_state") {
                        Beveled3DCard { palette ->
                            Text(
                                text = "خطا در بارگذاری اطلاعات",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFFFCA5A5)
                            )
                            Text(
                                text = filteredGoalsState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.contentColor
                            )
                        }
                    }
                }

                is UiState.Success -> {
                    val goals = filteredGoalsState.data
                    if (goals.isEmpty()) {
                        item(key = "empty_state") {
                            GoalsEmptyStateCard(
                                hasExistingGoals = totalCount > 0,
                                onAddGoalClick = onAddGoalClick
                            )
                        }
                    } else {
                        items(goals, key = { it.id }) { goal ->
                            GoalItemCard(
                                goal = goal,
                                showColorCoding = prefs.showCategoryColorCoding,
                                onToggleComplete = { onToggleGoalComplete(goal) },
                                onToggleMilestone = { milestone -> onToggleMilestone(goal, milestone) },
                                onAddInlineMilestone = { step -> onAddInlineMilestone(goal, step) },
                                onRemoveInlineMilestone = { step -> onRemoveInlineMilestone(goal, step) },
                                onTagClick = { tag -> onSelectTag(tag) },
                                onEdit = { onEditGoalClick(goal) },
                                onDelete = { onDeleteGoal(goal) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GoalsHeroSummaryCard(
    totalCount: Int,
    completedCount: Int,
    averageProgress: Int,
    streakDays: Int,
    showStreakWidget: Boolean,
    nickname: String?,
    onOpenStatsDashboard: () -> Unit,
    onSpeakSummary: (String) -> Unit
) {
    val prefs = LocalAppPreferences.current
    val usePersian = prefs.usePersianDigits
    val isEnglish = prefs.languageTone == AppLanguageTone.ENGLISH
    val animatedProgress by animateFloatAsState(
        targetValue = averageProgress / 100f,
        animationSpec = spring(),
        label = "hero_progress"
    )

    val heroTitle = LocalizationHelper.heroTitleByTone(prefs.languageTone, nickname)
    val summaryText = when (prefs.languageTone) {
        AppLanguageTone.PERSIAN_FORMAL -> if (totalCount == 0) {
            "با یک هدف کوچک، مسیر بزرگ خود را آغاز کنید."
        } else {
            "${LocalizationHelper.formatNumber(completedCount, usePersian)} از ${LocalizationHelper.formatNumber(totalCount, usePersian)} هدف به سرانجام رسیده است."
        }
        AppLanguageTone.PERSIAN_FRIENDLY -> if (totalCount == 0) {
            "رفیق! همین الان اولین هدفت رو بنویس تا جایزه بگیری!"
        } else {
            "ایول! تا اینجا ${LocalizationHelper.formatNumber(completedCount, usePersian)} تا از ${LocalizationHelper.formatNumber(totalCount, usePersian)} هدف رو زدی تو گوشش!"
        }
        AppLanguageTone.ENGLISH -> if (totalCount == 0) {
            "Start big dreams with one small step today."
        } else {
            "$completedCount of $totalCount goals completed."
        }
    }

    Beveled3DCard(
        enableShimmer = true,
        contentPadding = PaddingValues(0.dp)
    ) { palette ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(166.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_goals_hero_banner),
                contentDescription = stringResource(R.string.cd_hero_banner),
                contentScale = ContentScale.Crop,
                alpha = 0.35f,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                palette.topColor.copy(alpha = 0.88f),
                                palette.bottomColor.copy(alpha = 0.92f)
                            )
                        )
                    )
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = heroTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                color = palette.contentColor,
                                modifier = Modifier.weight(1f, fill = false),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            IconButton(
                                onClick = { onSpeakSummary("$heroTitle. $summaryText") },
                                modifier = Modifier.testTag("hero_tts_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VolumeUp,
                                    contentDescription = "خواندن صوتی خلاصه",
                                    tint = palette.accentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Text(
                            text = summaryText,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.secondaryContentColor
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            HeroStatPill(
                                label = "${if (isEnglish) "All" else "کل"}: ${LocalizationHelper.formatNumber(totalCount, usePersian)}",
                                textColor = palette.contentColor
                            )
                            HeroStatPill(
                                label = "${if (isEnglish) "Done" else "تکمیل"}: ${LocalizationHelper.formatNumber(completedCount, usePersian)}",
                                textColor = palette.accentColor
                            )
                            if (showStreakWidget) {
                                Surface(
                                    color = Color(0x33F97316),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, Color(0xFFFDBA74)),
                                    modifier = Modifier.clickable { onOpenStatsDashboard() }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = Color(0xFFF97316), modifier = Modifier.size(13.dp))
                                        Text(
                                            text = LocalizationHelper.formatNumber(streakDays, usePersian),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color(0xFFFED7AA)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Box(
                        modifier = Modifier
                            .size(74.dp)
                            .clickable { onOpenStatsDashboard() },
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier.fillMaxSize(),
                            color = palette.accentColor,
                            trackColor = Color.White.copy(alpha = 0.22f),
                            strokeWidth = 7.dp,
                            strokeCap = StrokeCap.Round
                        )
                        Text(
                            text = "${LocalizationHelper.formatNumber(averageProgress, usePersian)}٪",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.contentColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroStatPill(label: String, textColor: Color) {
    Surface(
        color = Color.White.copy(alpha = 0.16f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = textColor,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun GoalsEmptyStateCard(
    hasExistingGoals: Boolean,
    onAddGoalClick: () -> Unit
) {
    Beveled3DCard { palette ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_empty_goals),
                contentDescription = stringResource(R.string.cd_empty_illustration),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(MaterialTheme.shapes.medium)
            )
            Text(
                text = stringResource(
                    if (hasExistingGoals) R.string.goals_empty_filtered_title else R.string.goals_empty_title
                ),
                style = MaterialTheme.typography.titleLarge,
                color = palette.contentColor
            )
            Text(
                text = stringResource(
                    if (hasExistingGoals) R.string.goals_empty_filtered_desc else R.string.goals_empty_desc
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.secondaryContentColor
            )
            if (!hasExistingGoals) {
                Button(
                    onClick = onAddGoalClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("empty_add_goal_button")
                ) {
                    Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.goals_add_first))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GoalItemCard(
    goal: Goal,
    showColorCoding: Boolean,
    onToggleComplete: () -> Unit,
    onToggleMilestone: (String) -> Unit,
    onAddInlineMilestone: (String) -> Unit,
    onRemoveInlineMilestone: (String) -> Unit,
    onTagClick: (String) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val prefs = LocalAppPreferences.current
    val usePersian = prefs.usePersianDigits
    val isEnglish = prefs.languageTone == AppLanguageTone.ENGLISH
    val category = goal.categoryEnum()
    val priority = goal.priorityEnum()
    val goalColor = goal.resolvedAccentColor()
    var expanded by remember(goal.id) { mutableStateOf(false) }
    var inlineStepInput by remember(goal.id) { mutableStateOf("") }

    val animatedProgress by animateFloatAsState(
        targetValue = (goal.progress.coerceIn(0L, 100L)) / 100f,
        animationSpec = spring(),
        label = "goal_progress_${goal.id}"
    )

    val (priorityFg, priorityBg) = when (priority) {
        GoalPriority.HIGH -> PriorityHighRed to PriorityHighBg
        GoalPriority.MEDIUM -> PriorityMediumAmber to PriorityMediumBg
        GoalPriority.LOW -> PriorityLowBlue to PriorityLowBg
    }

    Beveled3DCard(
        modifier = Modifier.testTag("goal_card_${goal.id}"),
        enableShimmer = !goal.completed && priority == GoalPriority.HIGH,
        onClick = { expanded = !expanded },
        contentPadding = PaddingValues(15.dp)
    ) { palette ->
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (showColorCoding) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(goalColor)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleComplete,
                    modifier = Modifier.testTag("toggle_goal_${goal.id}")
                ) {
                    Icon(
                        imageVector = if (goal.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = stringResource(R.string.cd_toggle_complete),
                        tint = if (goal.completed) Color(0xFF34D399) else if (showColorCoding) goalColor else palette.accentColor,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = goal.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (goal.completed) palette.secondaryContentColor else palette.contentColor,
                        textDecoration = if (goal.completed) TextDecoration.LineThrough else TextDecoration.None,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (goal.description.isNotBlank()) {
                        Text(
                            text = goal.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.secondaryContentColor,
                            maxLines = if (expanded) 8 else 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("edit_goal_${goal.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = stringResource(R.string.cd_edit_goal),
                        tint = palette.secondaryContentColor
                    )
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = if (showColorCoding) goalColor.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp),
                    border = if (showColorCoding) BorderStroke(1.dp, goalColor.copy(alpha = 0.7f)) else null
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = category.icon,
                            contentDescription = null,
                            tint = if (showColorCoding) goalColor else palette.accentColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isEnglish) category.englishLabel else category.persianLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.contentColor
                        )
                    }
                }

                Surface(color = priorityBg, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = "اولویت ${priority.persianLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = priorityFg,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                if (goal.targetDateLabel.isNotBlank()) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = palette.accentColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = goal.targetDateLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.secondaryContentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                goal.customTags.forEach { tag ->
                    Surface(
                        color = goalColor.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, goalColor.copy(alpha = 0.5f)),
                        modifier = Modifier.clickable { onTagClick(tag) }
                    ) {
                        Text(
                            text = "#$tag",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.contentColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (goal.milestones.isNotEmpty()) {
                            "زیرمراحل: ${LocalizationHelper.formatNumber(goal.completedMilestones.size, usePersian)} از ${LocalizationHelper.formatNumber(goal.milestones.size, usePersian)}"
                        } else {
                            if (isEnglish) "Progress" else "میزان پیشرفت"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.secondaryContentColor
                    )
                    Text(
                        text = "${LocalizationHelper.formatNumber(goal.progress, usePersian)}٪",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (goal.completed) Color(0xFF34D399) else if (showColorCoding) goalColor else palette.accentColor
                    )
                }
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = if (goal.completed) Color(0xFF10B981) else if (showColorCoding) goalColor else palette.accentColor,
                    trackColor = Color.White.copy(alpha = 0.22f),
                    strokeCap = StrokeCap.Round
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { expanded = !expanded }
                    .minimumInteractiveComponentSize()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TaskAlt,
                        contentDescription = null,
                        tint = palette.accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = when {
                            expanded -> if (isEnglish) "Hide sub-tasks & details" else "بستن زیرمراحل و جزئیات"
                            goal.milestones.isNotEmpty() -> if (isEnglish) {
                                "Sub-tasks (${goal.completedMilestones.size}/${goal.milestones.size})"
                            } else {
                                "زیرمراحل و چک‌لیست (${LocalizationHelper.formatNumber(goal.milestones.size, usePersian)} گام)"
                            }
                            else -> if (isEnglish) "Break down into sub-tasks" else "خرد کردن به زیرمراحل اجرایی"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.accentColor
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = palette.accentColor
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    goal.milestones.forEach { step ->
                        val isDone = step in goal.completedMilestones
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.Black.copy(alpha = 0.20f))
                                .clickable { onToggleMilestone(step) }
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isDone,
                                onCheckedChange = { onToggleMilestone(step) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = Color(0xFF10B981),
                                    uncheckedColor = palette.secondaryContentColor,
                                    checkmarkColor = Color.White
                                ),
                                modifier = Modifier.testTag("milestone_checkbox_${goal.id}_$step")
                            )
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isDone) palette.secondaryContentColor else palette.contentColor,
                                textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { onRemoveInlineMilestone(step) }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "حذف زیرمرحله",
                                    tint = palette.secondaryContentColor,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    if (goal.milestones.size < 12) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = inlineStepInput,
                                onValueChange = { if (it.length <= 80) inlineStepInput = it },
                                placeholder = {
                                    Text(
                                        if (isEnglish) "Add sub-task..." else "افزودن زیرمرحله سریع…",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("inline_milestone_input_${goal.id}")
                            )
                            FilledIconButton(
                                onClick = {
                                    val clean = inlineStepInput.trim()
                                    if (clean.isNotEmpty()) {
                                        onAddInlineMilestone(clean)
                                        inlineStepInput = ""
                                    }
                                },
                                enabled = inlineStepInput.isNotBlank(),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("inline_milestone_add_${goal.id}")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "افزودن زیرمرحله")
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_goal_${goal.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.cd_delete_goal),
                                tint = Color(0xFFFCA5A5)
                            )
                        }
                    }
                }
            }
        }
    }
}
